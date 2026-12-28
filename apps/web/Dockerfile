# Build from repository root (requires docs/openapi.json):
# docker build -f apps/web/Dockerfile -t revgate-web:latest .

FROM node:22-alpine AS build
WORKDIR /repo

# Copy OpenAPI spec so Orval can resolve ../../docs/openapi.json
COPY docs/openapi.json ./docs/openapi.json

WORKDIR /repo/apps/web
COPY apps/web/package*.json ./
RUN npm ci

COPY apps/web/ ./

ARG VITE_API_URL=http://localhost:8080
ENV VITE_API_URL=$VITE_API_URL
ARG VITE_APP_NAME=RevGate
ENV VITE_APP_NAME=$VITE_APP_NAME
RUN npm run build

FROM nginx:alpine
LABEL org.opencontainers.image.description="RevGate web dashboard (React + Vite + Nginx)"
COPY apps/web/nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /repo/apps/web/dist /usr/share/nginx/html
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]