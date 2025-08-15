#!/bin/sh
echo "window._env_ = { API_URL: \"$API_URL\" };" > /usr/share/nginx/html/config.js
nginx -g "daemon off;"
