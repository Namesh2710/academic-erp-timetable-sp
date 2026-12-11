import { h, loadCurrentUser, getJson, showError } from './common.js';
import { renderTimetable } from './timetableView.js';

const els = {
  form: document.getElementById('search-form'),
  text: document.getElementById('search-text'),
  domain: document.getElementById('search-domain'),
  reset: document.getElementById('search-reset'),
  message: document.getElementById('search-message'),
  list: document.getElementById('student-list'),
  count: document.getElementById('list-count'),
  prev: document.getElementById('page-prev'),
  next: document.getElementById('page-next'),
  timetable: document.getElementById('timetable-root'),
};

const state = { page: 1, totalPages: 1, selectedId: null };

async function loadDomains() {
  const { items } = await getJson('/api/domains');
  for (const d of items) els.domain.append(h('option', { value: d.domainId }, d.label));
}

async function loadStudents() {
  const params = new URLSearchParams({ page: state.page, pageSize: 10 });
  if (els.text.value.trim()) params.set('search', els.text.value.trim());
  if (els.domain.value) params.set('domainId', els.domain.value);

  els.message.hidden = true;
  try {
    const result = await getJson(`/api/students?${params}`);
    state.totalPages = result.totalPages;

    els.list.replaceChildren(
      ...result.items.map((s) =>
        h('li', {},
          h('button', {
            type: 'button',
            'aria-current': s.studentId === state.selectedId ? 'true' : null,
            onclick: () => selectStudent(s.studentId),
          },
          h('span', { class: 'sl-name' }, s.name),
          h('br'),
          h('span', { class: 'sl-meta' }, `${s.rollNumber} - ${s.domain} - ${s.courseCount} course${s.courseCount === 1 ? '' : 's'}`)))
      )
    );
    if (!result.items.length) {
      els.list.replaceChildren(h('li', { class: 'empty' }, 'No student matches this search.'));
    }
    els.count.textContent = result.total ? `${result.total} student${result.total === 1 ? '' : 's'}, page ${result.page} of ${result.totalPages}` : '';
    els.prev.disabled = result.page <= 1;
    els.next.disabled = result.page >= result.totalPages;
  } catch (err) {
    els.message.textContent = err.message;
    els.message.hidden = false;
  }
}

async function selectStudent(studentId, year, term) {
  state.selectedId = studentId;
  history.replaceState(null, '', `#student=${studentId}`);
  for (const b of els.list.querySelectorAll('button')) b.removeAttribute('aria-current');
  els.timetable.replaceChildren(h('div', { class: 'panel loading' }, 'Loading timetable...'));

  const query = year && term ? `?year=${encodeURIComponent(year)}&term=${encodeURIComponent(term)}` : '';
  try {
    const data = await getJson(`/api/students/${studentId}/timetable${query}`);
    renderTimetable(els.timetable, data, {
      isAdminView: true,
      onTermChange: (y, t) => selectStudent(studentId, y, t),
    });
    await loadStudents(); // refresh the highlight
  } catch (err) {
    showError(els.timetable, err.message);
  }
}

els.form.addEventListener('submit', (e) => {
  e.preventDefault();
  state.page = 1;
  loadStudents();
});
els.reset.addEventListener('click', () => {
  els.text.value = '';
  els.domain.value = '';
  state.page = 1;
  loadStudents();
});
els.prev.addEventListener('click', () => { if (state.page > 1) { state.page -= 1; loadStudents(); } });
els.next.addEventListener('click', () => { if (state.page < state.totalPages) { state.page += 1; loadStudents(); } });

async function init() {
  await loadCurrentUser('ADMIN');
  await loadDomains();
  await loadStudents();
  // allow a link like /admin#student=3
  const match = window.location.hash.match(/^#student=(\d{1,9})$/);
  if (match) selectStudent(parseInt(match[1], 10));
}

init().catch((err) => showError(els.timetable, err.message));
