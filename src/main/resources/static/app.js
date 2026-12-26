const $ = id => document.getElementById(id);

// textContent only: AI output is never treated as HTML
function add(parent, tag, text, className = '') {
  const el = document.createElement(tag);
  el.textContent = text;
  el.className = className;
  parent.appendChild(el);
  return el;
}

function show(review) {
  const results = $('results');
  add(results, 'h3', review.summary);
  for (const f of review.findings) {
    const card = add(results, 'article', '', f.severity);
    add(card, 'h4', f.title);
    add(card, 'small', `${f.category}, ${f.severity} severity`);
    add(card, 'p', f.description);
    add(card, 'p', `Recommendation: ${f.recommendation}`);
  }
}

async function submit(path, body, render) {
  const status = $('status');
  const buttons = [$('review'), $('reviewPr')];
  $('results').replaceChildren();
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
    status.textContent = render(data);
  } catch (e) {
    status.textContent = e instanceof TypeError ? 'Cannot reach the backend.' : e.message;
  } finally {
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
    add(results, 'h2', f.file);
    add(results, 'small', `Compared with: ${f.references.join(', ')}`);
    show(f.review);
  }
  if (data.skipped.length) {
    add(results, 'h2', 'Skipped');
    for (const s of data.skipped) add(results, 'p', s);
  }
  return `${data.files.length} file(s) reviewed, ${data.skipped.length} skipped`;
});
