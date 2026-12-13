"""Report raw paired trials; never reinterpret host timing as phone performance."""
import csv
import json
import platform
import statistics
import sys
from pathlib import Path

out = Path(sys.argv[1])
raw = {}
summary = {}
for variant in ('control', 'candidate'):
    trials = [json.loads(line) for line in (out / f'{variant}.jsonl').read_text().splitlines()]
    if len(trials) != 10 or any(not t['greedy_match'] or t['generated_tokens'] <= 0 for t in trials):
        raise SystemExit('Incomplete or invalid real-model trials')
    raw[variant] = trials
    summary[variant] = {key: statistics.median(t[key] for t in trials)
                        for key in ('thread_update_ms', 'ttft_ms', 'generation_ms')}
if [t['generated_tokens'] for t in raw['control']] != [t['generated_tokens'] for t in raw['candidate']]:
    raise SystemExit('Control/candidate token counts differ')
report = dict(schema_version=1, scope='Linux x86_64 host CPU, not Android or GPU',
              control_sha=sys.argv[2], candidate_sha=sys.argv[3], model_sha256=sys.argv[4],
              engine_commit='09338b85e8b230742fa56f93a1d9f0bf006ca2d3',
              host=dict(system=platform.system(), release=platform.release(), machine=platform.machine()),
              definitions=dict(thread_update_ms='Session.load wall time for a thread change, excluding generation',
                               ttft_ms='Generation entry to first nonempty byte-piece callback; includes template/tokenization/prefill',
                               generation_ms='Whole generation including prompt processing and callback overhead'),
              unmeasured=['physical ARM64 throughput', 'GPU', 'energy', 'PSS/RSS', 'decode-only throughput', 'prefill-only throughput'],
              warmups_per_variant=2, trials=raw, medians=summary,
              limitations=['Control runs before candidate; OS caches and scheduling can bias results.',
                           'Same fixed prompt repeated; candidate may reuse exact prefix KV.',
                           'Five samples per thread count do not support tail-latency claims.',
                           'Greedy replay is validated within each variant; matching counts alone do not prove tokenizer equivalence.'])
(out / 'benchmark.json').write_text(json.dumps(report, indent=2) + '\n')
with (out / 'benchmark.csv').open('w', newline='') as f:
    writer = csv.DictWriter(f, fieldnames=['variant'] + list(raw['control'][0]))
    writer.writeheader()
    for variant, rows in raw.items():
        writer.writerows(dict(variant=variant, **row) for row in rows)
lines = ['# Singularity host CPU comparison', '', report['scope'], '',
         f'Control: `{sys.argv[2]}`. Candidate: `{sys.argv[3]}`.',
         f'Model SHA-256: `{sys.argv[4]}`.', '',
         'One warmup per thread policy, five measured trials per policy (2 and 4 threads).', '',
         '| Median, milliseconds | Control | Candidate |', '| --- | ---: | ---: |']
for key in summary['control']:
    lines.append(f"| {key} | {summary['control'][key]:.3f} | {summary['candidate'][key]:.3f} |")
lines += ['', *report['limitations'], '', 'This measures policy-transition overhead; no physical-device speedup is established.']
(out / 'benchmark.md').write_text('\n'.join(lines) + '\n')
