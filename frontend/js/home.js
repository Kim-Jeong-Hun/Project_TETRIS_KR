window.addEventListener("DOMContentLoaded", () => {
  bindSearchForm();
  loadLeaderboard();
  loadRankDistribution();
});

async function loadLeaderboard() {
  const status = document.getElementById("leaderboard-status");
  const table = document.getElementById("leaderboard-table");
  const body = document.getElementById("leaderboard-body");

  status.textContent = "불러오는 중...";
  try {
    const res = await fetch(`${API_BASE_URL}/api/tetrio/leaderboard/league?limit=50`);
    const data = await res.json();

    if (!res.ok) {
      status.textContent = data.message || "리더보드를 불러오지 못했습니다.";
      return;
    }
    if (!Array.isArray(data) || data.length === 0) {
      status.textContent = "표시할 리더보드 데이터가 없습니다.";
      return;
    }

    body.innerHTML = "";
    data.forEach((entry, index) => {
      const league = entry.league || {};
      const rank = (league.rank || "z").toLowerCase();
      const tr = document.createElement("tr");

      tr.appendChild(textCell(index + 1));

      const nameCell = document.createElement("td");
      const link = document.createElement("a");
      link.href = userPageUrl(entry.username);
      link.textContent = entry.username ?? "-";
      link.className = "user-link";
      nameCell.appendChild(link);
      tr.appendChild(nameCell);

      const countryCell = document.createElement("td");
      countryCell.appendChild(
        entry.country ? createFlagElement(entry.country) : document.createTextNode("-")
      );
      tr.appendChild(countryCell);

      const rankCell = document.createElement("td");
      const pill = document.createElement("span");
      pill.className = "rank-pill";
      pill.dataset.rank = rank;
      pill.textContent = league.rank ? league.rank.toUpperCase() : "-";
      rankCell.appendChild(pill);
      tr.appendChild(rankCell);

      tr.appendChild(textCell(formatNumber(league.rating, 1)));
      tr.appendChild(textCell(formatNumber(league.apm, 2)));
      tr.appendChild(textCell(formatNumber(league.pps, 2)));
      tr.appendChild(textCell(formatNumber(league.vs, 2)));

      body.appendChild(tr);
    });

    status.textContent = "";
    table.hidden = false;
  } catch (err) {
    status.textContent = "백엔드 서버에 연결할 수 없습니다.";
  }
}

function textCell(value) {
  const td = document.createElement("td");
  td.textContent = value;
  return td;
}

function formatNumber(value, digits) {
  return value != null ? value.toFixed(digits) : "-";
}

async function loadRankDistribution() {
  const status = document.getElementById("rank-distribution-status");
  const pre = document.getElementById("rank-distribution");

  status.textContent = "불러오는 중...";
  try {
    const res = await fetch(`${API_BASE_URL}/api/tetrio/league/ranks`);
    const data = await res.json();

    if (!res.ok) {
      status.textContent = data.message || "랭크 분포를 불러오지 못했습니다.";
      return;
    }

    pre.textContent = JSON.stringify(data, null, 2);
    status.textContent = "";
  } catch (err) {
    status.textContent = "백엔드 서버에 연결할 수 없습니다.";
  }
}
