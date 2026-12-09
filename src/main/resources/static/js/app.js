(() => {
  document.querySelectorAll('[data-sidebar-toggle]').forEach((button) => {
    button.addEventListener('click', () => {
      const sidebar = document.getElementById('sidebar');
      const scrim = document.querySelector('.sidebar-scrim');
      if (!sidebar || !scrim) return;
      sidebar.classList.toggle('open');
      scrim.classList.toggle('visible', sidebar.classList.contains('open'));
    });
  });

  document.querySelectorAll('form[data-confirm]').forEach((form) => {
    form.addEventListener('submit', (event) => {
      if (!window.confirm(form.dataset.confirm)) event.preventDefault();
    });
  });
  document.querySelectorAll('button[data-confirm]').forEach((button) => {
    if (button.closest('form[data-confirm]')) return;
    button.addEventListener('click', (event) => {
      if (!window.confirm(button.dataset.confirm)) event.preventDefault();
    });
  });

  document.querySelectorAll('[data-character-count]').forEach((counter) => {
    const target = document.getElementById(counter.dataset.characterCount);
    if (!target) return;
    const update = () => { counter.textContent = String(target.value.length); };
    target.addEventListener('input', update);
    update();
  });

  document.querySelectorAll('.toast-alert').forEach((alert) => {
    window.setTimeout(() => {
      if (window.bootstrap) bootstrap.Alert.getOrCreateInstance(alert).close();
    }, 6500);
  });
})();
