from pathlib import Path
import argparse
import hashlib
import os
import secrets
import subprocess
import tempfile
import zipfile

ROOT = Path(__file__).resolve().parent
APP = ROOT / 'app/src/main'
COMPANION = ROOT / 'companion'


def run(*args):
    subprocess.run(args, check=True)


def dex(source, work, android, api, tools):
    classes = work / 'classes'
    classes.mkdir(parents=True)
    output = work / 'dex'
    output.mkdir()
    run('javac', '-encoding', 'UTF-8', '--release', '11', '-classpath',
        os.pathsep.join(map(str, [android, api])), '-d', classes, *source.rglob('*.java'))
    archive = work / 'classes.jar'
    run('jar', 'cf', archive, '-C', classes, '.')
    run('java', '-cp', tools / 'lib/d8.jar', 'com.android.tools.r8.D8', '--lib',
        android, '--classpath', api, '--min-api', '29', '--output', output, archive)
    return output


def sign(apk, destination, tools, keys):
    keys.mkdir(parents=True, exist_ok=True, mode=0o700)
    key, password = keys / 'split.p12', keys / 'split.pw'
    if key.exists() != password.exists():
        raise RuntimeError('Restore the missing signing file before rebuilding')
    if not password.exists():
        with password.open('x', encoding='ascii') as stream:
            stream.write(secrets.token_hex(32))
    os.environ['PICO_SIGNING_PW'] = password.read_text(encoding='ascii')
    if not key.exists():
        run('keytool', '-genkeypair', '-keystore', key, '-storepass:env', 'PICO_SIGNING_PW',
            '-alias', 'split', '-keyalg', 'RSA', '-keysize', '3072', '-validity', '10000',
            '-dname', 'CN=PicoNeverSleep Local Split')
    signer = ['java', '-jar', tools / 'lib/apksigner.jar']
    run(*signer, 'sign', '--ks', key, '--ks-pass', 'env:PICO_SIGNING_PW',
        '--v4-signing-enabled', 'false', '--out', destination, apk)
    run(*signer, 'verify', '--verbose', destination)


def build(args, work):
    tools = args.build_tools.resolve()
    android, api = args.android_jar.resolve(), args.xposed_jar.resolve()
    out = ROOT / 'build/split'
    out.mkdir(parents=True, exist_ok=True)
    run('javac', '-d', work, COMPANION / 'src/DisplayPolicy.java',
        COMPANION / 'test/DisplayPolicyTest.java')
    run('java', '-ea', '-cp', work, 'local.pico.sleep.DisplayPolicyTest')
    guardian = dex(COMPANION / 'src', work / 'guardian', android, api, tools)
    run('jar', 'cf', work / 'guardian.jar', '-C', guardian, 'classes.dex')
    module = out / 'PicoNeverSleep-Split-Magisk.zip'
    with zipfile.ZipFile(module, 'w', zipfile.ZIP_DEFLATED) as archive:
        for name in ['module.prop', 'service.sh', 'customize.sh', 'uninstall.sh', 'skip_mount']:
            archive.writestr(name, (COMPANION / 'module' / name).read_bytes().replace(b'\r\n', b'\n'))
        archive.write(work / 'guardian.jar', 'guardian.jar')

    manifest = work / 'AndroidManifest.xml'
    manifest.write_text((APP / manifest.name).read_text(encoding='utf8').replace(
        '<manifest ', '<manifest package="com.hamer.piconeversleep.split" '), encoding='utf8')
    resources, base, aligned = work / 'res.zip', work / 'base.apk', work / 'aligned.apk'
    run(tools / 'aapt2.exe', 'compile', '--dir', APP / 'res', '-o', resources)
    run(tools / 'aapt2.exe', 'link', '-I', android, '--manifest', manifest, '--min-sdk-version',
        '29', '--target-sdk-version', '37', '--version-code', '14', '--version-name',
        '1.3-split.1', '-A', APP / 'assets', '-o', base, resources)
    app = dex(APP / 'java', work / 'app', android, api, tools)
    run('jar', 'uf', base, '-C', app, 'classes.dex')
    run(tools / 'zipalign.exe', '-f', '4', base, aligned)
    apk = out / 'PicoNeverSleep-Split.apk'
    sign(aligned, apk, tools, args.keys.resolve())
    (out / 'SHA256SUMS.txt').write_text(''.join(
        f'{hashlib.sha256(p.read_bytes()).hexdigest()}  {p.name}\n' for p in [apk, module]),
        encoding='ascii', newline='\n')
    print(out)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description='Build Split APK and Magisk companion on Windows')
    for option in ['--android-jar', '--xposed-jar', '--build-tools']:
        parser.add_argument(option, type=Path, required=True)
    parser.add_argument('--keys', type=Path, default=Path.home() / '.pico-never-sleep-split')
    with tempfile.TemporaryDirectory() as temp:
        build(parser.parse_args(), Path(temp))
