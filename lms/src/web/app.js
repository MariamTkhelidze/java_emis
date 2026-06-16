'use strict';

// ── Course accent colors (Canvas-style)
const COLORS = ['#4f46e5','#0ea5e9','#10b981','#f59e0b','#ef4444','#8b5cf6','#ec4899','#06b6d4'];

// ── Fake messages & notifications (demo data)
const MESSAGES = [
  { id:1, from:'Administration', avatar:'A', text:'Please complete your academic registration before June 20th. Failure to do so may result in suspension of your student status for the upcoming semester.', time:'Today 10:00', unread:true },
  { id:2, from:'Dr. Kvlividze', avatar:'K', text:"Tomorrow's lecture will be held online. The Zoom link has been updated in the course portal. Please check before joining.", time:'Yesterday 18:30', unread:true },
  { id:3, from:'Library', avatar:'L', text:'Reminder: your borrowed books are due for return this week. Late returns incur a fee of 0.50 GEL per day.', time:'Jun 14 09:00', unread:false },
];
const NOTIFICATIONS = [
  { icon:'📅', text:'Academic calendar updated for Fall 2026', time:'Today' },
  { icon:'📢', text:'Final exams schedule published — check your timetable', time:'Yesterday' },
  { icon:'✅', text:'Your enrollment was confirmed', time:'Jun 14' },
];
const ORDERS = [
  { id:845, icon:'⚠️', text:'Status suspended — financial debt pending', date:'16.06.2026' },
];
const ACTIVITY_LOG = [
  { time:'16.06.2026 18:31', action:'Logged in to EduCore LMS' },
  { time:'16.06.2026 18:35', action:'Viewed course schedule' },
  { time:'16.06.2026 18:40', action:'Enrolled in CS201' },
];

// ── State
let currentMsg = null;
let modalSaveCallback = null;

// ── API helper
async function api(path, opts = {}) {
  const res = await fetch(path, opts);
  const data = await res.json();
  if (!res.ok) throw new Error(data.error || 'Server error');
  return data;
}

// ── Page navigation
function showPage(name) {
  document.querySelectorAll('.page').forEach(p => p.classList.remove('active'));
  document.querySelectorAll('.nav-link[data-page]').forEach(l => l.classList.remove('active'));
  const page = document.getElementById('page-' + name);
  if (page) page.classList.add('active');
  document.querySelectorAll(`[data-page="${name}"]`).forEach(el => {
    if (el.classList.contains('nav-link')) el.classList.add('active');
  });
  const loaders = {
    dashboard: loadDashboard,
    courses: loadCourses,
    students: loadStudents,
    enrollments: loadEnrollments,
    grades: loadGrades,
    messages: renderMessages,
    notifications: renderNotifications,
    finance: loadFinance,
    profile: loadProfile,
  };
  if (loaders[name]) loaders[name]();
}

// Wire nav links
document.querySelectorAll('.nav-link[data-page], .icon-btn[data-page], .topbar-avatar').forEach(el => {
  el.addEventListener('click', e => {
    e.preventDefault();
    const page = el.dataset.page || 'profile';
    showPage(page);
  });
});
document.querySelectorAll('.see-all[data-page]').forEach(el => {
  el.addEventListener('click', e => { e.preventDefault(); showPage(el.dataset.page); });
});

// Sidebar collapse
const sidebar = document.getElementById('sidebar');
const collapseBtn = document.getElementById('collapseBtn');
const menuBtn = document.getElementById('menuBtn');
collapseBtn.addEventListener('click', () => {
  sidebar.classList.toggle('collapsed');
  document.body.classList.toggle('collapsed-layout');
});
menuBtn.addEventListener('click', () => {
  sidebar.classList.toggle('collapsed');
  document.body.classList.toggle('collapsed-layout');
});

// Exit
document.getElementById('exitLink').addEventListener('click', e => {
  e.preventDefault();
  document.getElementById('exitModal').classList.remove('hidden');
});
window.doSignOut = () => {
  document.body.innerHTML = `
    <div style="display:flex;flex-direction:column;align-items:center;justify-content:center;
      height:100vh;font-family:Inter,system-ui,sans-serif;background:#f1f5f9;gap:16px">
      <div style="width:64px;height:64px;border-radius:50%;background:#4f46e5;color:#fff;
        display:flex;align-items:center;justify-content:center;font-size:32px;font-weight:700">E</div>
      <h2 style="color:#0f172a;font-size:20px">You've signed out</h2>
      <p style="color:#94a3b8">EduCore LMS — European University</p>
      <button onclick="location.reload()"
        style="margin-top:12px;background:#4f46e5;color:#fff;border:none;
        padding:10px 28px;border-radius:8px;cursor:pointer;font-size:14px;font-family:inherit">
        Sign In Again
      </button>
    </div>`;
};

