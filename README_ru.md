# PicoNeverSleep Split

[English](README.md) · [中文](README_zh.md) · [Скачать](https://github.com/Enderingit/PicoNeverSleep/releases)

Это форк [chaixshot/PicoNeverSleep](https://github.com/chaixshot/PicoNeverSleep) для PICO 4 Pro A8110. Проверено на PICO OS 5.13.7.S, Android 10. За управление дисплеем отвечает отдельный модуль Magisk. **Не предоставляйте `[SharedUID] Android System` доступ к Root.**

1. Выключите Never Sleep и отключите оригинальный модуль в Vector / LSPosed.
2. Установите `PicoNeverSleep-Split.apk`. Включите PicoNeverSleep Split для System Framework и `com.picovr.settings`.
3. Установите `PicoNeverSleep-Split-Magisk.zip` в Magisk и перезагрузите устройство.

Нажмите Never Sleep на панели быстрых настроек или удерживайте обе кнопки громкости две секунды. При снятии гарнитуры экран выключается с системной задержкой, а устройство продолжает работать. Физические кнопки, нажатие на плитку, повторное надевание и стриминг VRChat пока не проверены на устройстве.

Чтобы вернуться к штатному режиму, выключите Never Sleep, подождите две секунды, отключите Split в Vector, удалите его модуль Magisk и перезагрузите устройство.

[Лицензия MIT](LICENSE)
