# This package contains the ARM64 UID backend only.
[ "$ARCH" = "arm64" ] || abort "! 此 HMA UID 模块仅支持 ARM64（arm64-v8a）架构"
ui_print "- ARM64 UID 后端已就绪"
