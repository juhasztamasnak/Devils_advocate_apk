"""Check Android release metadata without signing or publishing."""
from pathlib import Path
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
NAME = 'Devils_advocate_apk'
ENTRY = 'android/AndroidManifest.xml'


def required(path):
    item = ROOT / path
    if not item.is_file() or item.is_symlink() or not item.stat().st_size:
        raise ValueError(f'Missing or invalid resource: {path}')
    return item


def check():
    for path in [ENTRY, 'README.md', 'AGENTS.md', 'ROADMAP.md', 'CHANGELOG.md',
                 'docs/testing.md', 'docs/architecture.md', 'docs/release.md']:
        required(path)
    manifest = ET.parse(ROOT / ENTRY).getroot()
    required('build-android.ps1')
    return manifest.attrib['{http://schemas.android.com/apk/res/android}versionName']


if __name__ == '__main__':
    print(NAME, check(), 'OK')
