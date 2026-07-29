const statusEl = document.getElementById("status");
const resultEl = document.getElementById("result");

// 화면 표시 순서와 동일하게 둔다.
const SUMMARY_MODES = ["zenith", "40l", "blitz"];

window.addEventListener("DOMContentLoaded", () => {
  bindSearchForm();

  const query = new URLSearchParams(window.location.search).get("u");
  if (!query) {
    showStatus("검색할 닉네임 또는 유저 ID를 입력해 주세요.");
    return;
  }

  document.getElementById("search-input").value = query;
  fetchUser(query);
});

async function fetchUser(query) {
  document.title = `${query} — Mino.gg`;
  showStatus(`"${query}" 검색 중...`);
  resultEl.hidden = true;

  let body;
  try {
    const res = await fetch(`${API_BASE_URL}/api/tetrio/users/${encodeURIComponent(query)}`);
    body = await res.json();

    if (!res.ok) {
      showStatus(body.message || "전적을 불러오지 못했습니다.", true);
      return;
    }
  } catch (err) {
    showStatus("백엔드 서버에 연결할 수 없습니다. 잠시 후 다시 시도해 주세요.", true);
    return;
  }

  // 네트워크 요청과 별개로, 화면을 그리다가 나는 에러는 다른 메시지로 구분한다.
  try {
    render(body);
    hideStatus();
  } catch (err) {
    console.error("결과 렌더링 실패:", err);
    showStatus("결과를 표시하는 중 오류가 발생했습니다. (개발자 도구 콘솔 참고)", true);
  }
}

function showStatus(message, isError = false) {
  statusEl.textContent = message;
  statusEl.hidden = false;
  statusEl.classList.toggle("status-error", isError);
}

function hideStatus() {
  statusEl.hidden = true;
}

function render(data) {
  renderProfile(data.profile || {});
  renderLeague(data.league || {});
  renderSummaries(data.summaries || {});
  resultEl.hidden = false;
}

// 값이 비어 있어도 화면 전체가 깨지지 않도록, 표시용 변환은 전부 여기를 거친다.
function setText(id, value) {
  const el = document.getElementById(id);
  if (el) {
    el.textContent = value;
  }
}

function isNumber(value) {
  return typeof value === "number" && Number.isFinite(value);
}

function decimal(value, digits) {
  return isNumber(value) ? value.toFixed(digits) : "-";
}

function integer(value) {
  return isNumber(value) ? Math.floor(value).toLocaleString("ko-KR") : "-";
}

function renderProfile(profile) {
  setText("profile-username", profile.username || "-");
  setText("profile-xp", integer(profile.xp));
  // TETR.IO는 집계하지 않는 값을 -1로 내려보내므로 음수는 "없음"으로 취급한다.
  const hasGameCount = isNumber(profile.gamesPlayed) && profile.gamesPlayed >= 0;
  setText(
    "profile-games",
    hasGameCount ? `${integer(profile.gamesPlayed)}전 ${integer(profile.gamesWon)}승` : "비공개"
  );

  const roleEl = document.getElementById("profile-role");
  roleEl.textContent = profile.role && profile.role !== "user" ? profile.role.toUpperCase() : "";
  roleEl.hidden = !roleEl.textContent;

  const countryEl = document.getElementById("profile-country");
  countryEl.innerHTML = "";
  if (profile.country) {
    countryEl.appendChild(createFlagElement(profile.country));
    countryEl.hidden = false;
  } else {
    countryEl.hidden = true;
  }

  const badgesEl = document.getElementById("profile-badges");
  badgesEl.innerHTML = "";
  (profile.badges || []).forEach((badge) => {
    const li = document.createElement("li");
    li.className = "badge";
    li.textContent = badge.id;
    li.title = badge.label || badge.id;
    badgesEl.appendChild(li);
  });
}

function renderLeague(league) {
  const rankEl = document.getElementById("league-rank");
  const rank = (league.rank || "z").toLowerCase();
  rankEl.textContent = rank === "z" ? "언랭크" : rank.toUpperCase();
  rankEl.dataset.rank = rank;

  setText("league-rating", decimal(league.rating, 1));
  setText("league-glicko", decimal(league.glicko, 0));
  setText("league-rd", decimal(league.rd, 0));
  setText("league-apm", decimal(league.apm, 2));
  setText("league-pps", decimal(league.pps, 2));
  setText("league-vs", decimal(league.vs, 2));
  setText(
    "league-record",
    isNumber(league.gamesPlayed) ? `${integer(league.gamesWon)} / ${integer(league.gamesPlayed)}` : "-"
  );

  document.getElementById("league-decaying").hidden = !league.decaying;
}

function renderSummaries(summaries) {
  for (const mode of SUMMARY_MODES) {
    const pre = document.getElementById(`summary-${mode}`);
    const status = document.getElementById(`summary-${mode}-status`);
    const data = summaries ? summaries[mode] : null;

    if (data) {
      pre.textContent = JSON.stringify(data, null, 2);
      status.textContent = "";
    } else {
      pre.textContent = "";
      status.textContent = "기록 없음";
    }
  }
}
