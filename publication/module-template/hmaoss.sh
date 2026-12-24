#!/system/bin/sh

# ref: https://github.com/PerformanC/ReZygisk/blob/main/module/src/rezygisk.sh

set -e

# INFO: This script gets moved to /data/adb/boot-completed.d/hmaoss.sh

# INFO: This script is utilized so that when HMA-OSS is disabled, it still can clean up its
#         module.prop, making it not have traces of its old status.

MODDIR=/data/adb/modules/hma_oss_zygisk
ACTION="$MODDIR/action.sh"
ACTION_BAK="$MODDIR/action.sh.bak"
DISABLE="$MODDIR/disable"

# INFO: Resets HMA-OSS's module.prop to its default description without keeping a backup file.
if [ -f "$MODDIR/module.prop" ]; then
    sed -i 's/^description=.*/description=[⏳ 启动中]/' "$MODDIR/module.prop" 2>/dev/null || true
fi
rm -f "$MODDIR/module.prop.bak"

if [ -f "$DISABLE" ]; then
    if [ -f "$ACTION" ] && [ ! -f "$ACTION_BAK" ]; then
        mv "$ACTION" "$ACTION_BAK"
    fi
else
    if [ -f "$ACTION_BAK" ] && [ ! -f "$ACTION" ]; then
        mv "$ACTION_BAK" "$ACTION"
    fi

    (
        sleep 5

        try=1
        while [ "$try" -le 12 ]; do
            STATUS_FILE=$(printf '%s' /data/misc/hide_my_applist_*/status.json)
            [ -n "$STATUS_FILE" ] && [ -s "$STATUS_FILE" ] && break
            sleep 1
            try=$((try + 1))
        done

        # Keep refreshing while the system service is still starting up so the
        # module description does not stay at the transient "starting" state.
        try=1
        last_mode=""
        while [ "$try" -le 180 ]; do
            STATUS_FILE=$(printf '%s' /data/misc/hide_my_applist_*/status.json)
            if [ -n "$STATUS_FILE" ] && [ -s "$STATUS_FILE" ]; then
                mode=$(grep -o '"workMode":[0-9]*' "$STATUS_FILE" 2>/dev/null | cut -f2 -d:)
            else
                mode=""
            fi
            if [ "$mode" != "$last_mode" ]; then
                sh "$MODDIR/update_desc.sh"
                last_mode="$mode"
            fi
            case "$mode" in
                1|2|4) break ;;
            esac
            sleep 1
            try=$((try + 1))
        done
    ) &
fi

true
