const $ = id => document.getElementById(id);

// textContent only: AI output is never treated as HTML
function add(parent, tag, text, className = '') {
  const el = document.createElement(tag);
  el.textContent = text;
  el.className = className;
  parent.appendChild(el);
  return el;
}

$('review').onclick = async () => {
  const existingCode = $('existing').value, proposedCode = $('proposed').value;
  const status = $('status'), results = $('results');
  results.replaceChildren();
  if (!existingCode.trim() || !proposedCode.trim()) {
    status.textContent = 'Paste code into both fields.';
    return;
  }
  $('review').disabled = true;
  status.textContent = 'Reviewing… local models can take a while.';
  try {
    const res = await fetch('/api/reviews', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ existingCode, proposedCode })
    });
    const data = await res.json();
    if (!res.ok) throw new Error(data.detail || 'Review failed.');
    status.textContent = `${data.findings.length} finding(s)`;
    add(results, 'h2', data.summary);
    for (const f of data.findings) {
      const card = add(results, 'article', '', f.severity);
      add(card, 'h3', f.title);
      add(card, 'small', `${f.category}, ${f.severity} severity`);
      add(card, 'p', f.description);
      add(card, 'p', `Recommendation: ${f.recommendation}`);
    }
  } catch (e) {
    status.textContent = e instanceof TypeError ? 'Cannot reach the backend.' : e.message;
  } finally {
    $('review').disabled = false;
  }
};
