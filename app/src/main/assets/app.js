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

  function render() {
    var status = parse(call('getStatus'));
    var modules = parse(call('listModules'));
    var statusEl = document.getElementById('status');
    if (statusEl) {
      statusEl.textContent = status
        ? 'Modüller: ' + (modules && modules.modules ? modules.modules.length : 0)
        : 'Yerel köprü hazır değil';
    }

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

  render();
})();