// Global search
document.getElementById('globalSearch').addEventListener('keydown', e => {
  if (e.key === 'Enter') {
    const q = e.target.value.trim();
    if (!q) return;
    showPage('students');
    document.getElementById('studentSearch').value = q;
    loadStudents(q);
  }
});

// ── Utilities
function esc(s) { const d = document.createElement('div'); d.textContent = String(s||''); return d.innerHTML; }
function gradeLetter(pct) {
  if (pct >= 91) return 'A';
  if (pct >= 81) return 'B';
  if (pct >= 71) return 'C';
  if (pct >= 61) return 'D';
  return 'F';
}
function gradeClass(pct) { return 'grade-' + gradeLetter(pct); }

// ── DASHBOARD ──────────────────────────────────
async function loadDashboard() {
  const [students, courses, enrollments, grades] = await Promise.all([
    api('/api/students'), api('/api/courses'),
    api('/api/enrollments'), api('/api/grades'),
  ]);

  // Alert banner
  const overdue = grades.filter(g => g.score < g.maxScore * 0.6).length;
  const banner = document.getElementById('alertBanner');
  if (overdue > 0) {
    banner.style.display = 'flex';
    document.getElementById('alertText').textContent =
      `${overdue} assignment(s) below 60% — consider reviewing your grades.`;
  }

  // Stats
  const totalPct = grades.length
    ? grades.reduce((s, g) => s + g.percent, 0) / grades.length : 0;
  document.getElementById('statGrid').innerHTML = `
    <div class="stat-card" style="--accent:#4f46e5">
      <div class="stat-label">Students</div>
      <div class="stat-value">${students.length}</div>
      <div class="stat-delta">↑ enrolled</div>
    </div>
    <div class="stat-card" style="--accent:#0ea5e9">
      <div class="stat-label">Courses</div>
      <div class="stat-value">${courses.length}</div>
      <div class="stat-delta">${courses.reduce((s,c)=>s+c.enrolled,0)} enrolled</div>
    </div>
    <div class="stat-card" style="--accent:#10b981">
      <div class="stat-label">Enrollments</div>
      <div class="stat-value">${enrollments.length}</div>
    </div>
    <div class="stat-card" style="--accent:#f59e0b">
      <div class="stat-label">Avg. Score</div>
      <div class="stat-value">${totalPct.toFixed(0)}%</div>
      <div class="stat-delta">across ${grades.length} grade(s)</div>
    </div>`;

  // Course cards
  document.getElementById('courseCards').innerHTML = courses.slice(0, 6).map((c, i) => {
    const pct = c.capacity ? Math.round(c.enrolled / c.capacity * 100) : 0;
    const col = COLORS[i % COLORS.length];
    return `<div class="course-card" onclick="showPage('courses')">
      <div class="course-card-banner" style="background:${col}"></div>
      <div class="course-card-body">
        <div class="course-card-code">${esc(c.code)}</div>
        <div class="course-card-title">${esc(c.title)}</div>
        <div class="course-card-instr">👤 ${esc(c.instructor)}</div>
        <div class="course-card-footer">
          <div class="progress-wrap">
            <div class="progress-bar"><div class="progress-bar-fill" style="width:${pct}%;background:${col}"></div></div>
            <div class="progress-label">${c.enrolled}/${c.capacity} enrolled</div>
          </div>
          <div class="course-credits">${c.credits} cr</div>
        </div>
      </div>
    </div>`;
  }).join('') || '<p style="color:var(--muted);padding:20px">No courses yet.</p>';

  // GPA ring
  const allPct = grades.length ? grades.reduce((s,g)=>s+g.percent,0)/grades.length : 0;
  const gpa = Math.round(allPct / 100 * 4 * 100) / 100;
  const circumference = 2 * Math.PI * 50;
  const dash = (allPct / 100) * circumference;
  document.getElementById('gpaRingFill').setAttribute('stroke-dasharray', `${dash} ${circumference}`);
  document.getElementById('gpaLabel').textContent = grades.length ? gpa.toFixed(2) : '—';
  document.getElementById('gpaSub').textContent = grades.length
    ? `${allPct.toFixed(1)}% average · ${grades.length} assignment(s)`
    : 'No grades recorded yet';

  // Upcoming (static demo)
  document.getElementById('upcomingList').innerHTML = courses.slice(0, 3).map(c =>
    `<li class="upcoming-item">
      <div class="upcoming-dot"></div>
      <div class="upcoming-text">
        <div>${esc(c.title)}</div>
        <div class="upcoming-due">Next lecture — Thu 10:00</div>
      </div>
    </li>`).join('') || '<li style="color:var(--muted);font-size:13px">Nothing upcoming.</li>';

  // Activity feed
  document.getElementById('activityFeed').innerHTML = ACTIVITY_LOG.map(a =>
    `<li class="activity-item">
      <div class="activity-icon">✓</div>
      <div class="activity-info">${esc(a.action)}<span>${a.time}</span></div>
    </li>`).join('');

  // Badges
  const unread = MESSAGES.filter(m => m.unread).length;
  document.getElementById('msgCount').textContent = unread;
  document.getElementById('notifCount').textContent = NOTIFICATIONS.length;
  if (unread) document.getElementById('msgDot').classList.add('active');
  if (NOTIFICATIONS.length) document.getElementById('notifDot').classList.add('active');

  // Sidebar user
  if (students.length) {
    const s = students[0];
    document.getElementById('sidebarName').textContent = s.name.split(' ')[0];
    document.getElementById('sidebarAvatar').textContent = s.name[0].toUpperCase();
    document.getElementById('topbarAvatar').textContent = s.name[0].toUpperCase();
  }
}

