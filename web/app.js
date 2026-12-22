// 화면을 준 곳과 API 를 부르는 곳이 같은 주소입니다. 그래서 주소에 서버 이름을 적지 않고, CORS 도 필요 없습니다.
async function call(path) {
  const response = await fetch(path);
  const body = await response.json();
  if (!body.success) {
    throw new Error(body.error.message);
  }
  return body.data;
}

// 질문 제목들을 목록에 그립니다. 글자는 textContent 로 넣어, 제목에 든 태그가 실행되지 않게 합니다.
function draw(listId, questions) {
  const list = document.getElementById(listId);
  list.replaceChildren(...questions.map((question) => {
    const item = document.createElement('li');
    item.textContent = (question.secret ? '[비밀] ' : '') + question.title;
    item.onclick = () => open(question.id);
    return item;
  }));
}

// 지금 열어 둔 질문의 번호입니다.
let openedId = null;

async function open(id) {
  const detail = document.getElementById('detail');
  try {
    const question = await call('/api/questions/' + id);
    detail.textContent = question.title + '\n\n' + question.content;
    openedId = id;
    watchAnswers(id);
    draw('recent', await call('/api/questions/recent'));
  } catch (error) {
    detail.textContent = error.message;
  }
}

call('/api/questions').then((questions) => draw('questions', questions));
call('/api/questions/recent').then((questions) => draw('recent', questions));
