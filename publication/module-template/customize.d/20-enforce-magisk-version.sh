# Enforce Magisk version, skip for KernelSU or APatch
# Supported Magisk version: 24000+

if [ "$KSU" ]
then
    ui_print "- KernelSU 版本：$KSU_VER（ksud: $KSU_VER_CODE - kernel: $KSU_KERNEL_VER_CODE）"
elif [ "$APATCH" ]
then
    ui_print "- APatch 版本：$APATCH_VER（$APATCH_VER_CODE）"
else
    [ "$MAGISK_VER_CODE" -lt 24000 ] && abort "! 不支持的 Magisk 版本：$MAGISK_VER_CODE（需要 24000 及以上）"

    ui_print "- Magisk 版本：$MAGISK_VER（$MAGISK_VER_CODE）"
fi
