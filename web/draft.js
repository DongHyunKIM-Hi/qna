// AI 가 쓰는 초안을 조각이 도착하는 대로 화면에 붙입니다.
let draftAbort = null;

async function startDraft() {
  const box = document.getElementById('draft');
  box.textContent = '';
  draftAbort = new AbortController();
  const response = await fetch('/api/questions/' + openedId + '/draft', {
    method: 'POST',
    headers: { Authorization: 'Bearer ' + accessToken },
    signal: draftAbort.signal,
  });
  if (!response.ok) {
    box.textContent = (await response.json()).error.message;
    return;
  }
  // 본문이 다 오기를 기다리지 않고, 온 만큼 꺼내 읽습니다.
  const reader = response.body.pipeThrough(new TextDecoderStream()).getReader();
  let rest = '';
  for (let part = await reader.read(); !part.done; part = await reader.read()) {
    // 이벤트는 빈 줄로 나뉩니다. 마지막 토막은 덜 온 이벤트일 수 있어 남겨 둡니다.
    const events = (rest + part.value).split('\n\n');
    rest = events.pop();
    events.forEach((text) => {
      const data = text.split('\n').find((line) => line.startsWith('data:'));
      box.textContent += JSON.parse(data.slice(5)).text;
    });
  }
}

document.getElementById('draft-start').onclick = () => startDraft().catch(() => {});
// 연결을 끊습니다. 서버도 이것을 알아채고 AI 서버에 그만 쓰라고 합니다.
document.getElementById('draft-stop').onclick = () => draftAbort?.abort();
