# Enforce device arch
# Supported abis: arm64-v8a armeabi-v7a x86_64 x86

[ "$ARCH" != "arm" ] && [ "$ARCH" != "arm64" ] && [ "$ARCH" != "x86" ] && [ "$ARCH" != "x64" ] && abort "! 不支持的设备架构：$ARCH"

ui_print "- 设备架构：$ARCH"