// ── COURSES ──────────────────────────────────
async function loadCourses(q) {
  q = q ?? document.getElementById('courseSearch').value.trim();
  const list = await api('/api/courses' + (q ? '?q=' + encodeURIComponent(q) : ''));
  document.getElementById('coursesBody').innerHTML = list.map((c, i) => {
    const col = COLORS[i % COLORS.length];
    const pct = c.capacity ? Math.round(c.enrolled / c.capacity * 100) : 0;
    return `<tr>
      <td><span style="display:inline-flex;align-items:center;gap:6px">
        <span style="width:10px;height:10px;border-radius:50%;background:${col};flex-shrink:0"></span>
        <strong>${esc(c.code)}</strong></span></td>
      <td>${esc(c.title)}</td>
      <td>${esc(c.instructor)}</td>
      <td><span class="badge-chip blue">${c.credits}</span></td>
      <td>
        <div style="display:flex;align-items:center;gap:6px">
          <div class="progress-bar" style="width:60px"><div class="progress-bar-fill" style="width:${pct}%;background:${col}"></div></div>
          <span style="font-size:12px;color:var(--muted)">${c.enrolled}/${c.capacity}</span>
        </div>
      </td>
      <td>${c.capacity}</td>
      <td style="display:flex;gap:6px">
        <button class="btn-sm" onclick="openCourseForm('${esc(c.courseId)}')">Edit</button>
        <button class="btn-sm del" onclick="deleteCourse('${esc(c.courseId)}')">Delete</button>
      </td>
    </tr>`;
  }).join('') || `<tr><td colspan="7" style="text-align:center;color:var(--muted);padding:32px">No courses found.</td></tr>`;
}
document.getElementById('courseSearch').addEventListener('input', e => loadCourses(e.target.value));

