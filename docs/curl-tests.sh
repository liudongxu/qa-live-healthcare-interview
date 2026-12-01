#!/usr/bin/env bash
# 使用 curl 覆盖本次需求涉及的全部接口，并生成 docs/TEST_REPORT.md
set -uo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"

BASE_URL="${BASE_URL:-http://localhost:8080}"
REPORT_FILE="${REPORT_FILE:-$ROOT_DIR/docs/TEST_REPORT.md}"
PY="${PY:-}"
if [ -z "$PY" ]; then
  for candidate in python3 python; do
    if command -v "$candidate" >/dev/null 2>&1 && "$candidate" -c 'import sys' >/dev/null 2>&1; then
      PY="$candidate"
      break
    fi
  done
fi
if [ -z "$PY" ]; then
  echo "未找到可用的 Python 解释器（python3 或 python）" >&2
  exit 1
fi
MODE="${QA_DATA_MODE:-mysql}"

TMP_DIR="$(mktemp -d)"
trap 'rm -rf "$TMP_DIR"' EXIT

TOTAL=0
PASSED=0
FAILED=0
NAMES=()
METHODS=()
PATHS=()
STATUSES=()
DETAILS=()

REGISTER_USER="apitest$(date +%s)"

json_value() {
  "$PY" - "$1" "$2" <<'PY'
import json
import sys

try:
    with open(sys.argv[1], encoding="utf-8") as handle:
        value = json.load(handle)
    for part in [part for part in sys.argv[2].split(".") if part]:
        if isinstance(value, dict):
            value = value.get(part)
        elif isinstance(value, list) and part.isdigit():
            value = value[int(part)]
        else:
            value = None
        if value is None:
            break
    if isinstance(value, (dict, list)):
        print(json.dumps(value, ensure_ascii=False))
    elif value is None:
        print("")
    else:
        print(value)
except Exception:
    print("")
PY
}

json_len() {
  "$PY" - "$1" "$2" <<'PY'
import json
import sys

try:
    with open(sys.argv[1], encoding="utf-8") as handle:
        value = json.load(handle)
    for part in [part for part in sys.argv[2].split(".") if part]:
        if isinstance(value, dict):
            value = value.get(part)
        else:
            value = None
        if value is None:
            break
    print(len(value) if isinstance(value, list) else -1)
except Exception:
    print(-1)
PY
}

mark() {
  local index="$1" ok="$2" text="$3"
  local i=$((index - 1))
  if [ "$ok" = "1" ]; then
    DETAILS[$i]="${DETAILS[$i]}；${text}"
    return
  fi
  if [ "${STATUSES[$i]}" = "PASS" ]; then
    STATUSES[$i]="FAIL"
    FAILED=$((FAILED + 1))
    PASSED=$((PASSED - 1))
  fi
  DETAILS[$i]="${DETAILS[$i]}；${text}"
}

request() {
  local name="$1" method="$2" path="$3" expected="$4" data="${5:-}" auth="${6:-}"
  TOTAL=$((TOTAL + 1))
  local header_file="$TMP_DIR/h$TOTAL"
  local body_file="$TMP_DIR/b$TOTAL"
  local args=(-sS --max-time 10 -D "$header_file" -o "$body_file" -w '%{http_code}' -X "$method" "${BASE_URL}${path}")

  if [ -n "$data" ]; then
    args+=(-H 'Content-Type: application/json' --data "$data")
  fi
  if [ -n "$auth" ]; then
    args+=(-H "Authorization: Bearer $auth")
  fi

  local code
  code="$(curl "${args[@]}" 2>"$TMP_DIR/curl_error" || true)"
  code="$(printf '%s' "$code" | tr -d '\r\n[:space:]')"
  [ -z "$code" ] && code="000"

  local body
  body="$(tr -d '\r\n' < "$body_file" | head -c 300)"

  NAMES+=("$name")
  METHODS+=("$method")
  PATHS+=("$path")
  if [ "$code" = "$expected" ]; then
    STATUSES+=("PASS")
    DETAILS+=("HTTP $code")
    PASSED=$((PASSED + 1))
  else
    STATUSES+=("FAIL")
    DETAILS+=("期望 HTTP $expected，实际 HTTP $code；响应：${body:-空}")
    FAILED=$((FAILED + 1))
  fi
}

check_field() {
  local index="$1" field="$2" expected="$3" label="$4"
  local actual
  actual="$(json_value "$TMP_DIR/b$index" "$field")"
  if [ "$actual" = "$expected" ]; then
    mark "$index" 1 "$label=$actual"
  else
    mark "$index" 0 "$label 期望=$expected 实际=${actual:-空}"
  fi
}

check_not_empty() {
  local index="$1" field="$2" label="$3"
  local actual
  actual="$(json_value "$TMP_DIR/b$index" "$field")"
  if [ -n "$actual" ]; then
    mark "$index" 1 "$label 已返回"
  else
    mark "$index" 0 "$label 未返回"
  fi
}

check_empty() {
  local index="$1" field="$2" label="$3"
  local actual
  actual="$(json_value "$TMP_DIR/b$index" "$field")"
  if [ -z "$actual" ]; then
    mark "$index" 1 "$label 未泄露"
  else
    mark "$index" 0 "$label 泄露：$actual"
  fi
}

