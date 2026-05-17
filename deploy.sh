#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$ROOT_DIR"

ENV_FILE=".env"

ensure_env() {
  if [ ! -f "$ENV_FILE" ]; then
    cat > "$ENV_FILE" << 'EOF'
MYSQL_DATABASE=funddb
MYSQL_USER=fund
MYSQL_PASSWORD=fund-password
MYSQL_ROOT_PASSWORD=fund-root

REDIS_HOST=redis
REDIS_PORT=6379

DB_HOST=mysql
DB_PORT=3306
DB_NAME=${MYSQL_DATABASE}
DB_USERNAME=${MYSQL_USER}
DB_PASSWORD=${MYSQL_PASSWORD}

FUND_JWT_SECRET=change-me-super-long-secret

BACKEND_PORT=8080
FRONTEND_PORT=8081
EOF
    echo "已生成默认 .env 文件，请按需修改：$ENV_FILE"
  fi
}

detect_compose() {
  if command -v docker-compose >/dev/null 2>&1; then
    echo "docker-compose"
  elif docker compose version >/dev/null 2>&1; then
    echo "docker compose"
  else
    echo ""
  fi
}

main() {
  if ! command -v docker >/dev/null 2>&1; then
    echo "错误：未检测到 docker，请先安装 Docker。" >&2
    exit 1
  fi

  local ACTION="${1:-up}"
  local DC_CMD
  DC_CMD="$(detect_compose)"

  if [ -z "$DC_CMD" ]; then
    echo "错误：未检测到 docker-compose 或 docker compose，请先安装 Docker Compose。" >&2
    exit 1
  fi

  case "$ACTION" in
    up|start)
      ensure_env

      # 加载 .env 以便脚本内部使用端口等变量
      # shellcheck disable=SC1090
      set -a
      . "$ENV_FILE"
      set +a

      echo "开始构建镜像... ($DC_CMD build)"
      $DC_CMD build

      echo "以后台模式启动服务... ($DC_CMD up -d)"
      $DC_CMD up -d

      local FE_PORT BE_PORT
      FE_PORT="${FRONTEND_PORT:-8081}"
      BE_PORT="${BACKEND_PORT:-8080}"

      echo
      echo "================ 部署完成 ================"
      echo "前端访问地址：  http://localhost:${FE_PORT}"
      echo "后端健康检查：  http://localhost:${BE_PORT}/actuator/health (如已开启 Actuator)"
      echo
      echo "查看日志："
      echo "  $DC_CMD logs -f backend"
      echo "  $DC_CMD logs -f frontend"
      echo
      echo "停止服务：bash deploy.sh stop"
      echo "停止并删除：bash deploy.sh down"
      echo "========================================="
      ;;
    stop)
      echo "停止容器..."
      $DC_CMD stop
      ;;
    down)
      echo "停止并移除容器与网络..."
      $DC_CMD down
      ;;
    *)
      echo "用法："
      echo "  bash deploy.sh           # 构建并启动 (等价于 up)"
      echo "  bash deploy.sh up        # 构建并启动"
      echo "  bash deploy.sh stop      # 停止容器"
      echo "  bash deploy.sh down      # 停止并删除容器与网络"
      exit 1
      ;;
  esac
}

main "$@"