async function openCourseForm(id) {
  let course = null;
  if (id) { try { course = await api('/api/courses/' + id); } catch(e) {} }
  showModal(id ? 'Edit Course' : 'New Course', `
    <div class="form-2col">
      <div class="form-row"><label>Course ID</label><input id="f_cid" value="${esc(course?.courseId||'')}"></div>
      <div class="form-row"><label>Code</label><input id="f_code" value="${esc(course?.code||'')}"></div>
    </div>
    <div class="form-row"><label>Title</label><input id="f_title" value="${esc(course?.title||'')}"></div>
    <div class="form-row"><label>Instructor</label><input id="f_instr" value="${esc(course?.instructor||'Dr. ')}"></div>
    <div class="form-2col">
      <div class="form-row"><label>Credits (1–12)</label><input id="f_cred" type="number" min="1" max="12" value="${course?.credits||3}"></div>
      <div class="form-row"><label>Capacity</label><input id="f_cap" type="number" min="1" value="${course?.capacity||30}"></div>
    </div>`, async () => {
    const body = { courseId: v('f_cid'), code: v('f_code'), title: v('f_title'),
      instructor: v('f_instr'), credits: +v('f_cred'), capacity: +v('f_cap'), enrolled: course?.enrolled||0 };
    if (id) await api('/api/courses/' + id, { method:'PUT', headers:{'Content-Type':'application/json'}, body: JSON.stringify(body) });
    else await api('/api/courses', { method:'POST', headers:{'Content-Type':'application/json'}, body: JSON.stringify(body) });
    loadCourses();
  });
}
window.openCourseForm = openCourseForm;

window.deleteCourse = async (id) => {
  if (!confirm(`Delete course ${id}?`)) return;
  await api('/api/courses/' + id, { method: 'DELETE' });
  loadCourses();
};

// ── STUDENTS ──────────────────────────────────
async function loadStudents(q) {
  q = q ?? document.getElementById('studentSearch').value.trim();
  const list = await api('/api/students' + (q ? '?q=' + encodeURIComponent(q) : ''));
  document.getElementById('studentsBody').innerHTML = list.map(s =>
    `<tr>
      <td><span class="badge-chip blue">${esc(s.studentId)}</span></td>
      <td style="display:flex;align-items:center;gap:8px;padding-top:14px">
        <div style="width:30px;height:30px;border-radius:50%;background:var(--primary);color:#fff;
          font-weight:700;font-size:12px;display:flex;align-items:center;justify-content:center;flex-shrink:0">
          ${esc(s.name[0]||'?')}
        </div>${esc(s.name)}
      </td>
      <td>${esc(s.email)}</td><td>${esc(s.phone)}</td>
      <td><span class="badge-chip ${s.courses>0?'green':'amber'}">${s.courses} course(s)</span></td>
      <td style="display:flex;gap:6px">
        <button class="btn-sm" onclick="openStudentForm('${esc(s.studentId)}')">Edit</button>
        <button class="btn-sm del" onclick="deleteStudent('${esc(s.studentId)}')">Delete</button>
      </td>
    </tr>`).join('') || `<tr><td colspan="6" style="text-align:center;color:var(--muted);padding:32px">No students found.</td></tr>`;
}
document.getElementById('studentSearch').addEventListener('input', e => loadStudents(e.target.value));

async function openStudentForm(sid) {
  let s = null;
  if (sid) { try { s = await api('/api/students/' + sid); } catch(e){} }
  showModal(sid ? 'Edit Student' : 'New Student', `
    <div class="form-2col">
      <div class="form-row"><label>Internal ID</label><input id="f_id" value="${esc(s?.id||'')}"></div>
      <div class="form-row"><label>Student ID</label><input id="f_sid" value="${esc(s?.studentId||'')}"></div>
    </div>
    <div class="form-2col">
      <div class="form-row"><label>First Name</label><input id="f_fn" value="${esc(s?.firstName||'')}"></div>
      <div class="form-row"><label>Last Name</label><input id="f_ln" value="${esc(s?.lastName||'')}"></div>
    </div>
    <div class="form-row"><label>Email</label><input id="f_em" type="email" value="${esc(s?.email||'')}"></div>
    <div class="form-row"><label>Phone</label><input id="f_ph" value="${esc(s?.phone||'+995')}"></div>`, async () => {
    const body = { id:v('f_id'), studentId:v('f_sid'), firstName:v('f_fn'), lastName:v('f_ln'), email:v('f_em'), phone:v('f_ph') };
    if (sid) await api('/api/students/'+sid,{method:'PUT',headers:{'Content-Type':'application/json'},body:JSON.stringify(body)});
    else await api('/api/students',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify(body)});
    loadStudents();
  });
}
window.openStudentForm = openStudentForm;
window.deleteStudent = async (id) => {
  if (!confirm(`Delete student ${id}?`)) return;
  await api('/api/students/' + id, { method:'DELETE' });
  loadStudents();
};

