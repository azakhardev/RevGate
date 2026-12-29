package cz.zakharchenkoartem.revgate;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import cz.zakharchenkoartem.revgate.repositories.GitHubTokenRepository;
import cz.zakharchenkoartem.revgate.repositories.UserRepository;

@SpringBootTest
class ApplicationTests {

	// The test context runs without a database
	@MockitoBean
	private UserRepository userRepository;

	@MockitoBean
	private GitHubTokenRepository gitHubTokenRepository;

	@Test
	void contextLoads() {
	}

}
