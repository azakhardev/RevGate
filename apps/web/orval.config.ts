import { defineConfig } from "orval";

export default defineConfig({
  revgate: {
    input: {
      // URL Address of openapi docs at running server: `http://localhost:8080/v3/api-docs`'
      // or exported json file in the project: `../../docs/openapi.json`
      target: "../../docs/openapi.json",
    },
    output: {
      mode: "tags-split",
      target: "src/api/generated",
      schemas: "src/api/model",
      client: "react-query",
      clean: true,
      override: {
        mutator: {
          path: "src/api/client.ts",
          name: "customInstance",
        },
        fetch: {
          includeHttpResponseReturnType: false,
        },
      },
    },
  },
});
