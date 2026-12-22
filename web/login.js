// 로그인하면 출입증을 이 변수에 들고 있습니다. 화면을 새로 고치면 사라집니다.
let accessToken = '';

document.getElementById('login').onsubmit = async (event) => {
  event.preventDefault();
  const response = await fetch('/api/auth/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(Object.fromEntries(new FormData(event.target))),
  });
  const body = await response.json();
  if (body.success) {
    accessToken = body.data.accessToken;
  }
  document.getElementById('login-state').textContent = body.success ? '로그인했습니다' : body.error.message;
};
