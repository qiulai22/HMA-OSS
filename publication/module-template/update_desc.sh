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

# Show the UID filter state next to the service state when available.
UID_STATE=""
for uid_active in /data/misc/hide_my_applist_*/uid_scope/active; do
    [ -f "$uid_active" ] || continue
    first=$(head -n 1 "$uid_active" 2>/dev/null | tr -d '\r\n')
    if [ "$first" = "OFF" ]; then
        UID_STATE="[UID 过滤关闭]"
        break
    fi
    gen=$(printf '%s\n' "$first" | awk '{print $2}')
    summary="${uid_active%/active}/$gen/summary"
    count=""
    if [ -f "$summary" ]; then
        count=$(sed -n 's/^packages=//p' "$summary" 2>/dev/null | tr -dc '0-9')
    fi
    if [ -n "$count" ]; then
        UID_STATE="[UID 过滤生效:${count}个应用]"
    else
        UID_STATE="[UID 过滤准备中]"
    fi
    break
done

if [ -n "$UID_STATE" ]; then
    sed -i "s/^description=.*/description=$STATUS $UID_STATE $ORIG_DESC_FIX/" "$MODDIR/module.prop"
else
    sed -i "s/^description=.*/description=$STATUS $ORIG_DESC_FIX/" "$MODDIR/module.prop"
fi
