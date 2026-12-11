"""Regression checks for deadlines and result handling, without network or a .NET SDK."""

import os
import importlib.util
from pathlib import Path
import shutil
import signal
import subprocess
import sys
import tempfile
import time
import unittest
from unittest import mock


ROOT = Path(__file__).resolve().parents[2]
DEADLINE = ROOT / 'ttt/nuget/run-with-timeout.py'
FINDINGS = '{"composites": [], "traversals": [], "triggeredTraversals": [{}]}'


class DriverTests(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory(prefix='ttt-nuget-test-')
        self.addCleanup(self.tmp.cleanup)
        self.root = Path(self.tmp.name)
        (self.root / 'ttt/nuget').mkdir(parents=True)
        (self.root / 'bin').mkdir()
        (self.root / 'experiments').mkdir()
        shutil.copy(ROOT / 'run-all-ttt-nuget.sh', self.root)
        shutil.copy(DEADLINE, self.root / 'ttt/nuget')
        self.env = dict(os.environ, PATH=f'{self.root / "bin"}:{os.environ["PATH"]}',
                        TTT_TIMEOUT_SECONDS='1')
        self.dotnet('10.0.400', 'Microsoft.NETCore.App 10.0.11 [/runtime path]')

    def dotnet(self, sdk, runtimes):
        fake = self.root / 'bin/dotnet'
        fake.write_text(f'#!/bin/bash\ncase "$1" in\n'
                        f'--version) echo "{sdk}";;\n'
                        f'--list-runtimes) echo "{runtimes}";;\nesac\n')
        fake.chmod(0o755)

    def package(self, name, body, cached=False):
        directory = self.root / 'experiments/Test/nuget' / name
        (directory / 'results').mkdir(parents=True)
        (directory / 'run-ttt.sh').write_text(
            '#!/bin/bash\ncd "$(dirname "$0")"\n' + body + '\n')
        if cached:
            findings = directory / 'results/findings.json'
            findings.write_text(FINDINGS)
            os.utime(findings, (1, 1))

    def run_driver(self, *args):
        return subprocess.run(['bash', str(self.root / 'run-all-ttt-nuget.sh'), *args],
                              env=self.env, capture_output=True, text=True, timeout=8)

    def test_trigger_exit_is_success_with_fresh_findings(self):
        self.package('Triggered', f"echo '{FINDINGS}' > results/findings.json\nexit 1")
        result = self.run_driver()
        self.assertEqual(result.returncode, 0, result.stdout + result.stderr)
        self.assertIn('ok=1 failed=0', result.stdout)
        self.assertIn('triggered=1', result.stdout)

    def test_stale_findings_do_not_hide_failure(self):
        self.package('Stale', 'exit 1', cached=True)
        result = self.run_driver()
        self.assertNotEqual(result.returncode, 0)
        self.assertIn('no fresh findings.json', result.stdout)

    def test_nonzero_failure_is_not_a_trigger_result(self):
        self.package('Broken', f"echo '{FINDINGS}' > results/findings.json\nexit 2")
        result = self.run_driver()
        self.assertNotEqual(result.returncode, 0)
        self.assertIn('exit 2', result.stdout)

    def test_malformed_findings_fail(self):
        self.package('Malformed', "echo '{broken' > results/findings.json")
        result = self.run_driver()
        self.assertNotEqual(result.returncode, 0)
        self.assertIn('findings.json unreadable', result.stdout)

    def test_timeout_ignores_cached_results_and_continues(self):
        self.package('AStalled', 'sleep 30', cached=True)
        self.package('BGood', f"echo '{FINDINGS}' > results/findings.json")
        result = self.run_driver()
        self.assertNotEqual(result.returncode, 0)
        self.assertIn('TIMEOUT', result.stdout)
        self.assertIn('ok=1 failed=1', result.stdout)

    def test_no_matching_packages(self):
        self.package('Unused', 'exit 99')
        result = self.run_driver('no-match')
        self.assertEqual(result.returncode, 0, result.stdout + result.stderr)
        self.assertIn('0 packages matching', result.stdout)

    def test_old_sdk_and_missing_runtime_fail_before_experiments(self):
        self.package('MustNotRun', 'echo UNEXPECTED')
        for sdk, runtimes, message in [('9.0.100', '', 'require SDK 10'),
                                       ('10.0.400', '', '10.0.x is required')]:
            with self.subTest(sdk=sdk):
                self.dotnet(sdk, runtimes)
                result = self.run_driver()
                self.assertNotEqual(result.returncode, 0)
                self.assertIn(message, result.stderr)
                self.assertNotIn('UNEXPECTED', result.stdout)

    def test_sdk_query_has_a_deadline(self):
        (self.root / 'bin/dotnet').write_text('#!/bin/bash\nsleep 30\n')
        result = self.run_driver()
        self.assertNotEqual(result.returncode, 0)
        self.assertIn('TIMEOUT', result.stderr)
        self.assertNotIn('TTT (nuget):', result.stdout)

    def test_invalid_deadline_fails(self):
        for value in ('0', '-1', 'abc'):
            with self.subTest(value=value):
                self.env['TTT_TIMEOUT_SECONDS'] = value
                result = self.run_driver()
                self.assertNotEqual(result.returncode, 0)
                self.assertIn('positive integer', result.stderr)

    def test_real_package_scripts_generate_projects_and_find_runtime(self):
        scripts = sorted((ROOT / 'experiments').glob('*/nuget/*/run-ttt.sh'))
        for script in scripts:
            destination = self.root / script.relative_to(ROOT)
            destination.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy(script, destination)
        runtime = self.root / 'runtime with spaces/10.0.11'
        runtime.mkdir(parents=True)
        for name in ('System.Text.RegularExpressions', 'System.Private.Xml'):
            (runtime / f'{name}.dll').touch()
        cache = self.root / 'packages'
        fonts = cache / 'sixlabors.fonts/3.2.1/lib/net8.0'
        fonts.mkdir(parents=True)
        (fonts / 'SixLabors.Fonts.dll').touch()
        self.env.update(NUGET_PACKAGES=str(cache), TTT_TIMEOUT_SECONDS='5')
        # Execute the real shell scripts; substitute only the external SDK operations.
        fake = self.root / 'bin/dotnet'
        fake.write_text(f'#!{sys.executable}\n' +
                        'import json, sys, xml.etree.ElementTree as ET\n'
                        'from pathlib import Path\n'
                        'args = sys.argv[1:]\n'
                        'if args[0] == "--version": print("10.0.400")\n'
                        f'elif args[0] == "--list-runtimes": print("Microsoft.NETCore.App 10.0.11 [{runtime.parent}]")\n'
                        'elif args[0] == "publish":\n'
                        '    tree = ET.parse(args[1])\n'
                        '    assert tree.findtext("PropertyGroup/TargetFramework") == "net10.0"\n'
                        '    assert tree.find("ItemGroup/PackageReference").get("Version")\n'
                        'elif args[0] == "build":\n'
                        '    dll = Path(args[1]).parent / "bin/Release/net10.0/ttt-dotnet.dll"\n'
                        '    dll.parent.mkdir(parents=True, exist_ok=True); dll.touch()\n'
                        'else:\n'
                        '    output = Path(args[args.index("--emit-json") + 1])\n'
                        f'    output.write_text({FINDINGS!r})\n'
                        '    sys.exit(1)\n')
        result = subprocess.run(['bash', str(self.root / 'run-all-ttt-nuget.sh')],
                                env=self.env, capture_output=True, text=True, timeout=60)
        self.assertEqual(result.returncode, 0, result.stdout + result.stderr)
        self.assertIn(f'{len(scripts)} packages; ok={len(scripts)} failed=0', result.stdout)

    def run_povs(self, *args):
        shutil.copy(ROOT / 'run-all-povs-nuget.sh', self.root)
        return subprocess.run(['bash', str(self.root / 'run-all-povs-nuget.sh'), *args],
                              env=self.env, capture_output=True, text=True, timeout=8)

    def fake_pov_runtime(self, body):
        fake = self.root / 'bin/dotnet'
        fake.write_text(f'#!{sys.executable}\n' +
                        'from pathlib import Path\nimport sys, time\n'
                        'if sys.argv[1] == "build":\n'
                        '    dll = Path(sys.argv[2]).parent / "bin/Release/net10.0/pov.dll"\n'
                        '    dll.parent.mkdir(parents=True, exist_ok=True); dll.touch()\n'
                        'else:\n' + ''.join('    ' + line + '\n' for line in body.splitlines()))

    def pov(self):
        directory = self.root / 'experiments/YAML/nuget/FakeParser/instances/01-nested/pov'
        directory.mkdir(parents=True)
        (directory / 'pov.csproj').write_text('<Project />')
        return self.root / 'outputs/nuget/FakeParser--01-nested.md'

    def test_pov_build_failure_report_matches_maven_and_respects_cache(self):
        report = self.pov()
        fake = self.root / 'bin/dotnet'
        fake.write_text('#!/bin/bash\necho "restore failed: feed unavailable" >&2\nexit 42\n')
        result = self.run_povs()
        self.assertEqual(result.returncode, 0, result.stdout + result.stderr)
        text = report.read_text()
        for expected in ('# FakeParser — 01-nested', '**pov**:', '**timestamp**:',
                         '**result**: build-fail', '**runner**: dotnet', '## trace',
                         'restore failed: feed unavailable'):
            self.assertIn(expected, text)
        self.assertIn('build-fail=1', result.stdout)
        fake.write_text('#!/bin/bash\necho "changed diagnostic" >&2\nexit 42\n')
        result = self.run_povs()
        self.assertIn('SKIPPED (cached', result.stdout)
        self.assertEqual(report.read_text(), text)
        self.run_povs('--force')
        self.assertIn('changed diagnostic', report.read_text())

    def test_pov_missing_dll_also_produces_build_failure_report(self):
        report = self.pov()
        result = self.run_povs()
        self.assertEqual(result.returncode, 0, result.stdout + result.stderr)
        self.assertIn('**result**: build-fail', report.read_text())
        self.assertIn('No pov.dll produced', report.read_text())

    def test_pov_large_trace_is_captured_as_markdown_without_stalling(self):
        report = self.pov()
        fake = self.root / 'bin/dotnet'
        fake.write_text(f'#!{sys.executable}\n' +
                        'from pathlib import Path\nimport sys\n'
                        'if sys.argv[1] == "build":\n'
                        '    dll = Path(sys.argv[2]).parent / "bin/Release/net10.0/pov.dll"\n'
                        '    dll.parent.mkdir(parents=True); dll.touch()\n'
                        'else:\n'
                        '    print("input at level 1 started")\n'
                        '    print("diagnostic line " * 5000)\n'
                        '    print("timeout reached")\n'
                        '    print("reached level 123")\n')
        result = self.run_povs()
        self.assertEqual(result.returncode, 0, result.stdout + result.stderr)
        text = report.read_text()
        for expected in ('**result**: timeout', '## trace', 'input at level 1 started',
                         'timeout reached', 'reached level 123'):
            self.assertIn(expected, text)
        self.assertIn('timeout=1', result.stdout)

    def test_pov_build_timeout_is_visible_and_reported(self):
        report = self.pov()
        self.env['TTT_BUILD_TIMEOUT_SECONDS'] = '1'
        (self.root / 'bin/dotnet').write_text('#!/bin/bash\necho "restore started"\nsleep 30\n')
        result = self.run_povs()
        self.assertEqual(result.returncode, 0, result.stdout + result.stderr)
        self.assertIn('Building PoV', result.stdout)
        self.assertIn('restore started', result.stdout)
        self.assertIn('**result**: build-fail', report.read_text())
        self.assertIn('Build timed out after 1s', report.read_text())

    def test_pov_external_timeout_kills_a_stuck_runtime_and_writes_report(self):
        report = self.pov()
        self.env['TTT_TIMEOUT'] = '1'
        self.fake_pov_runtime('print("input at level 123 started", flush=True)\ntime.sleep(30)')
        result = self.run_povs()
        self.assertEqual(result.returncode, 0, result.stdout + result.stderr)
        self.assertIn('external deadline: 6s', result.stdout)
        self.assertIn('PoV exit: 124', result.stdout)
        self.assertIn('**result**: timeout', report.read_text())
        self.assertIn('TIMEOUT after 6s', report.read_text())
        self.assertIn('input at level 123 started', report.read_text())

    def test_pov_preserves_stackoverflow_exit_when_banner_is_missing(self):
        report = self.pov()
        self.fake_pov_runtime('print("   at Parser.Recurse()\\n" * 100)\nsys.exit(134)')
        result = self.run_povs()
        self.assertEqual(result.returncode, 0, result.stdout + result.stderr)
        self.assertIn('PoV exit: 134', result.stdout)
        self.assertIn('**result**: stackoverflow (rc=134)', report.read_text())
        self.assertIn('most frequent managed frames', report.read_text())
        self.assertIn('Parser.Recurse()', report.read_text())


class DeadlineTests(unittest.TestCase):
    def test_macos_zombie_group_does_not_turn_timeout_into_traceback(self):
        spec = importlib.util.spec_from_file_location('deadline', DEADLINE)
        module = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(module)
        process = mock.Mock()
        process.poll.return_value = 0
        with mock.patch.object(module.os, 'killpg', side_effect=[None, PermissionError()]):
            module.stop_group(process)
        process.send_signal.assert_not_called()

    def test_timeout_kills_child_even_if_it_ignores_sigterm(self):
        with tempfile.TemporaryDirectory(prefix='ttt-timeout-test-') as tmp:
            pidfile = Path(tmp) / 'child.pid'
            child = ('import os, signal, time; from pathlib import Path; '
                     'signal.signal(signal.SIGTERM, signal.SIG_IGN); '
                     f'Path({str(pidfile)!r}).write_text(str(os.getpid())); time.sleep(30)')
            parent = ('import subprocess, sys, time; '
                      f'subprocess.Popen([sys.executable, "-c", {child!r}]); time.sleep(30)')
            try:
                started = time.monotonic()
                # An orphan retaining the output pipe would keep communicate() blocked.
                result = subprocess.run([sys.executable, str(DEADLINE), '1',
                                         sys.executable, '-c', parent],
                                        capture_output=True, text=True, timeout=6)
                self.assertEqual(result.returncode, 124, result.stderr)
                self.assertTrue(pidfile.exists(), 'child did not start')
                self.assertLess(time.monotonic() - started, 4)
                self.assertIn('TIMEOUT after 1s', result.stderr)
            finally:
                if pidfile.exists():
                    try:
                        os.kill(int(pidfile.read_text()), signal.SIGKILL)
                    except ProcessLookupError:
                        pass


if __name__ == '__main__':
    unittest.main()
