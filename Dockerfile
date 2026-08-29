FROM node:22-alpine
RUN apk add --no-cache bash coreutils
WORKDIR /app

COPY package.json package-lock.json ./
RUN npm ci

COPY . .
RUN chmod +x scripts/*.sh
RUN npm run build

ENV PORT=5173
EXPOSE 5173
CMD ["npm", "run", "start"]
