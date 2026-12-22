#!/system/bin/sh
# Run as root to restore this backup's previous manager and configuration.
HMA_MM_SAVED_DIR="${0%/*}"
[ -f "$HMA_MM_SAVED_DIR/backup-verified" ] || {
    echo '此备份未完成校验，已保留当前安装的管理器' >&2
    exit 1
}
MODPATH="$HMA_MM_SAVED_DIR/recovery"
ui_print() { echo "$*"; }
. "$MODPATH/migration/manager-migration.sh"
HMA_MM_BACKUP="$HMA_MM_SAVED_DIR"
HMA_MM_USERS="$(cat "$HMA_MM_BACKUP/users.txt")"
HMA_MM_FIRST="$(printf '%s\n' "$HMA_MM_USERS" | head -n 1)"
[ -n "$HMA_MM_FIRST" ] || { echo '保存的管理器用户列表为空' >&2; exit 1; }
hma_mm_rollback || {
    echo RECOVERY_REQUIRED > "$HMA_MM_BACKUP/status.txt"
    echo "已保留恢复数据：$HMA_MM_BACKUP" >&2
    exit 1
}
