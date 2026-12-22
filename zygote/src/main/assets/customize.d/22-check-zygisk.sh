#!/system/bin/sh

# check for a Zygisk framework was installed and enabled

ZYGISK_DETECTED_MSG(){
    ui_print "- 已检测到 $1 框架"
}
FALLBACK_ZYGISK_NAME="Zygisk"
ZYGISK_MULTI_ERR="! 检测到多个 Zygisk 框架，为避免冲突，安装程序已退出"
ZYGISK_NOT_FOUND_ERR="! 未找到已知的 Zygisk 框架（例如 ZygiskNext），HMA-OSS 需要 Zygisk 才能正常运行，安装程序已退出"

for folder in /data/adb/modules/* /data/adb/modules_update/*
do
    ([ -f "$folder/disable" ] || [ -f "$folder/remove" ]) && continue
    [ ! -f "$folder/bin/zygiskd" ] && [ ! -f "$folder/bin/zygiskd64" ] && continue

    NAME=$(grep "^name=" "$folder/module.prop" | cut -f2 -d"=")
    [ -n "$ZYGISK_NAME" ] && [ "$NAME" != "$ZYGISK_NAME" ] && abort "$ZYGISK_MULTI_ERR"
    ZYGISK_NAME=$NAME
done

if [ -z "$ZYGISK_NAME" ]
then
    if [ "$ZYGISK_ENABLED" == "1" ]
    then
        ZYGISK_NAME="$FALLBACK_ZYGISK_NAME"
    else
        # because ZYGISK_ENABLED is not working properly
        MAGISK_ZYGISK=$(magisk --sqlite "SELECT value FROM settings WHERE key = 'zygisk'" 2> /dev/null | cut -f2 -d=)

        if [ "$MAGISK_ZYGISK" == "1" ]
        then
            ZYGISK_NAME="$FALLBACK_ZYGISK_NAME"
        fi
    fi
fi

# not installed zygisk
if [ -z "$ZYGISK_NAME" ]; then
    abort "$ZYGISK_NOT_FOUND_ERR"
else
    ZYGISK_DETECTED_MSG "$ZYGISK_NAME"
fi
