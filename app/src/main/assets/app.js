(function () {
  var SIMURG_APP_NAME = 'Simurg';
  var SIMURG_FLAVOR = 'a';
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
    ai_updates: 'AI güncellemeleri',
    cargo: 'Kargo takibi',
    notes: 'Notlar ve snippetlar'
  };

  function call(name) {
    if (!window.Simurg || typeof window.Simurg[name] !== 'function') return null;
    try {
      var args = Array.prototype.slice.call(arguments, 1);
      return window.Simurg[name].apply(window.Simurg, args);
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
    var nameEl = document.getElementById('app-name');
    if (nameEl) nameEl.textContent = SIMURG_APP_NAME;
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
    ['notifications', 'sms', 'device', 'calendar', 'daily', 'weather', 'quakes', 'translation', 'ai_updates', 'cargo', 'notes'].forEach(function (moduleId) {
      var card = document.createElement('div');
      card.className = 'module-card';
      card.textContent = MODULE_NAMES[moduleId] || moduleId;
      if ((moduleId === 'cargo' || moduleId === 'notifications') && !granted.NOTIFICATION_LISTENER) {
        card.textContent += ' · izin gerekli →';
        card.addEventListener('click', function () { call('openPermissionSettings', 'NOTIFICATION_LISTENER'); });
      }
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
      if (moduleId === 'quakes') card.textContent += ' · AFAD/USGS izlemede';
      if (moduleId === 'translation') {
        var tr = parse(call('getTranslationStatus'));
        card.textContent += (tr && tr.status === 'configured') ? ' · hazır' : ' · kurulum gerekli';
      }
      if (moduleId === 'ai_updates') card.textContent += ' · takip hazır';
      container.appendChild(card);
    });
  }

  function renderCargo(status) {
    var container = document.getElementById('cargo-card');
    if (!container) return;
    var granted = {};
    (status && status.permissions ? status.permissions : []).forEach(function (p) { granted[p.name] = p.granted; });
    container.textContent = granted.NOTIFICATION_LISTENER
      ? 'Bildirimlerden kargo aşaması okunuyor (varsayılan kurallar yüklü).'
      : 'Bildirim erişimi gerekli →';
  }

  function renderNotes() {
    var container = document.getElementById('notes-card');
    if (!container) return;
    var raw = parse(call('listNotes'));
    container.innerHTML = '';
    var notes = raw && raw.notes ? raw.notes : [];
    if (notes.length === 0) { container.textContent = 'Henüz not yok'; return; }
    notes.forEach(function (note) {
      var item = document.createElement('div');
      item.className = 'note';
      item.textContent = note.title + ': ' + note.body;
      var del = document.createElement('button');
      del.type = 'button';
      del.textContent = 'Sil';
      del.addEventListener('click', function () { call('deleteNote', note.id); renderNotes(); });
      item.appendChild(del);
      container.appendChild(item);
    });
  }

  function renderSnippets() {
    var container = document.getElementById('snippets-card');
    if (!container) return;
    var raw = parse(call('listSnippets'));
    container.innerHTML = '';
    var snippets = raw && raw.snippets ? raw.snippets : [];
    if (snippets.length === 0) { container.textContent = 'Henüz snippet yok'; return; }
    snippets.forEach(function (snippet) {
      var item = document.createElement('div');
      item.className = 'snippet';
      item.textContent = snippet.name + ' (' + snippet.language + '): ' + snippet.code;
      var del = document.createElement('button');
      del.type = 'button';
      del.textContent = 'Sil';
      del.addEventListener('click', function () { call('deleteSnippet', snippet.id); renderSnippets(); });
      item.appendChild(del);
      container.appendChild(item);
    });
  }

  function wireNoteForm() {
    var form = document.getElementById('note-form');
    if (!form) return;
    form.addEventListener('submit', function (event) {
      event.preventDefault();
      var title = document.getElementById('note-title').value.trim();
      var body = document.getElementById('note-body').value.trim();
      if (!title || !body) return;
      call('addNote', title, body);
      form.reset();
      renderNotes();
    });
  }

  function wireSnippetForm() {
    var form = document.getElementById('snippet-form');
    if (!form) return;
    form.addEventListener('submit', function (event) {
      event.preventDefault();
      var name = document.getElementById('snippet-name').value.trim();
      var code = document.getElementById('snippet-code').value.trim();
      var language = document.getElementById('snippet-language').value.trim() || 'kotlin';
      if (!name || !code) return;
      call('addSnippet', name, code, language);
      form.reset();
      renderSnippets();
    });
  }

  function runCommand(command) {
    var out = document.getElementById('command-output');
    var raw;
    if (SIMURG_FLAVOR === 'b') {
      raw = parse(call('runCommand', command));
      if (out) {
        out.textContent = raw && raw.ok
          ? (raw.output || 'komut tamamlandı')
          : ('komut reddedildi: ' + (raw && raw.reason ? raw.reason : 'bilinmiyor'));
      }
    } else {
      var copied = parse(call('copyCommandForTermux', command));
      var opened = parse(call('openTermuxWithCommand', command));
      if (out) {
        out.textContent = copied && copied.ok
          ? 'Komut panoya kopyalandı' + (opened && opened.ok ? ' ve Termux açıldı; Enter ile siz çalıştırın.' : '.')
          : 'Komut panoya kopyalanamadı.';
      }
    }
  }

  function wireCommandForm() {
    var form = document.getElementById('command-form');
    if (!form) return;
    var submit = document.getElementById('command-submit');
    if (submit && SIMURG_FLAVOR === 'b') submit.textContent = 'Çalıştır';
    form.addEventListener('submit', function (event) {
      event.preventDefault();
      var input = document.getElementById('command-input');
      var command = input ? input.value.trim() : '';
      if (!command) return;
      runCommand(command);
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
    if (raw.tasks.length === 0) { list.textContent = 'Henüz iş yok'; return; }
    raw.tasks.forEach(function (task) {
      var item = document.createElement('div');
      item.className = 'task';
      item.textContent = task.title + (task.done ? ' ✓' : '');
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
      call('addDailyTask', title, new Date(due).getTime());
      form.reset();
      renderDailyTasks();
    });
  }

  function renderSettings() {
    var trEl = document.getElementById('translation-status');
    if (trEl) {
      var tr = parse(call('getTranslationStatus'));
      trEl.textContent = 'Çeviri: ' + ((tr && tr.status === 'configured') ? 'hazır' : 'kurulum gerekli');
    }
    var ghEl = document.getElementById('github-token-status');
    if (ghEl) {
      var gh = parse(call('hasGithubToken'));
      ghEl.textContent = 'GitHub token: ' + ((gh && gh.configured) ? 'kayıtlı' : 'yok');
    }
  }

  function wireSettingsForms() {
    var trForm = document.getElementById('translation-config-form');
    if (trForm) {
      trForm.addEventListener('submit', function (event) {
        event.preventDefault();
        var endpoint = document.getElementById('translation-endpoint').value.trim();
        var apiKey = document.getElementById('translation-api-key').value.trim();
        if (!endpoint || !apiKey) return;
        call('saveTranslationConfig', endpoint, apiKey);
        trForm.reset();
        renderSettings();
        renderModules(parse(call('getStatus')), parse(call('listModules')));
      });
    }
    var ghForm = document.getElementById('github-token-form');
    if (ghForm) {
      ghForm.addEventListener('submit', function (event) {
        event.preventDefault();
        var token = document.getElementById('github-token').value.trim();
        call('saveGithubToken', token);
        ghForm.reset();
        renderSettings();
      });
    }
  }

  function render() {
    var app = parse(call('getAppName'));
    if (app) {
      SIMURG_APP_NAME = app.name || SIMURG_APP_NAME;
      SIMURG_FLAVOR = app.flavor || SIMURG_FLAVOR;
    }
    var status = parse(call('getStatus'));
    var modules = parse(call('listModules'));
    renderStatus(status, modules);
    renderModules(status, modules);
    renderCargo(status);
    renderNotes();
    renderSnippets();
    renderSettings();
    renderPermissions(status);
    renderDailyTasks();
    wireDailyForm();
    wireNoteForm();
    wireSnippetForm();
    wireSettingsForms();
    wireCommandForm();
  }

  render();
})();
