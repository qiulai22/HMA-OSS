#!/system/bin/sh

# Enforce KernelSU kernel and manager versions matched

if [ "$KSU" ]; then
    KSU_VERSION_MISMATCH_WARN="! 警告：KernelSU 管理器版本（$KSU_VER_CODE）与内核驱动版本（$KSU_KERNEL_VER_CODE）不匹配！HMA-OSS 不对由此引发的系统异常负责，且模块可能无法激活！"
    INSTALLER_CONTINUE_MSG(){
        echo "- 安装将在 $1 秒后继续"
    }

    # kernel and manager version mismatch
    if [ "$KSU_VER_CODE" != "$KSU_KERNEL_VER_CODE" ]; then
        ui_print "$KSU_VERSION_MISMATCH_WARN"
        ui_print "$(INSTALLER_CONTINUE_MSG 5)"
        sleep 5
    fi
fi
