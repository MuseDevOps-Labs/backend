FROM node:22-alpine AS builder

WORKDIR /app

COPY package*.json ./

RUN npm ci --omit=dev

FROM node:22-alpine

WORKDIR /app

RUN apk upgrade --no-cache \
    && addgroup -S pharma \
    && adduser -S pharma -G pharma \
    && rm -rf /usr/local/lib/node_modules/npm \
              /usr/local/bin/npm \
              /usr/local/bin/npx

COPY --from=builder /app/node_modules ./node_modules

COPY src ./src

COPY package.json .

USER pharma

EXPOSE 3000

CMD ["node", "src/index.js"]
