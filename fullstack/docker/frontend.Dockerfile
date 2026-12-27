FROM node:22.14.0-alpine AS build-user
WORKDIR /workspace
COPY frontend/lexical-spark-c/package.json frontend/lexical-spark-c/package-lock.json ./
RUN npm ci
COPY frontend/lexical-spark-c/ ./
# The container is served behind nginx, so browser requests must use the
# same-origin proxy instead of the Android emulator host address.
ARG VITE_API_BASE_URL=/api/v1
ENV VITE_API_BASE_URL=$VITE_API_BASE_URL
ARG VITE_BAIDU_DH_TOKEN=
ARG VITE_BAIDU_DH_FIGURE_ID=
ARG VITE_BAIDU_DH_TTS_PERSON=
ARG VITE_BAIDU_DH_BACKGROUND_URL=
ARG VITE_BAIDU_DH_DEBUGGER=false
ENV VITE_BAIDU_DH_TOKEN=$VITE_BAIDU_DH_TOKEN
ENV VITE_BAIDU_DH_FIGURE_ID=$VITE_BAIDU_DH_FIGURE_ID
ENV VITE_BAIDU_DH_TTS_PERSON=$VITE_BAIDU_DH_TTS_PERSON
ENV VITE_BAIDU_DH_BACKGROUND_URL=$VITE_BAIDU_DH_BACKGROUND_URL
ENV VITE_BAIDU_DH_DEBUGGER=$VITE_BAIDU_DH_DEBUGGER
RUN npm run build

FROM node:22.14.0-alpine AS build-admin
WORKDIR /workspace
COPY frontend/lexical-spark-studio/package.json frontend/lexical-spark-studio/package-lock.json ./
RUN npm ci
COPY frontend/lexical-spark-studio/ ./
RUN npm run build

FROM nginx:1.27.5-alpine
COPY docker/nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build-user /workspace/dist /usr/share/nginx/html
COPY --from=build-admin /workspace/dist /usr/share/nginx/html/admin
EXPOSE 80
HEALTHCHECK --interval=15s --timeout=3s --retries=5 CMD wget -qO- http://127.0.0.1/ >/dev/null || exit 1
