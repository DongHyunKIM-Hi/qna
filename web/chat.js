// 질문마다 있는 대화방입니다. 웹소켓 위에서 STOMP 로 주고받습니다.
let chat = null;

function addChatLine(text) {
  const item = document.createElement('li');
  item.textContent = text;
  document.getElementById('chat').append(item);
}

function enterChat(questionId) {
  chat?.deactivate();
  document.getElementById('chat').replaceChildren();
  chat = new StompJs.Client({
    brokerURL: 'wss://' + location.host + '/ws',
    // 웹소켓 요청에는 헤더를 붙일 수 없습니다. 연결된 뒤 처음 보내는 CONNECT 에 출입증을 적습니다.
    connectHeaders: { Authorization: 'Bearer ' + accessToken },
    onConnect: () => {
      addChatLine(questionId + '번 질문의 대화방에 들어왔습니다');
      chat.subscribe('/topic/questions/' + questionId + '/chat', (frame) => {
        const message = JSON.parse(frame.body);
        addChatLine(message.sender + ': ' + message.text);
      });
    },
    // 서버가 거절했습니다. 그냥 두면 5초마다 다시 붙으려 하므로 그만둡니다.
    onStompError: () => {
      addChatLine('들어갈 수 없습니다. 로그인했는지 확인해 주세요');
      chat.deactivate();
    },
  });
  chat.activate();
}

document.getElementById('chat-enter').onclick = () => enterChat(openedId);
document.getElementById('chat-form').onsubmit = (event) => {
  event.preventDefault();
  chat.publish({
    destination: '/app/questions/' + openedId + '/chat',
    body: JSON.stringify({ text: event.target.text.value }),
  });
  event.target.reset();
};
