const API = '/api/students';

const $ = (sel) => document.querySelector(sel);
const tableBody = $('#studentTable');
const searchInput = $('#searchInput');
const studentCount = $('#studentCount');
const modal = $('#modal');
const form = $('#studentForm');
const toast = $('#toast');

let toastTimer;

function showToast(msg, type = 'success') {
  toast.textContent = msg;
  toast.className = `toast ${type}`;
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => toast.classList.add('hidden'), 3000);
}

function gpaClass(gpa) {
  if (gpa >= 3.5) return 'gpa-high';
  if (gpa >= 2.5) return 'gpa-mid';
  return 'gpa-low';
}

function renderStudents(students) {
  studentCount.textContent = `${students.length} student${students.length !== 1 ? 's' : ''}`;

  if (students.length === 0) {
    tableBody.innerHTML = '<tr><td colspan="7" class="empty">No students found.</td></tr>';
    return;
  }

  tableBody.innerHTML = students.map(s => `
    <tr>
      <td><strong>${esc(s.studentId)}</strong></td>
      <td>${esc(s.name)}</td>
      <td>${esc(s.email)}</td>
      <td>${esc(s.program)}</td>
      <td>${s.year}</td>
      <td><span class="gpa-badge ${gpaClass(s.gpa)}">${s.gpa.toFixed(2)}</span></td>
      <td class="actions">
        <button class="btn btn-edit" data-edit="${esc(s.studentId)}">Edit</button>
        <button class="btn btn-danger" data-delete="${esc(s.studentId)}">Delete</button>
      </td>
    </tr>
  `).join('');
}

function esc(str) {
  const d = document.createElement('div');
  d.textContent = str;
  return d.innerHTML;
}

async function loadStudents(query = '') {
  const url = query ? `${API}?q=${encodeURIComponent(query)}` : API;
  try {
    const res = await fetch(url);
    if (!res.ok) throw new Error((await res.json()).error || 'Failed to load');
    const data = await res.json();
    renderStudents(data);
  } catch (e) {
    tableBody.innerHTML = `<tr><td colspan="7" class="empty">Error: ${esc(e.message)}</td></tr>`;
  }
}

function openModal(mode, student = null) {
  $('#editMode').value = mode;
  $('#modalTitle').textContent = mode === 'add' ? 'Add Student' : 'Edit Student';
  $('#id').disabled = mode === 'edit';
  $('#studentId').disabled = mode === 'edit';

  if (student) {
    $('#id').value = student.id;
    $('#studentId').value = student.studentId;
    $('#firstName').value = student.firstName;
    $('#lastName').value = student.lastName;
    $('#email').value = student.email;
    $('#program').value = student.program;
    $('#year').value = student.year;
    $('#gpa').value = student.gpa;
  } else {
    form.reset();
    $('#year').value = 1;
    $('#gpa').value = 3.0;
  }

  modal.classList.remove('hidden');
}

function closeModal() {
  modal.classList.add('hidden');
  form.reset();
}

async function getStudent(id) {
  const res = await fetch(`${API}/${encodeURIComponent(id)}`);
  if (!res.ok) throw new Error((await res.json()).error || 'Not found');
  return res.json();
}

form.addEventListener('submit', async (e) => {
  e.preventDefault();
  const mode = $('#editMode').value;
  const body = {
    id: $('#id').value.trim(),
    studentId: $('#studentId').value.trim(),
    firstName: $('#firstName').value.trim(),
    lastName: $('#lastName').value.trim(),
    email: $('#email').value.trim(),
    program: $('#program').value.trim(),
    year: parseInt($('#year').value, 10),
    gpa: parseFloat($('#gpa').value),
  };

  try {
    const url = mode === 'add' ? API : `${API}/${encodeURIComponent(body.studentId)}`;
    const res = await fetch(url, {
      method: mode === 'add' ? 'POST' : 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(body),
    });
    const data = await res.json();
    if (!res.ok) throw new Error(data.error || 'Save failed');
    showToast(mode === 'add' ? 'Student added!' : 'Student updated!');
    closeModal();
    loadStudents(searchInput.value.trim());
  } catch (err) {
    showToast(err.message, 'error');
  }
});

tableBody.addEventListener('click', async (e) => {
  const editId = e.target.dataset.edit;
  const deleteId = e.target.dataset.delete;

  if (editId) {
    try {
      const student = await getStudent(editId);
      openModal('edit', student);
    } catch (err) {
      showToast(err.message, 'error');
    }
  }

  if (deleteId) {
    if (!confirm(`Delete student ${deleteId}?`)) return;
    try {
      const res = await fetch(`${API}/${encodeURIComponent(deleteId)}`, { method: 'DELETE' });
      const data = await res.json();
      if (!res.ok) throw new Error(data.error || 'Delete failed');
      showToast('Student deleted.');
      loadStudents(searchInput.value.trim());
    } catch (err) {
      showToast(err.message, 'error');
    }
  }
});

$('#btnAdd').addEventListener('click', () => openModal('add'));
$('#btnClose').addEventListener('click', closeModal);
$('#btnCancel').addEventListener('click', closeModal);
$('#modalBackdrop').addEventListener('click', closeModal);
$('#btnSearch').addEventListener('click', () => loadStudents(searchInput.value.trim()));
$('#btnClear').addEventListener('click', () => { searchInput.value = ''; loadStudents(); });
searchInput.addEventListener('keydown', (e) => { if (e.key === 'Enter') loadStudents(searchInput.value.trim()); });

loadStudents();
