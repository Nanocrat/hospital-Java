// =============================================================
//  main.js - small browser-side helpers (loaded on every page)
//  1. "Are you sure?" popup before Delete / Cancel
//  2. Live "passwords match" check on the register page
//  3. Character counter under the booking reason box
//  4. Success messages fade away after a few seconds
//  5. Dark mode button (remembered in localStorage)
// =============================================================
document.addEventListener('DOMContentLoaded', function () {

    // 1. Any form with data-confirm="..." asks before sending
    document.querySelectorAll('form[data-confirm]').forEach(function (form) {
        form.addEventListener('submit', function (event) {
            if (!confirm(form.dataset.confirm)) {
                event.preventDefault();
            }
        });
    });

    // 2. Live password match check (register page)
    const password = document.getElementById('password');
    const confirmPassword = document.getElementById('confirmPassword');
    const matchText = document.getElementById('passwordMatch');
    if (password && confirmPassword && matchText) {
        function checkMatch() {
            if (confirmPassword.value === '') {
                matchText.textContent = '';
            } else if (password.value === confirmPassword.value) {
                matchText.textContent = matchText.dataset.ok;
                matchText.className = 'form-text text-success';
            } else {
                matchText.textContent = matchText.dataset.bad;
                matchText.className = 'form-text text-danger';
            }
        }
        password.addEventListener('input', checkMatch);
        confirmPassword.addEventListener('input', checkMatch);
    }

    // 3. Character counter (booking page)
    const reason = document.getElementById('reason');
    const counter = document.getElementById('reasonCounter');
    if (reason && counter) {
        function updateCounter() {
            counter.textContent = reason.value.length + ' / ' + reason.getAttribute('maxlength');
        }
        reason.addEventListener('input', updateCounter);
        updateCounter();
    }

    // 4. Success messages fade away after 4 seconds
    document.querySelectorAll('.alert-success').forEach(function (alertBox) {
        setTimeout(function () {
            alertBox.style.transition = 'opacity 0.6s';
            alertBox.style.opacity = '0';
            setTimeout(function () { alertBox.remove(); }, 600);
        }, 4000);
    });

    // 5. Dark mode toggle
    const toggleButton = document.getElementById('themeToggle');
    if (toggleButton) {
        if (localStorage.getItem('theme') === 'dark') {
            document.body.classList.add('dark-mode');
            toggleButton.innerHTML = '☀️ Light Mode';
        }
        toggleButton.addEventListener('click', function () {
            document.body.classList.toggle('dark-mode');
            const dark = document.body.classList.contains('dark-mode');
            localStorage.setItem('theme', dark ? 'dark' : 'light');
            toggleButton.innerHTML = dark ? '☀️ Light Mode' : '🌙 Dark Mode';
        });
    }
});
