"""Embed the separately built service dex and matching native loader into the manager."""
from pathlib import Path
import os
import subprocess
import zipfile

root = Path(__file__).resolve().parent
apks = list((root / 'zygote/build/outputs/apk/release').glob('*.apk'))
if len(apks) != 1:
    raise SystemExit(f'Expected one backend APK, got {apks}')

version_props = {}
version_file = root / 'version.properties'
if version_file.exists():
    for line in version_file.read_text().splitlines():
        if '=' in line and not line.lstrip().startswith('#'):
            key, value = line.split('=', 1)
            version_props[key.strip()] = value.strip()

base_version = version_props.get('versionName', '7.3.1')
base_code = int(version_props.get('versionCode', '7304700'))
suffix = os.environ.get('HMA_BUILD_SUFFIX', '').strip()
if not suffix:
    try:
        suffix = subprocess.check_output(
            ['git', 'rev-parse', '--short=8', 'HEAD'], cwd=root, text=True
        ).strip()
    except Exception:
        suffix = 'local'
app_version = f'{base_version}-{suffix}'
module_version = 'v' + app_version
version_code = os.environ.get('HMA_VERSION_CODE', '').strip() or str(base_code)

module_prop = (root / 'publication/module-template/module.prop').read_text()
module_prop = module_prop.replace('@MODULE_VERSION@', module_version)
module_prop = module_prop.replace('@VERSION_CODE@', str(version_code))

target = root / 'app/src/main/assets/uid-backend.zip'
target.parent.mkdir(parents=True, exist_ok=True)
with zipfile.ZipFile(apks[0]) as apk, zipfile.ZipFile(target, 'w', zipfile.ZIP_DEFLATED) as out:
    dex = [n for n in apk.namelist() if n.startswith('classes') and n.endswith('.dex')]
    if dex != ['classes.dex']:
        raise SystemExit(f'Unexpected backend dex layout: {dex}')
    out.writestr('payload/classes.dex', apk.read('classes.dex'))
    out.write(root / 'uid-native/build/arm64-v8a.so', 'payload/zygisk/arm64-v8a.so')
    out.write(root / 'uid-native/install-backend.sh', 'install-backend.sh')
    out.write(root / 'uid-native/restore-backend.sh', 'restore-backend.sh')
    out.writestr('payload/module.prop', module_prop)
print(f'Embedded backend payload: {target.stat().st_size} bytes ({module_version}, code {version_code})')
