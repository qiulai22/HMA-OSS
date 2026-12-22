#!/system/bin/sh
if (
    . "$MODPATH/migration/manager-migration.sh"
    trap 'hma_mm_on_exit $?' EXIT
    trap 'exit 130' INT
    trap 'exit 143' TERM HUP
    hma_install_manager "$MODPATH/manager.apk"
); then
    ui_print "- HMA 管理器安装完成"
else
    abort "! HMA 管理器安装中断；请查看迁移日志和已保留的备份"
fi
