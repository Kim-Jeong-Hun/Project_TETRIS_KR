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
  const summary = document.getElementById("rank-distribution-summary");
  const table = document.getElementById("rank-distribution-table");
  const body = document.getElementById("rank-distribution-body");

  status.textContent = "불러오는 중...";
  try {
    const res = await fetch(`${API_BASE_URL}/api/tetrio/league/ranks`);
    const data = await res.json();

    if (!res.ok) {
      status.textContent = data.message || "랭크 분포를 불러오지 못했습니다.";
      return;
    }

    const tiers = data.tiers || [];
    if (tiers.length === 0) {
      status.textContent = "표시할 랭크 분포 데이터가 없습니다.";
      return;
    }

    const total = data.total || 0;
    summary.textContent = `랭크가 부여된 전체 인원 ${total.toLocaleString("ko-KR")}명 기준`;

    // 분포 막대의 기준이 되는 최다 인원 등급.
    const maxCount = Math.max(...tiers.map((tier) => tier.count || 0));

    body.innerHTML = "";
    tiers.forEach((tier) => {
      const tr = document.createElement("tr");

      const rankCell = document.createElement("td");
      const pill = document.createElement("span");
      pill.className = "rank-pill rank-pill-sm";
      pill.dataset.rank = (tier.rank || "z").toLowerCase();
      pill.textContent = (tier.rank || "-").toUpperCase();
      rankCell.appendChild(pill);
      tr.appendChild(rankCell);

      // 컷오프는 명목 기준선(targetTr)이 아니라 실제 하한선(tr)을 보여준다.
      tr.appendChild(textCell(Math.round(tier.tr ?? 0).toLocaleString("ko-KR")));

      // 인원 수와 함께 상대적인 크기를 막대로 표시한다.
      const countCell = document.createElement("td");
      const bar = document.createElement("span");
      bar.className = "dist-bar";
      bar.style.width = maxCount > 0 ? `${((tier.count || 0) / maxCount) * 100}%` : "0";
      const countText = document.createElement("span");
      countText.className = "dist-count";
      countText.textContent = (tier.count || 0).toLocaleString("ko-KR");
      countCell.className = "dist-cell";
      countCell.appendChild(bar);
      countCell.appendChild(countText);
      tr.appendChild(countCell);

      const share = total > 0 ? ((tier.count || 0) / total) * 100 : 0;
      tr.appendChild(textCell(`${share.toFixed(1)}%`));
      tr.appendChild(textCell(formatPercentile(tier.percentile)));
      tr.appendChild(textCell(formatNumber(tier.apm, 2)));
      tr.appendChild(textCell(formatNumber(tier.pps, 2)));
      tr.appendChild(textCell(formatNumber(tier.vs, 2)));

      body.appendChild(tr);
    });

    status.textContent = "";
    table.hidden = false;
  } catch (err) {
    status.textContent = "백엔드 서버에 연결할 수 없습니다.";
  }
}

// percentile은 상위 누적 비율(0.002 = 상위 0.2%)이다.
function formatPercentile(percentile) {
  if (percentile == null) {
    return "-";
  }
  const percent = percentile * 100;
  // 상위 1% 미만 구간은 소수점을 살려야 등급 간 차이가 드러난다.
  return `상위 ${percent < 1 ? percent.toFixed(1) : percent.toFixed(0)}%`;
}
