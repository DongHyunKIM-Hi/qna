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

// 열어 둔 질문의 답변을 3초마다 다시 물어봅니다.
let timer;
function watchAnswers(questionId) {
  clearInterval(timer);
  document.getElementById('answers').replaceChildren();
  const ask = async () => (await call('/api/questions/' + questionId + '/answers')).forEach(addAnswer);
  ask();
  timer = setInterval(ask, 3000);
}
