(function () {
  function $all(selector, root) {
    return Array.prototype.slice.call((root || document).querySelectorAll(selector));
  }

  function setTheme(nextDark) {
    document.documentElement.classList.toggle('dark', nextDark);
    if (document.body) {
      document.body.classList.toggle('dark', nextDark);
    }
    localStorage.setItem('ssplas_theme', nextDark ? 'dark' : 'light');
    $all('[data-action="toggle-theme"]').forEach(function (button) {
      $all('.icon-moon', button).forEach(function (icon) { icon.classList.toggle('hidden', nextDark); });
      $all('.icon-sun', button).forEach(function (icon) { icon.classList.toggle('hidden', !nextDark); });
    });
  }

  function initTheme() {
    setTheme(localStorage.getItem('ssplas_theme') === 'dark');
    $all('[data-action="toggle-theme"]').forEach(function (button) {
      button.addEventListener('click', function () {
        setTheme(!document.documentElement.classList.contains('dark'));
      });
    });
  }

  function initDropdowns() {
    $all('[data-action="toggle-dropdown"]').forEach(function (button) {
      button.addEventListener('click', function (event) {
        event.stopPropagation();
        var panel = button.closest('[data-dropdown]').querySelector('.dropdown-panel');
        if (panel) panel.classList.toggle('hidden');
      });
    });
    $all('.dropdown-panel').forEach(function (panel) {
      panel.addEventListener('click', function (event) {
        event.stopPropagation();
      });
    });
    document.addEventListener('click', function (event) {
      if (event.target.closest('[data-dropdown]')) {
        return;
      }
      $all('.dropdown-panel').forEach(function (panel) { panel.classList.add('hidden'); });
    });
  }

  function initAdminDrawer() {
    $all('[data-action="toggle-admin-drawer"]').forEach(function (button) {
      button.addEventListener('click', function () { document.body.classList.add('admin-drawer-open'); });
    });
    $all('[data-action="close-admin-drawer"]').forEach(function (button) {
      button.addEventListener('click', function () { document.body.classList.remove('admin-drawer-open'); });
    });
  }

  function initToggleSwitches() {
    $all('[data-switch]').forEach(function (button) {
      button.addEventListener('click', function () {
        var checked = button.getAttribute('data-checked') === 'true';
        button.setAttribute('data-checked', checked ? 'false' : 'true');
      });
    });
  }

  function initMarksEntry() {
    if (document.body.getAttribute('data-page') !== 'faculty-marks') return;
    function recompute() {
      var failed = 0;
      $all('[data-marks-row]').forEach(function (row) {
        var inputs = $all('input[type="number"]', row);
        var sum = 0;
        inputs.forEach(function (input) { sum += Number(input.value || 0); });
        var avg = sum / 3;
        row.querySelector('.avg-cell').textContent = avg.toFixed(1).replace('.0', '');
        var grade = avg >= 80 ? 'A' : avg >= 70 ? 'B' : avg >= 60 ? 'C' : 'Fail';
        row.querySelector('.grade-cell').textContent = grade;
        row.classList.toggle('bg-rose-50/70', avg < 60);
        if (avg < 60) failed += 1;
      });
      var failedTarget = document.getElementById('failedCount');
      if (failedTarget) failedTarget.textContent = String(failed);
    }
    $all('[data-marks-row] input[type="number"]').forEach(function (input) {
      input.addEventListener('input', recompute);
    });
    recompute();
  }

  function initAttendanceEntry() {
    if (document.body.getAttribute('data-page') !== 'faculty-attendance') return;
    function updateSummary() {
      var total = $all('[data-attendance-row]').length;
      var present = $all('[data-attendance-row][data-present="true"]').length;
      var summary = document.getElementById('attendanceSummary');
      if (summary) summary.textContent = 'Present: ' + present + '/' + total + ' (' + Math.round((present / total) * 100) + '%)';
    }
    $all('[data-attendance-toggle]').forEach(function (button) {
      button.addEventListener('click', function () {
        var row = button.closest('[data-attendance-row]');
        var present = button.getAttribute('data-attendance-toggle') === 'present';
        row.setAttribute('data-present', present ? 'true' : 'false');
        var statusInput = row.querySelector('[data-attendance-status]');
        if (statusInput) statusInput.value = present ? 'P' : 'A';
        row.querySelector('[data-attendance-toggle="present"]').className = 'px-3 py-1.5 text-xs ' + (present ? 'bg-emerald-600 text-white' : 'bg-transparent');
        row.querySelector('[data-attendance-toggle="absent"]').className = 'px-3 py-1.5 text-xs ' + (!present ? 'bg-rose-600 text-white' : 'bg-transparent');
        updateSummary();
      });
    });
    var allPresent = document.getElementById('markAllPresent');
    var allAbsent = document.getElementById('markAllAbsent');
    if (allPresent) {
      allPresent.addEventListener('click', function () {
        $all('[data-attendance-row]').forEach(function (row) {
          row.setAttribute('data-present', 'true');
          var statusInput = row.querySelector('[data-attendance-status]');
          if (statusInput) statusInput.value = 'P';
          row.querySelector('[data-attendance-toggle="present"]').className = 'px-3 py-1.5 text-xs bg-emerald-600 text-white';
          row.querySelector('[data-attendance-toggle="absent"]').className = 'px-3 py-1.5 text-xs bg-transparent';
        });
        updateSummary();
      });
    }
    if (allAbsent) {
      allAbsent.addEventListener('click', function () {
        $all('[data-attendance-row]').forEach(function (row) {
          row.setAttribute('data-present', 'false');
          var statusInput = row.querySelector('[data-attendance-status]');
          if (statusInput) statusInput.value = 'A';
          row.querySelector('[data-attendance-toggle="present"]').className = 'px-3 py-1.5 text-xs bg-transparent';
          row.querySelector('[data-attendance-toggle="absent"]').className = 'px-3 py-1.5 text-xs bg-rose-600 text-white';
        });
        updateSummary();
      });
    }
    updateSummary();
  }

  function initFacultyChat() {
    if (document.body.getAttribute('data-page') !== 'faculty-chat') return;
    var input = document.getElementById('chatInput');
    var button = document.getElementById('chatSend');
    var list = document.getElementById('chatMessages');
    function makeBubble(role, text) {
      var wrap = document.createElement('div');
      wrap.className = 'flex ' + (role === 'user' ? 'justify-end' : 'justify-start');
      wrap.innerHTML = '<div class="max-w-3xl rounded-2xl px-4 py-3 whitespace-pre-line ' + (role === 'user' ? 'bg-blue-600 text-white' : 'bg-slate-100 text-slate-800') + '"><div class="inline-flex items-center gap-1 text-xs opacity-80 mb-1">' + (role === 'user' ? 'You' : 'Assistant') + '</div><p class="text-sm leading-6">' + text + '</p></div>';
      list.appendChild(wrap);
      list.scrollTop = list.scrollHeight;
    }
    function answer(query) {
      if (/stu012/i.test(query)) return 'STU012 summary:\nAttendance: 72%\nAverage marks: 64.3\nRisk level: Medium\nRecommendation: Prioritize DBMS and weekly attendance recovery.';
      if (/stu001|aarav/i.test(query)) return 'STU001 summary:\nAttendance: 91%\nAverage marks: 84.0\nRisk level: Low\nRecommendation: Maintain current study rhythm and stretch top subjects.';
      return 'Faculty Assistant processed your query. Ask with a roll number like STU012 for a full student summary.';
    }
    if (button && input && list) {
      button.addEventListener('click', function () {
        var value = input.value.trim();
        if (!value) return;
        makeBubble('user', value.replace(/</g, '&lt;'));
        input.value = '';
        window.setTimeout(function () { makeBubble('assistant', answer(value)); }, 250);
      });
      input.addEventListener('keydown', function (event) {
        if (event.key === 'Enter') {
          event.preventDefault();
          button.click();
        }
      });
    }
  }

  function initStudentExplorer() {
    if (document.body.getAttribute('data-page') !== 'admin-students') return;
    var input = document.getElementById('studentExplorerSearch');
    if (!input) return;
    input.addEventListener('input', function () {
      var value = input.value.toLowerCase();
      $all('[data-student-row]').forEach(function (row) {
        row.classList.toggle('hidden', row.textContent.toLowerCase().indexOf(value) === -1);
      });
    });
  }

  function initAuditFilters() {
    if (document.body.getAttribute('data-page') !== 'admin-audit') return;
    var role = document.getElementById('auditRole');
    var date = document.getElementById('auditDate');
    function apply() {
      $all('[data-audit-item]').forEach(function (item) {
        var okRole = !role || role.value === 'all' || item.getAttribute('data-role') === role.value;
        var okDate = !date || !date.value || item.getAttribute('data-date') === date.value;
        item.classList.toggle('hidden', !(okRole && okDate));
      });
    }
    if (role) role.addEventListener('change', apply);
    if (date) date.addEventListener('change', apply);
  }

  function initSectionTabs() {
    if (document.body.getAttribute('data-page') !== 'admin-section') return;
    var metricsRoot = document.getElementById('sectionMetricsData');
    function parseMetricValues(attributeName, fallbackValues) {
      if (!metricsRoot) return fallbackValues;
      var raw = metricsRoot.getAttribute(attributeName);
      if (!raw) return fallbackValues;
      var values = raw.split(',').map(function (value) {
        var parsed = Number(value);
        return isNaN(parsed) ? 0 : parsed;
      });
      return values.length ? values : fallbackValues;
    }

    var metricValues = {
      gpa: parseMetricValues('data-gpa', [7.9, 7.1, 7.6]),
      attendance: parseMetricValues('data-attendance', [88, 81, 85]),
      risk: parseMetricValues('data-risk', [6, 18, 10])
    };

    $all('[data-metric-tab]').forEach(function (button) {
      button.addEventListener('click', function () {
        var metric = button.getAttribute('data-metric-tab');
        var values = metricValues[metric] || metricValues.gpa;
        $all('[data-metric-tab]').forEach(function (tab) { tab.classList.remove('bg-cyan-100', 'text-cyan-700'); });
        button.classList.add('bg-cyan-100', 'text-cyan-700');
        $all('[data-section-bar]').forEach(function (bar, index) {
          var value = typeof values[index] === 'number' ? values[index] : 0;
          bar.style.height = (metric === 'risk' ? value * 12 : value * 28) + 'px';
          bar.parentElement.querySelector('.bar-value').textContent = value;
        });
      });
    });
  }

  function initReports() {
    if (document.body.getAttribute('data-page') !== 'admin-reports') return;
    $all('[data-report-button]').forEach(function (button) {
      button.addEventListener('click', function () {
        window.alert(button.getAttribute('data-report-button') + ' is ready for download.');
      });
    });
  }

  function initLoginForm() {
    if (document.body.getAttribute('data-page') !== 'login') return;

    var roleSelect = document.getElementById('loginRoleSelect');
    var usernameLabel = document.getElementById('loginUsernameLabel');
    var usernameInput = document.getElementById('loginUsernameInput');

    if (!roleSelect || !usernameLabel || !usernameInput) return;

    var roleConfig = {
      student: {
        label: 'Student ID',
        placeholder: 'STU001'
      },
      faculty: {
        label: 'Faculty Email',
        placeholder: 'faculty@ssplas.edu'
      },
      admin: {
        label: 'Admin Email',
        placeholder: 'admin@ssplas.edu'
      }
    };

    function syncLoginRole() {
      var config = roleConfig[roleSelect.value] || roleConfig.student;
      usernameLabel.textContent = config.label;
      usernameInput.placeholder = config.placeholder;
    }

    roleSelect.addEventListener('change', syncLoginRole);
    syncLoginRole();
  }

  function initRegisterForm() {
    if (document.body.getAttribute('data-page') !== 'register') return;

    var roleSelect = document.getElementById('registerRoleSelect');
    var studentIdWrap = document.getElementById('registerStudentIdWrap');
    var studentIdLabel = document.getElementById('registerStudentIdLabel');
    var sectionWrap = document.getElementById('registerSectionWrap');
    var semesterWrap = document.getElementById('registerSemesterWrap');
    var sectionInput = sectionWrap ? sectionWrap.querySelector('input, select, textarea') : null;
    var semesterInput = semesterWrap ? semesterWrap.querySelector('input, select, textarea') : null;
    var subjectsWrap = document.getElementById('registerSubjectsWrap');
    var subjectsInput = document.getElementById('registerSubjectsInput');
    var registerTitle = document.getElementById('registerTitle');
    var registerSubtitle = document.getElementById('registerSubtitle');

    if (!roleSelect || !studentIdWrap || !studentIdLabel || !sectionWrap || !semesterWrap || !subjectsWrap) return;

    function syncRegisterRole() {
      var isStudent = roleSelect.value === 'student';
      studentIdLabel.textContent = isStudent ? 'Student ID' : 'Faculty Code (Optional)';
      sectionWrap.style.display = isStudent ? '' : 'none';
      semesterWrap.style.display = isStudent ? '' : 'none';
      subjectsWrap.style.display = isStudent ? 'none' : '';
      if (sectionInput) sectionInput.disabled = !isStudent;
      if (semesterInput) semesterInput.disabled = !isStudent;
      if (subjectsInput) subjectsInput.disabled = isStudent;
      if (registerTitle) registerTitle.textContent = isStudent ? 'Student Registration' : 'Faculty Registration';
      if (registerSubtitle) registerSubtitle.textContent = isStudent ? 'Create your student account' : 'Create your faculty account';
    }

    roleSelect.addEventListener('change', syncRegisterRole);
    syncRegisterRole();
  }

  document.addEventListener('DOMContentLoaded', function () {
    initTheme();
    initDropdowns();
    initAdminDrawer();
    initToggleSwitches();
    initMarksEntry();
    initAttendanceEntry();
    initFacultyChat();
    initStudentExplorer();
    initAuditFilters();
    initSectionTabs();
    initReports();
    initLoginForm();
    initRegisterForm();
  });
})();
