// Draws one student's timetable: summary, warnings, weekly grid, course list and
// the course details pop-up. The student page and the admin page both use this.
import { h, initials } from './common.js';

const WEEKDAYS = ['Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday'];
const ALL_DAYS = [...WEEKDAYS, 'Saturday', 'Sunday'];
const PX_PER_MINUTE = 1.05;
const COLOUR_COUNT = 8;
const GRID_PAD = 10; // empty space above and below the hours, px

const toMinutes = (hhmm) => {
  const [hh, mm] = hhmm.split(':').map(Number);
  return hh * 60 + mm;
};
const short = (day) => day.slice(0, 3);

export function renderTimetable(root, data, options) {
  const { student, courses, sessions, conflicts, summary } = data;
  const colourOf = new Map(courses.map((c, i) => [c.courseId, `c${i % COLOUR_COUNT}`]));
  const courseById = new Map(courses.map((c) => [c.courseId, c]));

  const dialog = buildDialog();
  const openCourse = (courseId) => showCourse(dialog, courseById.get(courseId));

  const view = h('div', {},
    buildStudentCard(student, data, options),
    buildStats(summary),
    ...buildAlerts(data, options),
    courses.length ? buildTabs(data, colourOf, openCourse) : buildEmpty(options),
    dialog
  );
  root.replaceChildren(view);
}

/* ---------------------------------------------------------------- header */

function buildStudentCard(student, data, options) {
  const avatar = h('div', { class: 'avatar' }, initials(student.name));
  if (student.photoUrl) {
    const img = h('img', { src: student.photoUrl, alt: '' });
    img.addEventListener('load', () => avatar.replaceChildren(img));
    // if the file is missing the initials simply stay
  }

  const card = h('div', { class: 'panel student-card' },
    avatar,
    h('div', {},
      h('div', { class: 'name' }, student.name),
      h('div', { class: 'meta' }, `${student.rollNumber} - ${student.domain}`),
      h('div', { class: 'meta' }, student.email)
    ),
    h('div', { class: 'grow' })
  );

  const controls = h('div', { class: 'no-print term-controls' });
  if (data.availableTerms.length) {
    const select = h('select', { id: 'term-select', 'aria-label': 'Term' });
    for (const t of data.availableTerms) {
      const value = `${t.year}|${t.term}`;
      select.append(h('option', { value }, `${t.term} ${t.year}`));
    }
    const current = data.selectedTerm;
    if (current) select.value = `${current.year}|${current.term}`;
    select.addEventListener('change', () => {
      const [year, term] = select.value.split('|');
      options.onTermChange(year, term);
    });
    controls.append(h('div', { class: 'field' }, h('label', { for: 'term-select' }, 'Term'), select));
  }
  controls.append(h('button', { class: 'btn', type: 'button', onclick: () => window.print() }, 'Print'));
  card.append(controls);
  return card;
}

function buildStats(summary) {
  const stat = (num, label) => h('div', { class: 'stat' }, h('div', { class: 'num' }, num), h('div', { class: 'lbl' }, label));
  return h('div', { class: 'stats' },
    stat(summary.courseCount, 'Courses selected'),
    stat(summary.totalCredits, 'Credits'),
    stat(summary.sessionsPerWeek, 'Classes per week'),
    stat(summary.weeklyHours, 'Hours per week')
  );
}

function buildAlerts(data, options) {
  const alerts = [];
  if (data.conflicts.length) {
    alerts.push(
      h('div', { class: 'alert alert-danger', role: 'alert' },
        `Timetable clash: ${data.conflicts.length === 1 ? 'two classes overlap' : data.conflicts.length + ' pairs of classes overlap'}.`,
        h('ul', {}, data.conflicts.map((k) =>
          h('li', {}, `${k.day} ${k.start} - ${k.end}: ${k.courseCodes.join(' and ')}`)
        )),
        options.isAdminView ? null : h('div', {}, 'Change one of these courses so that the classes no longer overlap.')
      )
    );
  }
  const missing = data.courses.filter((c) => data.unscheduledCourseIds.includes(c.courseId));
  if (missing.length) {
    alerts.push(
      h('div', { class: 'alert alert-warn' },
        'No class timings have been published yet for: ',
        missing.map((c) => c.code).join(', '),
        '. These courses are listed below but cannot be drawn on the weekly grid.'
      )
    );
  }
  return alerts;
}

function buildEmpty(options) {
  const text = options.isAdminView
    ? 'This student has not selected any courses for this term yet, so there is nothing to show.'
    : 'You have not selected any courses yet. Once you select your courses, your timetable will appear here.';
  return h('div', { class: 'panel empty' }, text);
}

/* ------------------------------------------------------------------ tabs */

