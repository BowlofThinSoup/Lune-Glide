#!/usr/bin/env python3
"""Run Plugin Verifier and reject Internal API usage before marketplace submission."""
import argparse
import json
import pathlib
import subprocess
import tempfile
import xml.etree.ElementTree as ET
import zipfile
import io

ROOT = pathlib.Path(__file__).resolve().parents[1]

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('--verifier', required=True, type=pathlib.Path, help='Official Plugin Verifier CLI JAR')
    parser.add_argument('--package', type=pathlib.Path, help='Defaults to the current built plugin ZIP')
    parser.add_argument('--idea-home', type=pathlib.Path, help='Defaults to the SDK recorded by build.py')
    args = parser.parse_args()
    sdk = json.loads((ROOT / 'build/sdk.json').read_text())
    version = ET.parse(ROOT / 'src/main/resources/META-INF/plugin.xml').getroot().findtext('version')
    package = (args.package or ROOT / f'build/distributions/lune-glide-jetbrains-{version}.zip').resolve()
    with zipfile.ZipFile(package) as outer:
        with zipfile.ZipFile(io.BytesIO(outer.read('neovide-cursor/lib/neovide-cursor.jar'))) as jar:
            descriptor = ET.fromstring(jar.read('META-INF/plugin.xml'))
    version = descriptor.findtext('version')
    plugin_id = descriptor.findtext('id')
    run_dir = pathlib.Path(tempfile.mkdtemp(prefix='plugin-verifier-', dir=ROOT / 'build'))
    reports = run_dir / 'reports'
    reports.mkdir()
    result = subprocess.run([
        sdk['java'], f'-Duser.home={run_dir / "cache"}', '-jar', str(args.verifier.resolve()), 'check-plugin', str(package),
        str((args.idea_home or pathlib.Path(sdk['idea'])).resolve()),
        '-verification-reports-dir', str(reports), '-offline',
    ], stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True)
    (reports / 'console.log').write_text(result.stdout)
    print('Full report:', reports, flush=True)
    verdicts = list(reports.glob(f'*/plugins/{plugin_id}/{version}/verification-verdict.txt'))
    if result.returncode or not verdicts:
        raise SystemExit('FAIL: verifier failed or did not produce a verdict; inspect console.log')
    failed = False
    for verdict in verdicts:
        text = verdict.read_text().strip()
        print(text)
        internal = verdict.with_name('internal-api-usages.txt')
        if not text.startswith('Compatible.') or (internal.exists() and internal.read_text().strip()) or 'internal API' in text:
            failed = True
            if internal.exists():
                print(internal.read_text())
    if failed:
        raise SystemExit('FAIL: incompatibility or Internal API usage blocks release')
    print('PASS: compatible with checked IDE and no Internal API usage. Experimental API findings still require review; marketplace approval is separate.')

if __name__ == '__main__':
    main()
