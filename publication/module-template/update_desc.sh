#!/system/bin/sh

# If you run this by hand, please use ./update_desc.sh or use full path
#  instead of 'sh update_desc.sh' after cd
MODDIR="${0%/*}"

ORIG_DESC=$(grep "^description=" "$MODDIR/module.prop.bak" | cut -d= -f2-)
ORIG_DESC_FIX=$(printf '%s\n' "$ORIG_DESC" | sed 's/[&/\]/\\&/g')

STATUS_FILE=$(printf '%s' /data/misc/hide_my_applist_*/status.json)

if [ -z "$STATUS_FILE" ] || [ ! -s "$STATUS_FILE" ]; then
    MODE="0"
else
    MODE=$(grep -o '"workMode":[0-9]*' $STATUS_FILE | cut -f2 -d:)
fi

case "$MODE" in
    1) STATUS="[✅ 运行中]" ;;
    2) STATUS="[⚠️ 兼容模式]" ;;
    3) STATUS="[⏳ 启动中]" ;;
    4) STATUS="[❌ 服务异常]" ;;
    *) STATUS="[❔ 等待服务]" ;;
esac

sed -i "s/^description=.*/description=$STATUS $ORIG_DESC_FIX/" "$MODDIR/module.prop"
