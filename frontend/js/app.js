const searchForm = document.getElementById("search-form");
const searchInput = document.getElementById("search-input");
const statusEl = document.getElementById("status");
const resultEl = document.getElementById("result");

const SUMMARY_LABELS = {
  "40l": "40 라인 스프린트",
  blitz: "블리츠",
  zenith: "퀵 플레이",
};

searchForm.addEventListener("submit", (event) => {
  event.preventDefault();
  const query = searchInput.value.trim();
  if (query) {
    fetchUser(query);
  }
});

async function fetchUser(query) {
  showStatus(`"${query}" 검색 중...`);
  resultEl.hidden = true;

  try {
    const res = await fetch(`${API_BASE_URL}/api/tetrio/users/${encodeURIComponent(query)}`);
    const body = await res.json();

    if (!res.ok) {
      showStatus(body.message || "전적을 불러오지 못했습니다.", true);
      return;
    }

    render(body);
    hideStatus();
  } catch (err) {
    showStatus("백엔드 서버에 연결할 수 없습니다. 잠시 후 다시 시도해 주세요.", true);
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
  const { profile, summaries } = data;
  renderProfile(profile);
  renderLeague(profile.league);
  renderSummaries(summaries);
  resultEl.hidden = false;
}

function renderProfile(profile) {
  document.getElementById("profile-username").textContent = profile.username;
  document.getElementById("profile-xp").textContent = Math.floor(profile.xp).toLocaleString("ko-KR");
  document.getElementById("profile-games").textContent =
    `${profile.gamesPlayed.toLocaleString("ko-KR")}전 ${profile.gamesWon.toLocaleString("ko-KR")}승`;

  const roleEl = document.getElementById("profile-role");
  roleEl.textContent = profile.role && profile.role !== "user" ? profile.role.toUpperCase() : "";
  roleEl.hidden = !roleEl.textContent;

  const countryEl = document.getElementById("profile-country");
  if (profile.country) {
    countryEl.textContent = countryFlagEmoji(profile.country);
    countryEl.title = profile.country;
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

  document.getElementById("league-rating").textContent = league.rating.toFixed(1);
  document.getElementById("league-glicko").textContent = league.glicko.toFixed(0);
  document.getElementById("league-rd").textContent = league.rd.toFixed(0);
  document.getElementById("league-apm").textContent = league.apm.toFixed(2);
  document.getElementById("league-pps").textContent = league.pps.toFixed(2);
  document.getElementById("league-vs").textContent = league.vs.toFixed(2);
  document.getElementById("league-record").textContent =
    `${league.gamesWon.toLocaleString("ko-KR")} / ${league.gamesPlayed.toLocaleString("ko-KR")}`;

  document.getElementById("league-decaying").hidden = !league.decaying;
}

function renderSummaries(summaries) {
  for (const mode of Object.keys(SUMMARY_LABELS)) {
    const pre = document.getElementById(`summary-${mode}`);
    const data = summaries ? summaries[mode] : null;
    pre.textContent = data ? JSON.stringify(data, null, 2) : "기록 없음";
  }
}

// ISO 3166-1 alpha-2 국가 코드를 지역 표시 기호(Regional Indicator Symbol) 이모지로 변환.
function countryFlagEmoji(countryCode) {
  return countryCode
    .toUpperCase()
    .replace(/./g, (char) => String.fromCodePoint(127397 + char.charCodeAt(0)));
}