check_len() {
  local index="$1" field="$2" expected="$3" label="$4"
  local actual
  actual="$(json_len "$TMP_DIR/b$index" "$field")"
  if [ "$actual" = "$expected" ]; then
    mark "$index" 1 "$label=$actual"
  else
    mark "$index" 0 "$label 期望=$expected 实际=$actual"
  fi
}

echo "开始接口测试：${BASE_URL}（数据模式：${MODE}）"

# 1. 健康检查
request "健康检查" GET "/actuator/health" 200
check_field 1 "status" "UP" "服务状态"

# 2. 医生全量列表
request "医生列表" GET "/api/doctors" 200
check_len 2 "" 5 "医生数量"
check_field 2 "0.id" "doc001" "首位医生"
check_empty 2 "0.passwordHash" "密码哈希"

# 3. 在线医生列表
request "在线医生列表" GET "/api/doctors/active" 200
check_len 3 "" 4 "在线医生数量"

# 4. 医生正确登录
request "医生登录-成功" POST "/api/doctors/login" 200 \
  '{"username":"dr-zhang-wei","password":"123456"}'
check_not_empty 4 "token" "医生 Token"
check_field 4 "doctor.username" "dr-zhang-wei" "医生用户名"

# 5. 医生错误密码
request "医生登录-错误密码" POST "/api/doctors/login" 401 \
  '{"username":"dr-zhang-wei","password":"wrong-password"}'
check_field 5 "status" "401" "错误状态码"

# 6. 患者注册
REGISTER_BODY="$(printf '{"username":"%s","password":"123456","displayName":"API Test Patient","birthday":"1995-05-05","phone":"13800000000"}' "$REGISTER_USER")"
request "患者注册-成功" POST "/api/auth/register" 200 "$REGISTER_BODY"
check_not_empty 6 "token" "注册 Token"
check_field 6 "user.username" "$REGISTER_USER" "注册用户名"

# 7. 重复注册
request "患者注册-重复用户名" POST "/api/auth/register" 409 "$REGISTER_BODY"
check_field 7 "status" "409" "冲突状态码"

# 8. 演示账号登录
request "患者登录-成功" POST "/api/auth/login" 200 \
  '{"username":"patient_demo","password":"123456"}'
PATIENT_TOKEN="$(json_value "$TMP_DIR/b8" "token")"
check_not_empty 8 "token" "患者 Token"
check_field 8 "user.username" "patient_demo" "患者用户名"

# 9. 恢复会话
request "恢复会话-成功" GET "/api/auth/me" 200 "" "$PATIENT_TOKEN"
check_field 9 "username" "patient_demo" "当前用户"

# 10. 无 Token 恢复会话
request "恢复会话-缺少 Token" GET "/api/auth/me" 401
check_field 10 "status" "401" "鉴权状态码"

# 11. 患者错误密码
request "患者登录-错误密码" POST "/api/auth/login" 401 \
  '{"username":"patient_demo","password":"wrong-password"}'
check_field 11 "status" "401" "错误状态码"

# 12. 注册账号登录
request "注册账号登录" POST "/api/auth/login" 200 \
  "$(printf '{"username":"%s","password":"123456"}' "$REGISTER_USER")"
check_not_empty 12 "token" "注册账号 Token"

# 13. 退出登录
request "退出登录" POST "/api/auth/logout" 200 "" "$PATIENT_TOKEN"
check_field 13 "message" "已退出登录" "退出消息"

# 14. 退出后 Token 失效
request "退出后会话失效" GET "/api/auth/me" 401 "" "$PATIENT_TOKEN"
check_field 14 "status" "401" "失效状态码"

mkdir -p "$(dirname "$REPORT_FILE")"
ROWS=()
for i in "${!NAMES[@]}"; do
  ROWS+=("| $((i + 1)) | ${NAMES[$i]} | \`${METHODS[$i]} ${PATHS[$i]}\` | ${STATUSES[$i]} | ${DETAILS[$i]} |")
done

{
  echo "# API 测试报告"
  echo
  echo "- 执行时间：$(date '+%Y-%m-%d %H:%M:%S %z')"
  echo "- 服务地址：\`${BASE_URL}\`"
  echo "- 数据模式：\`${MODE}\`"
  echo "- 生成方式：\`docs/curl-tests.sh\`"
  echo
  echo "## 结果汇总"
  echo
  echo "- 用例总数：${TOTAL}"
  echo "- 通过：${PASSED}"
  echo "- 失败：${FAILED}"
  echo
  echo "## 测试明细"
  echo
  echo "| # | 用例 | 接口 | 结果 | 说明 |"
  echo "|---:|---|---|---|---|"
  printf '%s\n' "${ROWS[@]}"
  echo
  echo "## 覆盖范围"
  echo
  echo "医生列表、在线医生列表、医生登录、患者注册、患者登录、恢复会话、退出登录，以及对应的鉴权/冲突/错误密码异常场景。"
  echo
  echo "## 备注"
  echo
  if [ "$MODE" = "memory" ]; then
    echo "本次使用 \`QA_DATA_MODE=memory\` 验证接口逻辑；MySQL 容器部署请按 \`docs/API_TEST.md\` 执行，接口行为一致。"
  else
    echo "本次使用 MySQL 数据模式，docker-compose 创建的数据库作为数据源。"
  fi
} > "$REPORT_FILE"

echo "测试完成：共 ${TOTAL} 项，通过 ${PASSED} 项，失败 ${FAILED} 项"
echo "报告已写入：${REPORT_FILE}"

if [ "$FAILED" -gt 0 ]; then
  exit 1
fi
