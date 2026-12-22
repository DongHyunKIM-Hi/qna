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
  source?.close();
  document.getElementById('answers').replaceChildren();
  source = new EventSource('/api/questions/' + questionId + '/answers/stream');
  source.addEventListener('answer', (event) => addAnswer(JSON.parse(event.data)));
}
