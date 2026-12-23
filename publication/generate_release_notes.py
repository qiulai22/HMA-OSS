#!/usr/bin/env python3
"""Generate version-specific Chinese release notes for HMA-OSS UID.

Priority:
1. A curated file at publication/changelog.d/<base-version>.md.
2. Commit subjects since the previous release tag (excluding metadata commits).

The generated notes are then published verbatim as the GitHub Release body and
saved to publication/changelogs/<tag>.md so Magisk/KernelSU updater can fetch a
version-specific changelog URL.
"""
from pathlib import Path
import argparse
import subprocess

root = Path(__file__).resolve().parent.parent

parser = argparse.ArgumentParser()
parser.add_argument('--version', required=True)          # e.g. v1.2-2d782c49
parser.add_argument('--base-version', required=True)     # e.g. 1.2
parser.add_argument('--version-code', required=True)
parser.add_argument('--module-file', required=True)
parser.add_argument('--commit', required=True)
parser.add_argument('--run-number', required=True)
parser.add_argument('--attempt', default='1')
parser.add_argument('--output', required=True, type=Path)
args = parser.parse_args()


def git(*git_args: str) -> str:
    return subprocess.run(
        ['git', *git_args], cwd=root, text=True,
        stdout=subprocess.PIPE, stderr=subprocess.DEVNULL, check=False,
    ).stdout.strip()


def previous_tag() -> str | None:
    tag = git('describe', '--tags', '--abbrev=0', 'HEAD')
    if not tag:
        return None
    if tag == args.version:
        # Re-run on an already tagged commit: use the tag before this one.
        tag = git('describe', '--tags', '--abbrev=0', 'HEAD^')
    return tag or None


curated = root / 'publication' / 'changelog.d' / f'{args.base_version}.md'
if curated.exists():
    changes = curated.read_text(encoding='utf-8').strip()
    source_note = f'手动整理（{curated.relative_to(root).as_posix()}）'
else:
    prev = previous_tag()
    revision_range = f'{prev}..HEAD' if prev else 'HEAD'
    subjects = []
    for line in git('log', revision_range, '--no-merges', '--pretty=format:%s').splitlines():
        subject = line.strip()
        if not subject:
            continue
        if '[skip ci]' in subject or subject.startswith('chore: update module metadata'):
            continue
        subjects.append(subject)
    if subjects:
        changes = '\n'.join(f'- {subject}' for subject in subjects)
    else:
        changes = '- 维护性构建，无额外功能变更。'
    source_note = f'自上次发布 {prev} 以来的提交' if prev else '提交记录'

lines = [
    f'# HMA-OSS UID {args.version} 更新日志',
    '',
    '## 更新内容',
    '',
    changes,
    '',
    '---',
    '',
    '**构建信息**',
    '',
    f'- 版本：`{args.version}`',
    f'- 版本号：`{args.version_code}`',
    f'- 提交：`{args.commit}`',
    f'- Actions 运行：`#{args.run_number}`（第 {args.attempt} 次尝试）',
    f'- 模块文件：`{args.module_file}`',
    f'- 变更来源：{source_note}',
    '',
]
args.output.parent.mkdir(parents=True, exist_ok=True)
args.output.write_text('\n'.join(lines), encoding='utf-8')
print(args.output.read_text(encoding='utf-8'))
