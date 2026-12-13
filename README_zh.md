# PicoNeverSleep Split

[English](README.md) · [安装包下载](https://github.com/Enderingit/PicoNeverSleep/releases) · [源码构建](SPLIT.md)

基于 [chaixshot/PicoNeverSleep](https://github.com/chaixshot/PicoNeverSleep/tree/471aa246101cbcdfed3cc974236cc750b5cd66d5) 的独立改版。摘下头显时可以只关屏，让系统继续运行。LSPosed 负责面板和音量键，Magisk 模块负责防休眠和屏幕控制。**请保持 `[SharedUID] Android System` 的 Root 权限为拒绝。**

实测机型：PICO 4 Pro A8110，PICO OS 5.13.7.S，Android 10。安装器会检查机型与 Android API 级别，其他固件未验证。

## 安装

1. 如果装过原版，先关闭「永不休眠」，再到 Vector / LSPosed 停用原版。可以保留原版 APK 方便回退。
2. 安装 `PicoNeverSleep-Split.apk`，在 Vector / LSPosed 启用 **PicoNeverSleep Split**，作用域选择「系统框架」与 PICO 设置（`com.picovr.settings`）。
3. 在 Magisk 里从本地安装 `PicoNeverSleep-Split-Magisk.zip`，然后重启。不要安装 GitHub 自动生成的 Source code 压缩包。

## 使用

在快捷面板点「永不休眠」，或同时长按音量加和音量减两秒。保留双音提示，模块不再强制把媒体音量调到最大。开关状态重启后保留。

开启后，摘下头显会按系统设置的延时关屏；重新佩戴时，服务会请求亮屏。它不会主动唤醒本来就已休眠的头显。关闭后交回系统管理。传感器读数异常或熄屏延时为 `65535` 时，服务跳过熄屏。

面板显示的是请求状态。Magisk 服务约每秒读取一次固定开关，只接受 `1` 为开启。服务从自己的模块目录加载 `guardian.jar`，不会以 Root 身份加载 APK。

## 回退

关闭开关并等两秒，在 Vector 停用 Split，在 Magisk 移除配套模块，然后重启。可卸载 Split APK。想使用系统默认休眠时，两个版本都停用即可。若无法操作面板，可以在已连接的电脑上执行：

```sh
adb -d shell settings put global pico_split_never_sleep_enabled 0
```

## 验证范围

电脑测试覆盖摘下延时、重新佩戴逻辑、关闭开关、传感器异常和系统休眠。真机已验证 Magisk 开机自启、Vector 两处挂钩注册和 ADB 切换开关时的面板监听。未佩戴时，约 10 秒后屏幕关闭，超过原 15 秒休眠延时后系统仍为 `Awake`；关闭开关后屏幕恢复，防休眠属性归零。

实际点击面板、长按实体音量键、重新佩戴自动亮屏及 VRChat 串流仍待真机验证。

原作者 chaixshot · [MIT 许可](LICENSE)