// ── ENROLLMENTS ──────────────────────────────────
async function loadEnrollments() {
  const list = await api('/api/enrollments');
  document.getElementById('enrollBody').innerHTML = list.map(e =>
    `<tr>
      <td><span class="badge-chip blue">${esc(e.enrollmentId)}</span></td>
      <td>${esc(e.studentId)}</td><td>${esc(e.courseId)}</td>
      <td><button class="btn-sm del" onclick="deleteEnroll('${esc(e.enrollmentId)}')">Unenroll</button></td>
    </tr>`).join('') || `<tr><td colspan="4" style="text-align:center;color:var(--muted);padding:32px">No enrollments.</td></tr>`;
}
window.openEnrollForm = () => showModal('Enroll Student', `
  <div class="form-row"><label>Enrollment ID</label><input id="f_eid" value="ENR${Date.now()%100000}"></div>
  <div class="form-row"><label>Student ID</label><input id="f_esid" placeholder="e.g. STU001"></div>
  <div class="form-row"><label>Course ID</label><input id="f_ecid" placeholder="e.g. CRS001"></div>`, async () => {
  await api('/api/enrollments',{method:'POST',headers:{'Content-Type':'application/json'},
    body:JSON.stringify({enrollmentId:v('f_eid'),studentId:v('f_esid'),courseId:v('f_ecid')})});
  loadEnrollments();
});
window.deleteEnroll = async (id) => {
  if (!confirm('Unenroll?')) return;
  await api('/api/enrollments/'+id,{method:'DELETE'}); loadEnrollments();
};

// ── GRADES ──────────────────────────────────
async function loadGrades() {
  const filt = document.getElementById('gradeStudentFilter').value.trim();
  const list = await api('/api/grades');
  const filtered = filt ? list.filter(g => g.studentId.includes(filt)) : list;
  document.getElementById('gradesBody').innerHTML = filtered.map(g => {
    const pct = g.percent;
    const letter = gradeLetter(pct);
    return `<tr>
      <td>${esc(g.studentId)}</td><td>${esc(g.courseId)}</td>
      <td>${esc(g.assignment)}</td>
      <td>${g.score}</td><td>${g.maxScore}</td>
      <td>
        <div style="display:flex;align-items:center;gap:6px">
          <div class="progress-bar" style="width:60px">
            <div class="progress-bar-fill" style="width:${pct}%;background:${pct>=70?'var(--success)':pct>=50?'var(--warning)':'var(--danger)'}"></div>
          </div>
          <span>${pct.toFixed(0)}%</span>
        </div>
      </td>
      <td><span class="${gradeClass(pct)}">${letter}</span></td>
      <td><button class="btn-sm del" onclick="deleteGrade('${esc(g.gradeId)}')">Delete</button></td>
    </tr>`;
  }).join('') || `<tr><td colspan="8" style="text-align:center;color:var(--muted);padding:32px">No grades.</td></tr>`;
}
document.getElementById('gradeStudentFilter').addEventListener('input', loadGrades);

document.getElementById('calcGpaBtn').addEventListener('click', async () => {
  const sid = document.getElementById('gradeStudentFilter').value.trim();
  if (!sid) { alert('Enter a Student ID to calculate GPA.'); return; }
  const r = await api('/api/grades?studentId=' + encodeURIComponent(sid));
  document.getElementById('gpaInline').textContent =
    `GPA: ${r.gpa.toFixed(2)} / 4.0 — Avg: ${r.average.toFixed(1)}%`;
});

window.openGradeForm = () => showModal('New Grade', `
  <div class="form-2col">
    <div class="form-row"><label>Grade ID</label><input id="f_gid" value="G${Date.now()%100000}"></div>
    <div class="form-row"><label>Student ID</label><input id="f_gsid"></div>
  </div>
  <div class="form-row"><label>Course ID</label><input id="f_gcid"></div>
  <div class="form-row"><label>Assignment Name</label><input id="f_gasn" placeholder="e.g. Midterm Exam"></div>
  <div class="form-2col">
    <div class="form-row"><label>Score</label><input id="f_gsc" type="number" value="0" min="0"></div>
    <div class="form-row"><label>Max Score</label><input id="f_gmx" type="number" value="100" min="1"></div>
  </div>`, async () => {
  await api('/api/grades',{method:'POST',headers:{'Content-Type':'application/json'},
    body:JSON.stringify({gradeId:v('f_gid'),studentId:v('f_gsid'),courseId:v('f_gcid'),
      assignment:v('f_gasn'),score:+v('f_gsc'),maxScore:+v('f_gmx')})});
  loadGrades();
});
window.deleteGrade = async (id) => {
  if (!confirm('Delete grade?')) return;
  await api('/api/grades/'+id,{method:'DELETE'}); loadGrades();
};