function buildTabs(data, colourOf, openCourse) {
  const grid = buildGrid(data, colourOf, openCourse);
  const list = buildCourseTable(data, openCourse);

  const tabWeek = h('button', { class: 'tab', role: 'tab', type: 'button', id: 'tab-week', 'aria-selected': 'true', 'aria-controls': 'panel-week' }, 'Weekly view');
  const tabList = h('button', { class: 'tab', role: 'tab', type: 'button', id: 'tab-list', 'aria-selected': 'false', 'aria-controls': 'panel-list', tabindex: '-1' }, 'Course details');
  const panelWeek = h('div', { id: 'panel-week', role: 'tabpanel', 'aria-labelledby': 'tab-week' }, grid);
  const panelList = h('div', { id: 'panel-list', role: 'tabpanel', 'aria-labelledby': 'tab-list', hidden: true }, list);

  function select(which) {
    const week = which === 'week';
    tabWeek.setAttribute('aria-selected', String(week));
    tabList.setAttribute('aria-selected', String(!week));
    tabWeek.tabIndex = week ? 0 : -1;
    tabList.tabIndex = week ? -1 : 0;
    panelWeek.hidden = !week;
    panelList.hidden = week;
  }
  tabWeek.addEventListener('click', () => select('week'));
  tabList.addEventListener('click', () => select('list'));
  // left / right arrows move between the two tabs
  for (const tab of [tabWeek, tabList]) {
    tab.addEventListener('keydown', (e) => {
      if (e.key === 'ArrowRight' || e.key === 'ArrowLeft') {
        const next = tab === tabWeek ? 'list' : 'week';
        select(next);
        (next === 'week' ? tabWeek : tabList).focus();
      }
    });
  }

  return h('div', { class: 'tabs-wrap' },
    h('div', { class: 'tabs', role: 'tablist', 'aria-label': 'Timetable views' }, tabWeek, tabList),
    panelWeek,
    panelList
  );
}

/* ------------------------------------------------------------- week grid */

function buildGrid(data, colourOf, openCourse) {
  const { sessions } = data;
  if (!sessions.length) {
    return h('div', { class: 'grid-scroll' }, h('div', { class: 'empty' }, 'None of the selected courses has class timings yet.'));
  }

  const usedDays = new Set(sessions.map((s) => s.day));
  const days = ALL_DAYS.filter((d) => WEEKDAYS.includes(d) || usedDays.has(d));

  const firstMin = Math.floor(Math.min(...sessions.map((s) => toMinutes(s.start))) / 60) * 60;
  const lastMin = Math.ceil(Math.max(...sessions.map((s) => toMinutes(s.end))) / 60) * 60;
  const height = (lastMin - firstMin) * PX_PER_MINUTE + GRID_PAD * 2;

  const table = h('div', { class: 'tt' });
  table.style.gridTemplateColumns = `56px repeat(${days.length}, minmax(130px, 1fr))`;

  table.append(h('div', { class: 'tt-head' }, ''));
  for (const d of days) table.append(h('div', { class: 'tt-head' }, d));

  // time labels
  const timeCol = h('div', { class: 'tt-timecol' });
  timeCol.style.height = `${height}px`;
  for (let m = firstMin; m <= lastMin; m += 60) {
    const label = h('div', { class: 'tt-time' }, `${String(m / 60).padStart(2, '0')}:00`);
    label.style.top = `${(m - firstMin) * PX_PER_MINUTE + GRID_PAD}px`;
    timeCol.append(label);
  }
  table.append(timeCol);

  for (const day of days) {
    const col = h('div', { class: 'tt-day' });
    col.style.height = `${height}px`;
    for (let m = firstMin + 60; m < lastMin; m += 60) {
      const line = h('div', { class: 'tt-hourline' });
      line.style.top = `${(m - firstMin) * PX_PER_MINUTE + GRID_PAD}px`;
      col.append(line);
    }
    placeSessions(col, sessions.filter((s) => s.day === day), firstMin, colourOf, openCourse);
    table.append(col);
  }

  return h('div', { class: 'grid-scroll' }, table);
}

