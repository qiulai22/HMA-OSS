#!/system/bin/sh
if (
    . "$MODPATH/migration/manager-migration.sh"
    hma_install_manager "$MODPATH/manager.apk"
); then
    ui_print "- HMA 管理器安装完成"
else
    abort "! HMA 管理器安装中断"
fi
