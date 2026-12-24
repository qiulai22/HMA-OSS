#!/system/bin/sh
# HMA-specific signature/version migration. No backups are kept.

HMA_MM_PKG=org.frknkrc44.hma_oss

hma_mm_command() {
    # Android shell commands pass stdout/stderr descriptors to system_server.
    local output status
    output="$("$@" 2>&1)"
    status=$?
    printf '%s\n' "$output"
    # Android reports a successful install with warnings using a nonzero exit code.
    if [ "$status" -ne 0 ] && [ "$1" = pm ]; then
        case "$2" in
            install|install-commit)
                if printf '%s\n' "$output" | grep -Fx 'Completed with warning(s)' >/dev/null; then
                    return 0
                fi
                ;;
        esac
    fi
    return "$status"
}

hma_mm_install_apk() {
    local user="$1" apk="$2" replace="$3" size
    size="$(stat -c %s "$apk")" || return 1
    if [ "$replace" = 1 ]; then
        cat "$apk" | hma_mm_command pm install -r --user "$user" -S "$size"
    else
        cat "$apk" | hma_mm_command pm install --user "$user" -S "$size"
    fi
}

hma_mm_installed() {
    pm list packages --user "$1" "$HMA_MM_PKG" 2>/dev/null | grep -Fx "package:$HMA_MM_PKG" >/dev/null
}

hma_mm_users() {
    local candidate listing candidates packages
    listing="$(hma_mm_command pm list users)" || return 1
    candidates="$(printf '%s\n' "$listing" | sed -n 's/.*UserInfo{\([0-9][0-9]*\):.*/\1/p')"
    [ -n "$candidates" ] || return 1
    for candidate in $candidates; do
        packages="$(pm list packages --user "$candidate" "$HMA_MM_PKG" 2>&1)" || return 1
        printf '%s\n' "$packages" | grep -Fx "package:$HMA_MM_PKG" >/dev/null && echo "$candidate"
    done
    return 0
}

hma_mm_cleanup() {
    # 安装完成后清理历史遗留的备份目录与迁移日志
    rm -rf /data/adb/hma_oss_manager_backup /data/adb/hma_uid_backups 2>/dev/null || true
    rm -f "$MODPATH/manager-migration.log" 2>/dev/null || true
}

hma_install_manager() {
    local apk="$1" output error user
    HMA_MM_USERS="$(hma_mm_users)" || abort "! 无法枚举 Android 用户；已保留现有管理器"
    HMA_MM_FIRST="$(printf '%s\n' "$HMA_MM_USERS" | head -n 1)"
    if [ -z "$HMA_MM_FIRST" ]; then
        ui_print "- 正在为用户 0 安装 HMA 管理器"
        hma_mm_install_apk 0 "$apk" 1 || abort "! HMA 管理器安装失败"
        hma_mm_cleanup
        return 0
    fi
    ui_print "- 正在为用户 $HMA_MM_FIRST 更新 HMA 管理器"
    if output="$(hma_mm_install_apk "$HMA_MM_FIRST" "$apk" 1)"; then
        hma_mm_cleanup
        return 0
    fi
    printf '%s\n' "$output"
    error="$output"
    # 原版/其他签名版本或更高版本号会导致覆盖安装失败，需要先卸载旧管理器再安装。
    printf '%s\n' "$error" | grep -E 'INSTALL_FAILED_UPDATE_INCOMPATIBLE|INSTALL_FAILED_VERSION_DOWNGRADE' >/dev/null || \
        abort "! HMA 管理器更新失败；已保留现有应用与配置"
    for user in $HMA_MM_USERS; do
        output="$(hma_mm_command am get-started-user-state "$user")" || \
            abort "! 无法检查用户 $user 的状态；已保留现有管理器"
        case "$output" in
            RUNNING_UNLOCKED*) ;;
            *) abort "! 请先解锁用户 $user 后重试；已保留现有管理器" ;;
        esac
    done
    ui_print "- 检测到原版或其他签名/版本的 HMA 管理器，正在卸载旧版并安装 HMA-OSS UID 管理器"
    hma_mm_command pm uninstall "$HMA_MM_PKG" >/dev/null 2>&1 || abort "! 卸载旧 HMA 管理器失败"
    for user in $HMA_MM_USERS; do
        hma_mm_install_apk "$user" "$apk" 0 >/dev/null 2>&1 || \
            abort "! 用户 $user 的 HMA 管理器安装失败；请重新刷入模块"
    done
    hma_mm_cleanup
    ui_print "- HMA-OSS UID 管理器已重新安装"
}
