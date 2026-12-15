#!/bin/sh
set -eu

port="${PORT:-80}"
sed -i "s/listen 80;/listen ${port};/" /etc/nginx/conf.d/default.conf

api_base_url="${VITE_API_BASE_URL:-/api}"
escaped_api_base_url=$(printf '%s' "$api_base_url" | sed 's/[\\"]/\\&/g')
printf 'window.__FORGE_CONFIG__={apiBaseUrl:"%s"};\n' "$escaped_api_base_url" > /usr/share/nginx/html/config.js
