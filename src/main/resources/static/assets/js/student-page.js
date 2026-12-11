import { loadCurrentUser, getJson, showError } from './common.js';
import { renderTimetable } from './timetableView.js';

const root = document.getElementById('timetable-root');

async function show(year, term) {
  const query = year && term ? `?year=${encodeURIComponent(year)}&term=${encodeURIComponent(term)}` : '';
  try {
    const data = await getJson(`/api/students/me/timetable${query}`);
    renderTimetable(root, data, {
      isAdminView: false,
      onTermChange: (y, t) => show(y, t),
    });
  } catch (err) {
    showError(root, err.message);
  }
}

loadCurrentUser('STUDENT').then(() => show()).catch((err) => showError(root, err.message));
