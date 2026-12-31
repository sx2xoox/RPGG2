const $ = id => document.getElementById(id), key = location.hash.slice(1);
const ask = async (path, body) => {
  const r = await fetch('/api/' + path, { method: 'POST', headers: { 'X-Key': key }, body: body && JSON.stringify(body) });
  const v = await r.json();
  if (!r.ok) throw new Error(v.error);
  return v;
};
const say = (s, bad) => { $('say').textContent = s; $('say').className = bad ? 'bad' : ''; };
const form = () => ({ server: $('addr').value.trim(), memory: +$('mem').value });
const mem = () => { $('memv').textContent = $('mem').value + 'GB'; };
async function look() {
  const d = $('server'); d.className = '';
  try {
    const p = await ask('ping');
    d.textContent = !p.set ? '혼자 하기' : p.open ? `열려 있음 · ${p.online}/${p.max}명` : '닫혀 있음';
    d.className = p.open ? 'on' : '';
  } catch { d.textContent = '알 수 없음'; }
}
async function save() {
  try { await ask('save', form()); say(''); look(); return true; } catch (e) { say(e.message, true); return false; }
}
$('mem').oninput = mem; $('mem').onchange = save; $('addr').onchange = save;
$('form').onsubmit = e => { e.preventDefault(); save(); };
$('go').onclick = async () => {
  $('go').disabled = true;
  try {
    if (!await save()) return;
    say('짐을 챙기는 중입니다.');
    const v = await ask('play');
    say(v.running ? "마인크래프트 런처에서 '구룡강호'를 고르고 플레이를 누르세요. 목록에 없으면 런처를 껐다 켜세요." : "마인크래프트 런처가 열리면 '구룡강호'를 고르고 플레이를 누르세요.");
  } catch (e) { say(e.message || '런처가 응답하지 않습니다. 다시 열어 주세요.', true); } finally { $('go').disabled = false; }
};
(async () => {
  try {
    const s = await ask('state');
    $('addr').value = s.config.server; $('mem').value = s.config.memory; mem();
    $('version').textContent = s.version || '없음';
    if (!s.minecraft) say('마인크래프트가 보이지 않습니다. 공식 런처를 먼저 설치하고 한 번 실행해 주세요.', true);
    look(); setInterval(look, 30000);
  } catch (e) { say('런처를 다시 열어 주세요.', true); }
  setInterval(() => ask('beat').catch(() => {}), 5000);
})();
