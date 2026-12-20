import http from "node:http";

const port = Number(process.env.PORT) || 3001;

const server = http.createServer((req, res) => {
  if (req.url === "/health") {
    res.writeHead(200, { "Content-Type": "application/json" });
    res.end(JSON.stringify({ status: "ok", service: "worker" }));
    return;
  }
  res.writeHead(200, { "Content-Type": "text/plain" });
  res.end("AI Code Review Worker is running");
});

server.listen(port, () => {
  console.log(`Worker listening on port ${port}`);
});
