# Etape 1 : compilation de l'application Angular
FROM node:22-alpine AS build
WORKDIR /front
COPY package.json package-lock.json ./
RUN npm ci
COPY . .
RUN npm run build

# Etape 2 : serveur web Nginx avec les seuls fichiers compiles
FROM nginx:1.28-alpine
COPY nginx.conf.template /etc/nginx/templates/default.conf.template
COPY --from=build /front/dist /usr/share/nginx/html
EXPOSE 80
