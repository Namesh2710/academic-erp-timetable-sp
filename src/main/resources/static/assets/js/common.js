// Helpers shared by all pages.

// Tiny element builder:  h('div', { class: 'x' }, 'text', otherNode)
export function h(tag, props = {}, ...children) {
  const node = document.createElement(tag);
  for (const [key, value] of Object.entries(props || {})) {
    if (value === null || value === undefined || value === false) continue;
    if (key === 'class') node.className = value;
    else if (key.startsWith('on') && typeof value === 'function') node.addEventListener(key.slice(2), value);
    else if (key === 'text') node.textContent = value;
    else node.setAttribute(key, value === true ? '' : value);
  }
  for (const child of children.flat()) {
    if (child === null || child === undefined || child === false) continue;
    node.append(child.nodeType ? child : document.createTextNode(String(child)));
  }
  return node;
}

// GET a JSON endpoint. A 401 means the session ended, so go back to the login page.
export async function getJson(url) {
  let response;
  try {
    response = await fetch(url, { headers: { Accept: 'application/json' }, credentials: 'same-origin' });
  } catch (networkError) {
    throw new Error('Could not reach the server. Check your connection and try again.');
  }
  if (response.status === 401) {
    window.location.href = '/login';
    throw new Error('Your session has ended. Please sign in again.');
  }
  let body = null;
  try {
    body = await response.json();
  } catch (parseError) {
    // body stays null
  }
  if (!response.ok) {
    const message = body && body.error && body.error.message ? body.error.message : `Request failed (${response.status}).`;
    throw new Error(message);
  }
  return body;
}

export async function loadCurrentUser(expectedRole) {
  const me = await getJson('/api/me');
  if (me.role !== expectedRole) {
    window.location.href = '/';
    throw new Error('Wrong role for this page.');
  }
  document.getElementById('who-name').textContent = me.name;
  document.getElementById('who-role').textContent = `${me.role === 'ADMIN' ? 'Admin' : 'Student'} - ${me.detail}`;
  document.getElementById('logout-btn').addEventListener('click', logout);
  return me;
}

async function logout() {
  try {
    await fetch('/auth/logout', { method: 'POST', credentials: 'same-origin' });
  } finally {
    window.location.href = '/login';
  }
}

export function initials(name) {
  const parts = name.trim().split(/\s+/);
  return ((parts[0] || '')[0] + (parts.length > 1 ? parts[parts.length - 1][0] : '')).toUpperCase();
}

export function showError(container, message) {
  container.replaceChildren(h('div', { class: 'alert alert-danger', role: 'alert' }, message));
}
