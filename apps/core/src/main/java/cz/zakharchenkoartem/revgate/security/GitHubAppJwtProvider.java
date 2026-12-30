package cz.zakharchenkoartem.revgate.security;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.HexFormat;

import org.springframework.stereotype.Component;

import cz.zakharchenkoartem.revgate.configuration.properties.GitHubAppProperties;
import io.jsonwebtoken.Jwts;

/**
 * Signs the short-lived JWT that authenticates RevGate as the GitHub App
 * itself.
 */
@Component
public class GitHubAppJwtProvider {

    // PKCS#8 version and RSA algorithm identifier
    private static final byte[] PKCS8_RSA_HEADER = HexFormat.of().parseHex("020100300d06092a864886f70d0101010500");

    private final GitHubAppProperties properties;

    public GitHubAppJwtProvider(GitHubAppProperties properties) {
        this.properties = properties;
    }

    /**
     * @throws GeneralSecurityException if the file is not a valid RSA private key
     */
    public String createJwt() throws IOException, GeneralSecurityException {
        PrivateKey key = parseKey(Files.readString(Path.of(properties.privateKeyPath())));
        Instant now = Instant.now();
        return Jwts.builder()
                .issuer(properties.appId())
                .issuedAt(Date.from(now.minusSeconds(60))) // Tolerates clock drift, as GitHub recommends
                .expiration(Date.from(now.plusSeconds(300))) // GitHub allows at most 10 minutes
                .signWith(key, Jwts.SIG.RS256)
                .compact();
    }

    private static PrivateKey parseKey(String pem) throws GeneralSecurityException {
        byte[] der;
        try {
            der = Base64.getMimeDecoder().decode(pem.replaceAll("-----[A-Z ]+-----", ""));
        } catch (IllegalArgumentException e) {
            throw new GeneralSecurityException("Private key is not valid PEM", e);
        }
        // GitHub issues PKCS#1 keys, but Java only reads PKCS#8
        if (pem.contains("BEGIN RSA PRIVATE KEY")) {
            der = wrapAsPkcs8(der);
        }
        return KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(der));
    }

    private static byte[] wrapAsPkcs8(byte[] pkcs1) {
        int bodyLength = PKCS8_RSA_HEADER.length + 4 + pkcs1.length;
        return ByteBuffer.allocate(4 + bodyLength)
                .put((byte) 0x30).put((byte) 0x82).putShort((short) bodyLength) // SEQUENCE
                .put(PKCS8_RSA_HEADER)
                .put((byte) 0x04).put((byte) 0x82).putShort((short) pkcs1.length) // OCTET STRING
                .put(pkcs1)
                .array();
    }
}
