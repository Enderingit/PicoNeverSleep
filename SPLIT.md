# Build PicoNeverSleep Split / 源码构建

[Installation](README.md) · [安装与回退](README_zh.md)

Use Windows, Python 3.11, a JDK with `javac`, `java`, `jar` and `keytool` on PATH (tested with JDK 22), Android SDK Platform 35, Build Tools 35, and the [Xposed API 82 JAR](https://api.xposed.info/de/robv/android/xposed/api/82/api-82.jar). The standalone script builds both components. The Gradle app project alone does not package the companion.

在仓库根目录执行以下命令，将三个参数替换为实际路径。`--build-tools` 指向包含 `aapt2.exe` 的目录。

```powershell
python build_split.py --android-jar C:\Android\platforms\android-35\android.jar --build-tools C:\Android\build-tools\35.0.0 --xposed-jar C:\Android\api-82.jar
```

The script runs the display policy tests, builds both DEX files, signs and verifies the APK, and writes the APK, Magisk ZIP and SHA-256 checksums to `build/split/`. The companion is packaged from a fixed list of files under `companion/module/` plus its own DEX JAR. Its entry point is `local.pico.sleep.Guardian`.

首次运行会在用户主目录下的 `.pico-never-sleep-split/` 生成本地签名文件。也可以通过 `--keys` 指向仓库外的私有目录。请妥善保管 `split.p12` 和 `split.pw`，不要提交或上传。自行签名的 APK 不能直接覆盖不同签名的安装包。

Signing files are generated under `~/.pico-never-sleep-split/` unless `--keys` specifies another directory. Keep these files private and reuse them for upgrades. A build signed with a different key cannot update an existing APK in place.
