// 답변 하나를 목록 끝에 붙입니다. 이미 그린 답변이면 넘어갑니다.
function addAnswer(answer) {
  if (document.getElementById('answer-' + answer.id)) {
    return;
  }
  const item = document.createElement('li');
  item.id = 'answer-' + answer.id;
  item.textContent = answer.authorNickname + ': ' + answer.content;
  document.getElementById('answers').append(item);
}

// 열어 둔 질문의 연결을 하나 열어 두고, 서버가 보내 주는 답변을 받습니다.
let source;
function watchAnswers(questionId) {
  document.getElementById('answers').replaceChildren();
  connect(questionId);
}

function connect(questionId) {
  source?.close();
  const opened = new EventSource('/api/questions/' + questionId + '/answers/stream');
  source = opened;
  opened.addEventListener('answer', (event) => addAnswer(JSON.parse(event.data)));
  // 끊기면 브라우저가 알아서 다시 붙습니다. 그런데 서버가 아직 꺼져 있어 502 를 받으면 그만둡니다(CLOSED).
  // 그때는 3초 뒤에 우리가 다시 엽니다. 그사이 다른 질문을 열었으면 넘어갑니다.
  opened.onerror = () => {
    if (opened.readyState === EventSource.CLOSED) {
      setTimeout(() => opened === source && connect(questionId), 3000);
    }
  };
}
