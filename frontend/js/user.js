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

// TETR.IO가 호스팅하는 이미지들. 배지 아트워크는 TETR.IO 저작물이라
// 저장소에 복사하지 않고 원본 URL을 그대로 참조한다.
const TETRIO_USER_CONTENT = "https://tetr.io/user-content";
const TETRIO_BADGE_BASE = "https://tetr.io/res/badges";

function renderProfile(profile) {
  setText("profile-username", profile.username || "-");
  setText("profile-xp", integer(profile.xp));

  // TETR.IO는 집계하지 않는 값을 -1로 내려보내므로 음수는 "없음"으로 취급한다.
  const hasGameCount = isNumber(profile.gamesPlayed) && profile.gamesPlayed >= 0;
  setText(
    "profile-games",
    hasGameCount ? `${integer(profile.gamesPlayed)}전 ${integer(profile.gamesWon)}승` : "비공개"
  );
  setText("profile-gametime", formatPlayTime(profile.gameTime));
  setText("profile-ar", isNumber(profile.ar) ? integer(profile.ar) : "-");
  setText("profile-friends", isNumber(profile.friendCount) ? integer(profile.friendCount) : "-");
  setText("profile-joined", formatDate(profile.ts));

  const roleEl = document.getElementById("profile-role");
  roleEl.textContent = profile.role && profile.role !== "user" ? profile.role.toUpperCase() : "";
  roleEl.hidden = !roleEl.textContent;

  // supporter_tier가 1 이상이면 등급까지 함께 보여준다.
  const supporterEl = document.getElementById("profile-supporter");
  const tier = isNumber(profile.supporterTier) ? profile.supporterTier : 0;
  supporterEl.textContent = tier > 1 ? `서포터 T${tier}` : "서포터";
  supporterEl.hidden = !profile.supporter && tier < 1;

  document.getElementById("profile-badstanding").hidden = !profile.badStanding;

  renderOldUsernames(profile.oldUsernames);
  renderDiscord(profile.connections);

  const countryEl = document.getElementById("profile-country");
  countryEl.innerHTML = "";
  if (profile.country) {
    countryEl.appendChild(createFlagElement(profile.country));
    countryEl.hidden = false;
  } else {
    countryEl.hidden = true;
  }

  renderAvatar(profile);
  renderBanner(profile);
  renderBadges(profile.badges || []);
}

// oldusernames의 원소는 문자열일 수도, { username, ts } 형태일 수도 있어 둘 다 받는다.
function renderOldUsernames(oldUsernames) {
  const el = document.getElementById("profile-oldnames");
  const names = (oldUsernames || [])
    .map((entry) => (typeof entry === "string" ? entry : entry && entry.username))
    .filter(Boolean);

  el.textContent = names.length ? `이전 닉네임: ${names.join(", ")}` : "";
  el.hidden = names.length === 0;
}

function renderDiscord(connections) {
  const el = document.getElementById("profile-discord");
  const discord = connections && connections.discord;
  const name = discord && (discord.displayUsername || discord.username);

  el.textContent = name ? `Discord: ${name}` : "";
  el.hidden = !name;
}

function renderAvatar(profile) {
  const holder = document.getElementById("profile-avatar");
  holder.innerHTML = "";

  // avatar_revision이 없거나 0이면 커스텀 아바타를 설정하지 않은 유저다.
  if (!profile.id || !profile.avatarRevision) {
    holder.appendChild(defaultAvatar(profile.username));
    return;
  }

  const img = document.createElement("img");
  img.className = "avatar-img";
  img.src = `${TETRIO_USER_CONTENT}/avatars/${profile.id}.jpg?rv=${profile.avatarRevision}`;
  img.alt = `${profile.username || "유저"}의 아바타`;
  img.addEventListener("error", () => {
    holder.innerHTML = "";
    holder.appendChild(defaultAvatar(profile.username));
  });
  holder.appendChild(img);
}

// 아바타가 없을 때 쓰는 대체 표시 — 닉네임 첫 글자.
function defaultAvatar(username) {
  const span = document.createElement("span");
  span.className = "avatar-fallback";
  span.textContent = (username || "?").charAt(0).toUpperCase();
  return span;
}

function renderBanner(profile) {
  const banner = document.getElementById("profile-banner");
  banner.style.backgroundImage = "";

  // 배너는 서포터 전용 기능이라 없는 경우가 더 많다.
  if (!profile.id || !profile.bannerRevision) {
    banner.hidden = true;
    return;
  }

  const url = `${TETRIO_USER_CONTENT}/banners/${profile.id}.jpg?rv=${profile.bannerRevision}`;
  // 실제로 불러와지는지 먼저 확인한 뒤에 표시해, 깨진 배너 영역이 남지 않게 한다.
  const probe = new Image();
  probe.addEventListener("load", () => {
    banner.style.backgroundImage = `url("${url}")`;
    banner.hidden = false;
  });
  probe.addEventListener("error", () => {
    banner.hidden = true;
  });
  probe.src = url;
}

function renderBadges(badges) {
  const badgesEl = document.getElementById("profile-badges");
  badgesEl.innerHTML = "";

  badges.forEach((badge) => {
    if (!badge || !badge.id) {
      return;
    }
    const li = document.createElement("li");
    li.className = "badge";
    li.title = badgeTooltip(badge);

    const img = document.createElement("img");
    img.className = "badge-img";
    img.src = `${TETRIO_BADGE_BASE}/${badge.id}.png`;
    img.alt = badge.label || badge.id;
    img.loading = "lazy";
    // 이미지를 못 받아오면 기존처럼 식별자 텍스트로 대체한다.
    img.addEventListener("error", () => {
      li.textContent = badge.id;
      li.classList.add("badge-fallback");
    });

    li.appendChild(img);
    badgesEl.appendChild(li);
  });
}

function badgeTooltip(badge) {
  const label = badge.label || badge.id;
  const awarded = formatDate(badge.ts);
  return awarded !== "-" ? `${label} (${awarded})` : label;
}

function formatDate(value) {
  if (!value) {
    return "-";
  }
  const date = new Date(value);
  return Number.isNaN(date.getTime()) ? "-" : date.toLocaleDateString("ko-KR");
}

// gametime은 초 단위이며, 집계하지 않는 계정은 -1로 온다.
function formatPlayTime(seconds) {
  if (!isNumber(seconds) || seconds < 0) {
    return "비공개";
  }
  const hours = Math.floor(seconds / 3600);
  if (hours >= 1) {
    return `${hours.toLocaleString("ko-KR")}시간`;
  }
  return `${Math.floor(seconds / 60).toLocaleString("ko-KR")}분`;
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
