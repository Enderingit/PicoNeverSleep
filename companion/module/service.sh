#!/system/bin/sh
MODDIR=${0%/*}
cd "$MODDIR" || exit 1
[ "$(getprop ro.product.model)" = A8110 ] || exit 1
[ "$(getprop ro.build.version.sdk)" = 29 ] || exit 1
until [ "$(getprop sys.boot_completed)" = 1 ]; do sleep 2; done
export CLASSPATH="$MODDIR/guardian.jar"
# Keep a bounded restart budget for a crashed VM. No APK or external class path.
for retry in 1 2 3; do
    /system/bin/app_process /system/bin --nice-name=pico.sleep.split local.pico.sleep.Guardian && exit 0
    sleep 2
done
if [ -f .owned ]; then
    setprop pvr.factorytest.never.sleep 0
fi
