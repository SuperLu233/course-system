'use strict';
const message = document.querySelector('#message');
const table = document.querySelector('#course-table');
const body = document.querySelector('#course-body');
const count = document.querySelector('#course-count');
const refresh = document.querySelector('#refresh-button');
let redirecting = false;
async function loadCourses() {
  if (redirecting) return;
  refresh.disabled = true;
  table.hidden = true;
  body.replaceChildren();
  message.className = 'message';
  message.textContent = '正在加载课程…';
  count.textContent = '加载中';
  try {
    const response = await fetch('./api/courses', {credentials: 'same-origin', cache: 'no-store'});
    const result = await response.json();
    if (response.status === 401 && result.code === 'UNAUTHORIZED') {
      redirecting = true;
      message.textContent = '登录已失效，请重新登录。正在返回登录页面…';
      count.textContent = '请登录';
      window.setTimeout(() => window.location.replace('./index.html'), 1200);
      return;
    }
    if (response.status === 500 && result.code === 'INTERNAL_ERROR') throw new Error('服务器暂时无法加载课程，请稍后刷新。');
    if (response.status !== 200 || result.code !== 'SUCCESS' || !Array.isArray(result.data)) throw new Error('课程响应异常，请稍后刷新。');
    count.textContent = `${result.data.length} 门课程`;
    if (!result.data.length) { message.textContent = '暂无可选课程'; return; }
    for (const course of result.data) {
      const row = document.createElement('tr');
      for (const key of ['courseId', 'courseName', 'teacherName', 'credits', 'capacity', 'remaining']) {
        const cell = document.createElement('td');
        cell.textContent = String(course[key]);
        if (key === 'remaining') cell.className = 'remaining';
        row.append(cell);
      }
      body.append(row);
    }
    table.hidden = false;
    message.textContent = '';
  } catch (error) {
    count.textContent = '加载失败';
    message.className = 'message error';
    message.textContent = error instanceof TypeError || error instanceof SyntaxError
      ? '网络或响应异常，请检查连接后刷新。' : error.message;
  } finally { refresh.disabled = redirecting; }
}
refresh.addEventListener('click', loadCourses);
loadCourses();
