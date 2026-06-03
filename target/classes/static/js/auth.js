// Handles login/register forms by sending JSON to /api/auth/* endpoints
async function submitJsonForm(form, url) {
  const data = {};
  for (const el of form.querySelectorAll('[name]')) {
    data[el.name] = el.value;
  }
  try {
    const res = await fetch(url, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data)
    });
    const json = await res.json();
    if (!res.ok) throw new Error(json?.message || 'Request failed');
    // On successful login/register, if token available, store it and redirect
    const payload = json?.data;
    if (payload?.token) {
      localStorage.setItem('authToken', payload.token);
      window.location.href = '/dashboard.html';
      return;
    }
    // For register, show success and redirect to login
    alert(json?.message || 'Success');
    if (url.endsWith('/register')) window.location.href = '/login.html';
  } catch (err) {
    console.error(err);
    const errEl = form.querySelector('.form-error');
    if (errEl) errEl.textContent = err.message;
    else alert(err.message);
  }
}

document.addEventListener('DOMContentLoaded', ()=>{
  const loginForm = document.querySelector('form[data-auth="login"]');
  if (loginForm) {
    loginForm.addEventListener('submit', e => {
      e.preventDefault();
      submitJsonForm(loginForm, '/api/auth/login');
    });
  }
  const regForm = document.querySelector('form[data-auth="register"]');
  if (regForm) {
    regForm.addEventListener('submit', e => {
      e.preventDefault();
      submitJsonForm(regForm, '/api/auth/register');
    });
  }
});
