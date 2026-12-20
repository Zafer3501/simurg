(function () {
  function safeCall(name) {
    if (!window.Simurg || typeof window.Simurg[name] !== 'function') return null;
    try { return window.Simurg[name](); } catch (e) { return null; }
  }

  function render() {
    var status = safeCall('getStatus');
    var modules = safeCall('listModules');
    var statusEl = document.getElementById('status');
    if (statusEl) {
      statusEl.textContent = status
        ? 'Durum: ' + status + ' · Modüller: ' + modules
        : 'Yerel köprü hazır değil';
    }
  }

  render();
})();