// ── MESSAGES ──────────────────────────────────
function renderMessages() {
  document.getElementById('msgList').innerHTML = MESSAGES.map(m =>
    `<div class="msg-item ${m.unread?'unread':''} ${m.id===currentMsg?'selected':''}"
       onclick="openMessage(${m.id})">
      <div class="msg-avatar">${m.avatar}</div>
      <div class="msg-preview">
        <div class="msg-from">${esc(m.from)}</div>
        <div class="msg-snippet">${esc(m.text)}</div>
      </div>
      <div class="msg-time">${m.time}</div>
    </div>`).join('');
}

window.openMessage = (id) => {
  const m = MESSAGES.find(x => x.id === id);
  m.unread = false;
  currentMsg = id;
  renderMessages();
  document.getElementById('msgDetail').innerHTML = `
    <div class="msg-open">
      <div class="msg-open-from">${esc(m.from)}</div>
      <div class="msg-open-time">${m.time}</div>
      <div class="msg-open-body">${esc(m.text)}</div>
    </div>`;
  const unread = MESSAGES.filter(x=>x.unread).length;
  document.getElementById('msgCount').textContent = unread;
  if (!unread) document.getElementById('msgDot').classList.remove('active');
};

window.markAllRead = () => {
  MESSAGES.forEach(m => m.unread = false);
  renderMessages();
  document.getElementById('msgCount').textContent = 0;
  document.getElementById('msgDot').classList.remove('active');
};

// ── NOTIFICATIONS ──────────────────────────────────
function renderNotifications() {
  document.getElementById('notifList').innerHTML = NOTIFICATIONS.map(n =>
    `<div class="notif-item">
      <div class="notif-icon">${n.icon}</div>
      <div><div style="font-size:13px">${esc(n.text)}</div>
      <div style="font-size:11px;color:var(--muted)">${n.time}</div></div>
    </div>`).join('');
  document.getElementById('orderList').innerHTML = ORDERS.map(o =>
    `<div class="order-item">
      <div class="notif-icon">${o.icon}</div>
      <div><div style="font-size:13px"><strong>#${o.id}</strong> ${esc(o.text)}</div>
      <div style="font-size:11px;color:var(--muted)">${o.date}</div></div>
    </div>`).join('');
}

// ── FINANCE ──────────────────────────────────
async function loadFinance() {
  // static demo data — real integration would call /api/dashboard
}

// ── PROFILE ──────────────────────────────────
async function loadProfile() {
  const students = await api('/api/students');
  const s = students[0];
  if (s) {
    document.getElementById('profileName').textContent = s.name;
    document.getElementById('profileStudentId').textContent = 'ID: ' + s.studentId;
    document.getElementById('profileEmail').textContent = s.email;
    document.getElementById('profilePhone').textContent = s.phone;
    document.getElementById('profileAvatar').textContent = s.name[0].toUpperCase();
  }
  document.getElementById('activityLog').innerHTML = ACTIVITY_LOG.map(a =>
    `<tr><td style="color:var(--muted);white-space:nowrap">${a.time}</td><td>${esc(a.action)}</td></tr>`).join('');
}

// ── MODAL ──────────────────────────────────
function showModal(title, body, onSave) {
  document.getElementById('modalTitle').textContent = title;
  document.getElementById('modalBody').innerHTML = body;
  modalSaveCallback = onSave;
  document.getElementById('modal').classList.remove('hidden');
}
window.closeModal = () => {
  document.getElementById('modal').classList.add('hidden');
  modalSaveCallback = null;
};
document.getElementById('modalSave').addEventListener('click', async () => {
  if (!modalSaveCallback) return;
  try {
    await modalSaveCallback();
    window.closeModal();
  } catch (e) {
    alert('Error: ' + e.message);
  }
});
document.getElementById('modal').addEventListener('click', e => {
  if (e.target.id === 'modal') window.closeModal();
});

function v(id) { return document.getElementById(id)?.value.trim() || ''; }

// ── Init
loadDashboard();
