const $ = id => document.getElementById(id);

// textContent only: AI output is never treated as HTML
function add(parent, tag, text, className = '') {
  const el = document.createElement(tag);
  el.textContent = text;
  el.className = className;
  parent.appendChild(el);
  return el;
}

// Shows `backticked` names as code, still using text nodes only
function rich(parent, tag, text, className = '') {
  const el = add(parent, tag, '', className);
  text.split('`').forEach((part, i) => {
    if (i % 2) add(el, 'code', part);
    else el.append(part);
  });
  return el;
}

function show(review, results = $('results')) {
  rich(results, 'p', review.summary, 'overview');
  if (!review.findings.length) add(results, 'p', 'No consistency issues found.', 'overview');
  for (const f of review.findings) {
    const card = add(results, 'details', '', `finding ${f.severity}`);
    card.open = true;
    const head = add(card, 'summary', '');
    add(head, 'span', f.severity, 'badge level');
    add(head, 'span', f.category, 'badge');
    rich(head, 'strong', f.title);
    const problem = add(card, 'section', '', 'problem');
    add(problem, 'h4', "What's wrong");
    rich(problem, 'p', f.description);
    const fix = add(card, 'section', '', 'fix');
    add(fix, 'h4', 'How to fix it');
    rich(fix, 'p', f.recommendation);
  }
}

function showStats(data) {
  const all = data.findings || data.files.flatMap(f => f.review.findings);
  const count = level => all.filter(f => f.severity === level).length;
  const stats = document.createElement('div');
  stats.className = 'stats';
  for (const [label, value, level] of [['Findings', all.length, ''], ['High', count('HIGH'), 'HIGH'],
      ['Medium', count('MEDIUM'), 'MEDIUM'], ['Low', count('LOW'), 'LOW']]) {
    const box = add(stats, 'div', '', level);
    add(box, 'small', label);
    add(box, 'b', value);
  }
  $('results').prepend(stats);
}

async function submit(path, body, render) {
  const status = $('status');
  const buttons = [$('review'), $('reviewPr')];
  $('results').replaceChildren();
  $('raw').hidden = true;
  const start = Date.now();
  const timer = setInterval(() => {
    status.textContent = `Reviewing… ${Math.round((Date.now() - start) / 1000)}s`;
  }, 1000);
  buttons.forEach(b => b.disabled = true);
  status.textContent = 'Reviewing… local models can take a while.';
  try {
    const res = await fetch(path, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(body)
    });
    const data = await res.json();
    if (!res.ok) throw new Error(data.detail || 'Review failed.');
    clearInterval(timer);
    $('json').textContent = JSON.stringify(data, null, 2);
    $('raw').hidden = false;
    status.textContent = render(data);
    showStats(data);
  } catch (e) {
    status.textContent = e instanceof TypeError ? 'Cannot reach the backend.' : e.message;
  } finally {
    clearInterval(timer);
    buttons.forEach(b => b.disabled = false);
  }
}

$('review').onclick = () => {
  const existingCode = $('existing').value, proposedCode = $('proposed').value;
  if (!existingCode.trim() || !proposedCode.trim()) {
    $('status').textContent = 'Paste code into both fields.';
    return;
  }
  submit('/api/reviews', { existingCode, proposedCode }, data => {
    show(data);
    return `${data.findings.length} finding(s)`;
  });
};

$('reviewPr').onclick = () => submit('/api/reviews/pr', { url: $('prUrl').value }, data => {
  const results = $('results');
  for (const f of data.files) {
    const panel = add(results, 'article', '', 'file');
    const head = add(panel, 'div', '', 'file-head');
    add(head, 'h2', f.file);
    add(head, 'small', 'Compared with');
    for (const r of f.references) add(head, 'span', r.split('/').pop(), 'badge');
    show(f.review, add(panel, 'div', '', 'file-body'));
  }
  if (data.skipped.length) {
    add(results, 'h2', 'Skipped');
    for (const s of data.skipped) add(results, 'p', s);
  }
  return `${data.files.length} file(s) reviewed, ${data.skipped.length} skipped`;
});

function tab(pr) {
  $('prPanel').hidden = !pr;
  $('codePanel').hidden = pr;
  $('tabPr').setAttribute('aria-pressed', pr);
  $('tabCode').setAttribute('aria-pressed', !pr);
}
$('tabPr').onclick = () => tab(true);
$('tabCode').onclick = () => tab(false);
$('prUrl').onkeydown = e => { if (e.key === 'Enter' && !$('reviewPr').disabled) $('reviewPr').click(); };
$('copy').onclick = () => navigator.clipboard.writeText($('json').textContent);
$('sample').onclick = () => {
  $('existing').value = 'public void validatePayment(Payment payment) {\n    if (payment == null) throw new PaymentValidationException("Payment is required");\n}';
  $('proposed').value = 'public void check_transaction(Payment p) {\n    if (p == null) throw new RuntimeException("bad");\n}';
};
