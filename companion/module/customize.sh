[ "$(getprop ro.product.model)" = A8110 ] || abort "A8110 only"
[ "$API" = 29 ] || abort "Android 10 only"
set_perm_recursive "$MODPATH" 0 0 0755 0644
set_perm "$MODPATH/service.sh" 0 0 0755
set_perm "$MODPATH/uninstall.sh" 0 0 0755
