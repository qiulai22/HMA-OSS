# Enforce android sdk version
# from module.prop

MODULE_MIN_SDK=$(grep_prop minSdkVersion "$MODPATH/module.prop")
MODULE_MAX_SDK=$(grep_prop maxSdkVersion "$MODPATH/module.prop")

[ -n "$MODULE_MIN_SDK" ] && [ "$API" -lt "$MODULE_MIN_SDK" ] && abort "! 不支持的设备 API：$API（最低要求 $MODULE_MIN_SDK）"
[ -n "$MODULE_MAX_SDK" ] && [ "$API" -gt "$MODULE_MAX_SDK" ] && abort "! 不支持的设备 API：$API（最高支持 $MODULE_MAX_SDK）"

ui_print "- 设备平台：Android API $API"
