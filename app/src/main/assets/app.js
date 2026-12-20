(function () {
  var LABELS = {
    NOTIFICATION_LISTENER: 'Bildirim erişimi',
    READ_SMS: 'SMS okuma',
    READ_CALL_LOG: 'Arama kayıtları',
    READ_CALENDAR: 'Takvim',
    POST_NOTIFICATIONS: 'Bildirim gönderme',
    SCHEDULE_EXACT_ALARM: 'Kesin alarm',
    LOCATION: 'Konum'
  };
  var MODULE_NAMES = {
    notifications: 'Bildirim merkezi',
    sms: 'SMS ve arama kayıtları',
    device: 'Teknik durum',
    calendar: 'Takvim',
    daily: 'Günlük işler',
    weather: 'Hava durumu',
    quakes: 'Deprem ağı',
    translation: 'Çeviri',
    ai_updates: 'AI güncellemeleri'
  };

  function call(name, arg) {
    if (!window.Simurg || typeof window.Simurg[name] !== 'function') return null;
    try {
      return arg === undefined ? window.Simurg[name]() : window.Simurg[name](arg);
    } catch (e) {
      return null;
    }
  }

  function parse(raw) {
    try { return raw ? JSON.parse(raw) : null; } catch (e) { return null; }
  }

  function renderStatus(status, modules) {
    var statusEl = document.getElementById('status');
    if (statusEl) {
      statusEl.textContent = status
        ? 'Modüller: ' + (modules && modules.modules ? modules.modules.length : 0)
        : 'Yerel köprü hazır değil';
    }
  }

  function renderPermissions(status) {
    var container = document.getElementById('permissions');
    if (!container || !status || !status.permissions) return;
    container.innerHTML = '';
    status.permissions.forEach(function (permission) {
      var card = document.createElement('button');
      card.type = 'button';
      card.setAttribute('data-permission', permission.name);
      card.textContent = (LABELS[permission.name] || permission.name) +
        (permission.granted ? ' · açık' : ' · kapalı →');
      card.addEventListener('click', function () {
        call('openPermissionSettings', permission.name);
      });
      container.appendChild(card);
    });
  }

  function renderModules(status, modules) {
    var container = document.getElementById('module-cards');
    if (!container || !modules) return;
    container.innerHTML = '';
    var granted = {};
    (status && status.permissions ? status.permissions : []).forEach(function (p) {
      granted[p.name] = p.granted;
    });
    ['notifications', 'sms', 'device', 'calendar', 'daily', 'weather', 'quakes', 'translation', 'ai_updates'].forEach(function (moduleId) {
      var card = document.createElement('div');
      card.className = 'module-card';
      card.textContent = MODULE_NAMES[moduleId] || moduleId;
      if (moduleId === 'daily' && !granted.SCHEDULE_EXACT_ALARM) {
        card.textContent += ' · izin gerekli →';
        card.addEventListener('click', function () { call('openPermissionSettings', 'SCHEDULE_EXACT_ALARM'); });
      }
      if (moduleId === 'weather') {
        if (!granted.LOCATION) {
          card.textContent += ' · izin gerekli →';
          card.addEventListener('click', function () { call('openPermissionSettings', 'LOCATION'); });
        } else {
          card.textContent += ' · veri yok';
        }
      }
      if (moduleId === 'quakes') {
        card.textContent += ' · AFAD/USGS izlemede';
      }
      if (moduleId === 'translation') {
        var tr = parse(call('getTranslationStatus'));
        card.textContent += (tr && tr.status === 'configured') ? ' · hazır' : ' · kurulum gerekli';
      }
      if (moduleId === 'ai_updates') {
        card.textContent += ' · takip hazır';
      }
      container.appendChild(card);
    });
  }

  function renderDailyTasks() {
    var list = document.getElementById('daily-tasks');
    if (!list) return;
    var raw = parse(call('listDailyTasks'));
    list.innerHTML = '';
    if (!raw || !raw.tasks) {
      list.textContent = 'Günlük işler yüklenemedi';
      return;
    }
    if (raw.tasks.length === 0) {
      list.textContent = 'Henüz iş yok';
      return;
    }
    raw.tasks.forEach(function (task) {
      var item = document.createElement('div');
      item.className = 'task';
      var label = task.title + (task.done ? ' ✓' : '');
      item.textContent = label;
      if (!task.done) {
        var btn = document.createElement('button');
        btn.type = 'button';
        btn.textContent = 'Bitti';
        btn.addEventListener('click', function () {
          call('completeDailyTask', task.id);
          renderDailyTasks();
        });
        item.appendChild(btn);
      }
      list.appendChild(item);
    });
  }

  function wireDailyForm() {
    var form = document.getElementById('daily-form');
    if (!form) return;
    form.addEventListener('submit', function (event) {
      event.preventDefault();
      var title = document.getElementById('daily-title').value.trim();
      var due = document.getElementById('daily-due').value;
      if (!title || !due) return;
      var dueAtMillis = new Date(due).getTime();
      call('addDailyTask', title, dueAtMillis);
      form.reset();
      renderDailyTasks();
    });
  }

  function render() {
    var status = parse(call('getStatus'));
    var modules = parse(call('listModules'));
    renderStatus(status, modules);
    renderModules(status, modules);
    renderPermissions(status);
    renderDailyTasks();
    wireDailyForm();
  }

  render();
})();
