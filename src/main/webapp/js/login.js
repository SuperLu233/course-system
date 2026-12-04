'use strict';
const form = document.querySelector('#login-form');
const message = document.querySelector('#message');
const button = document.querySelector('#login-button');
form.addEventListener('submit', async (event) => {
  event.preventDefault();
  const studentId = document.querySelector('#studentId').value;
  const passwordInput = document.querySelector('#password');
  const password = passwordInput.value;
  if (!studentId.trim() || !password.trim()) {
    message.textContent = '请填写学号和密码。';
    message.className = 'message error';
    return;
  }
  button.disabled = true;
  message.className = 'message';
  message.textContent = '正在登录…';
  try {
    const response = await fetch('./api/login', {
      method: 'POST', credentials: 'same-origin',
      headers: {'Content-Type': 'application/x-www-form-urlencoded; charset=UTF-8'},
      body: new URLSearchParams({studentId, password})
    });
    const result = await response.json();
    if (response.status === 200 && result.code === 'SUCCESS') {
      passwordInput.value = '';
      window.location.replace('./courses.html');
      return;
    }
    if (response.status === 400 && result.code === 'INVALID_PARAMETER') throw new Error('学号和密码参数无效，请重新输入。');
    if (response.status === 401 && result.code === 'INVALID_CREDENTIALS') throw new Error('学号或密码错误，请重试。');
    if (response.status === 500 && result.code === 'INTERNAL_ERROR') throw new Error('服务器暂时无法处理请求，请稍后重试。');
    throw new Error('服务器返回了异常响应，请稍后重试。');
  } catch (error) {
    message.className = 'message error';
    message.textContent = error instanceof TypeError || error instanceof SyntaxError
      ? '网络或响应异常，请检查连接后重试。' : error.message;
  } finally {
    passwordInput.value = '';
    button.disabled = false;
  }
});
