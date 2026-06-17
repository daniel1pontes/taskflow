# Estágio 1: Build da aplicação
FROM node:20-alpine AS builder
WORKDIR /app
COPY package*.json ./
RUN npm ci || npm install
COPY . .
RUN npm run build

# Estágio 2: Ambiente de execução (runtime)
FROM node:20-alpine AS runner
WORKDIR /app
ENV NODE_ENV=production

# Copia os arquivos necessários do estágio anterior
COPY --from=builder /app/package*.json ./
COPY --from=builder /app/.next ./.next
COPY --from=builder /app/public ./public
COPY --from=builder /app/node_modules ./node_modules

EXPOSE 3000
CMD ["npm", "start"]