// Puts the blocks of one day into the column. Classes that overlap in time are
// put side by side instead of on top of each other.
function placeSessions(col, daySessions, firstMin, colourOf, openCourse) {
  const items = daySessions
    .map((s) => ({ s, start: toMinutes(s.start), end: toMinutes(s.end), lane: 0, lanes: 1 }))
    .sort((a, b) => a.start - b.start || a.end - b.end);

  // split into groups of classes that (directly or indirectly) overlap
  const groups = [];
  let current = [];
  let groupEnd = -1;
  for (const item of items) {
    if (current.length && item.start >= groupEnd) {
      groups.push(current);
      current = [];
    }
    current.push(item);
    groupEnd = Math.max(groupEnd, item.end);
  }
  if (current.length) groups.push(current);

  for (const group of groups) {
    const laneEnds = [];
    for (const item of group) {
      let lane = laneEnds.findIndex((end) => end <= item.start);
      if (lane === -1) { lane = laneEnds.length; laneEnds.push(0); }
      laneEnds[lane] = item.end;
      item.lane = lane;
    }
    for (const item of group) item.lanes = laneEnds.length;
  }

  for (const item of items) {
    const { s } = item;
    const durationPx = (item.end - item.start) * PX_PER_MINUTE;
    const narrow = item.lanes > 1;
    const block = h('button', {
      type: 'button',
      class: `session ${colourOf.get(s.courseId)}${s.clash ? ' clash' : ''}`,
      title: `${s.courseCode} ${s.courseName}\n${s.start} - ${s.end}\n${s.room}, ${s.building}${s.clash ? '\nOverlaps with another class' : ''}`,
      'aria-label': `${s.courseCode} ${s.courseName}, ${s.day} ${s.start} to ${s.end}, room ${s.room}${s.clash ? ', clashes with another class' : ''}`,
      onclick: () => openCourse(s.courseId),
    },
    h('span', { class: 's-code' }, s.courseCode),
    narrow ? null : (durationPx >= 52 ? h('span', { class: 's-name' }, s.courseName) : null),
    h('span', { class: 's-room' }, narrow ? `${s.start}` : (durationPx >= 38 ? `${s.start}-${s.end}  ${s.room}` : s.room)),
    narrow ? h('span', { class: 's-room' }, s.room) : null);

    const widthPct = 100 / item.lanes;
    block.style.top = `${(item.start - firstMin) * PX_PER_MINUTE + GRID_PAD + 1}px`;
    block.style.height = `${durationPx - 2}px`;
    block.style.left = `calc(${item.lane * widthPct}% + 2px)`;
    block.style.width = `calc(${widthPct}% - 4px)`;
    col.append(block);
  }
}

/* ----------------------------------------------------------- course list */

function buildCourseTable(data, openCourse) {
  const rows = data.courses.map((c) =>
    h('tr', {},
      h('td', { class: 'code-cell' }, c.code),
      h('td', {}, h('button', { class: 'link-btn', type: 'button', onclick: () => openCourse(c.courseId) }, c.name)),
      h('td', {}, c.faculty.length ? c.faculty.map((f) => h('div', {}, f.name)) : h('span', { class: 'muted' }, 'Not assigned')),
      h('td', {}, specialisationChips(c)),
      h('td', { class: 'num' }, c.credits),
      h('td', {}, c.sessions.length
        ? c.sessions.map((s) => h('div', { class: 'slot-line' }, `${short(s.day)} ${s.start}-${s.end}, ${s.room}`))
        : h('span', { class: 'muted' }, 'Not published'))
    )
  );
  return h('div', { class: 'table-wrap' },
    h('table', { class: 'data' },
      h('thead', {}, h('tr', {},
        h('th', {}, 'Code'), h('th', {}, 'Course'), h('th', {}, 'Faculty'),
        h('th', {}, 'Specialisation'), h('th', { class: 'num' }, 'Credits'), h('th', {}, 'Class timings'))),
      h('tbody', {}, rows)
    )
  );
}

function specialisationChips(course) {
  if (!course.specialisations.length) return h('span', { class: 'muted' }, 'None');
  return course.specialisations.map((s) => h('span', { class: 'chip' }, s.name));
}

/* ---------------------------------------------------------------- dialog */

function buildDialog() {
  const dialog = h('dialog', { class: 'course-dialog', 'aria-labelledby': 'dlg-title' });
  dialog.addEventListener('click', (e) => { if (e.target === dialog) dialog.close(); }); // click on the backdrop
  return dialog;
}

function showCourse(dialog, course) {
  if (!course) return;
  dialog.replaceChildren(
    h('div', { class: 'dlg-head' },
      h('div', {}, h('div', { class: 'dlg-code' }, `${course.code} - ${course.term} ${course.year}`), h('div', { class: 'dlg-title', id: 'dlg-title' }, course.name)),
      h('button', { class: 'dlg-close', type: 'button', 'aria-label': 'Close', onclick: () => dialog.close() }, '×')
    ),
    h('div', { class: 'dlg-body' },
      course.description ? h('p', {}, course.description) : null,
      h('dl', {},
        h('dt', {}, 'Credits'), h('dd', {}, String(course.credits)),
        h('dt', {}, 'Faculty'),
        h('dd', {}, course.faculty.length
          ? h('ul', {}, course.faculty.map((f) => h('li', {}, `${f.name} (${f.title})`)))
          : 'Not assigned yet'),
        h('dt', {}, 'Specialisation'),
        h('dd', {}, specialisationChips(course)),
        h('dt', {}, 'Class timings'),
        h('dd', {}, course.sessions.length
          ? h('ul', {}, course.sessions.map((s) => h('li', {}, `${s.day}, ${s.start} - ${s.end}`, h('br'), h('span', { class: 'muted' }, `Room ${s.room}, ${s.building}`))))
          : 'Not published yet')
      )
    )
  );
  dialog.showModal();
}
