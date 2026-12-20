// Compares the judge with the human labels. Usage: node agreement.mjs results.json
import { readFileSync } from 'node:fs';

const rows = JSON.parse(readFileSync(process.argv[2] ?? 'results.json', 'utf8')).results.results;
let agree = 0, judged = 0, missed = 0;
for (const r of rows) {
  const human = r.testCase.metadata.expected_label;
  const parts = r.gradingResult?.componentResults ?? [];
  const broken = r.failureReason === 2 || !parts.length || parts.some(p => p.metadata?.graderError);
  const judge = broken ? 'not judged' : r.gradingResult.pass ? 'pass' : 'fail';
  if (!broken) {
    judged++;
    if (human === judge) agree++;
    if (human === 'fail' && judge === 'pass') missed++;
  }
  console.log(`human ${human}  judge ${judge}  ${r.testCase.description}`);
}
console.log(`\nAgreement: ${agree} of ${judged} judged. Bad answers the judge let through: ${missed}.`);
