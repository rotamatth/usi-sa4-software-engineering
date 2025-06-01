FROM ${CI_DEPENDENCY_PROXY_GROUP_IMAGE_PREFIX_SLASH}nginx:stable-alpine

COPY deployment/nginx/nginx.conf /etc/nginx/conf.d/default.conf
ADD dist /usr/share/nginx/html

EXPOSE 80 443

CMD ["nginx", "-g", "daemon off;"]