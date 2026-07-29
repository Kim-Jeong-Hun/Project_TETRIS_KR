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

window.addEventListener("DOMContentLoaded", () => {
  loadLeaderboard();
  loadRankDistribution();
});

async function loadLeaderboard() {
  const statusEl2 = document.getElementById("leaderboard-status");
  const table = document.getElementById("leaderboard-table");
  const body = document.getElementById("leaderboard-body");

  statusEl2.textContent = "불러오는 중...";
  try {
    const res = await fetch(`${API_BASE_URL}/api/tetrio/leaderboard/league?country=kr&limit=20`);
    const data = await res.json();

    if (!res.ok) {
      statusEl2.textContent = data.message || "리더보드를 불러오지 못했습니다.";
      return;
    }
    if (!Array.isArray(data) || data.length === 0) {
      statusEl2.textContent = "표시할 리더보드 데이터가 없습니다.";
      return;
    }

    body.innerHTML = "";
    data.forEach((entry, index) => {
      const league = entry.league || {};
      const tr = document.createElement("tr");
      tr.innerHTML = `
        <td>${index + 1}</td>
        <td>${entry.username ?? "-"}</td>
        <td><span class="rank-pill" data-rank="${(league.rank || "z").toLowerCase()}">${(league.rank || "-").toUpperCase()}</span></td>
        <td>${league.rating != null ? league.rating.toFixed(1) : "-"}</td>
        <td>${league.apm != null ? league.apm.toFixed(2) : "-"}</td>
        <td>${league.pps != null ? league.pps.toFixed(2) : "-"}</td>
        <td>${league.vs != null ? league.vs.toFixed(2) : "-"}</td>
      `;
      body.appendChild(tr);
    });

    statusEl2.textContent = "";
    table.hidden = false;
  } catch (err) {
    statusEl2.textContent = "백엔드 서버에 연결할 수 없습니다.";
  }
}

async function loadRankDistribution() {
  const statusEl3 = document.getElementById("rank-distribution-status");
  const pre = document.getElementById("rank-distribution");

  statusEl3.textContent = "불러오는 중...";
  try {
    const res = await fetch(`${API_BASE_URL}/api/tetrio/league/ranks`);
    const data = await res.json();

    if (!res.ok) {
      statusEl3.textContent = data.message || "랭크 분포를 불러오지 못했습니다.";
      return;
    }

    pre.textContent = JSON.stringify(data, null, 2);
    statusEl3.textContent = "";
  } catch (err) {
    statusEl3.textContent = "백엔드 서버에 연결할 수 없습니다.";
  }
}

async function fetchUser(query) {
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
