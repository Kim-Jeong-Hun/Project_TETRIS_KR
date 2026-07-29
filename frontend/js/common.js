// ISO 3166-1 alpha-2 국가 코드를 지역 표시 기호(Regional Indicator Symbol) 이모지로 변환.
function countryFlagEmoji(countryCode) {
  return countryCode
    .toUpperCase()
    .replace(/./g, (char) => String.fromCodePoint(127397 + char.charCodeAt(0)));
}

function userPageUrl(username) {
  return `user.html?u=${encodeURIComponent(username)}`;
}

// 검색 폼은 두 페이지 모두에 있으므로 동작을 한곳에서 정의한다.
function bindSearchForm() {
  const form = document.getElementById("search-form");
  if (!form) {
    return;
  }
  form.addEventListener("submit", (event) => {
    event.preventDefault();
    const query = document.getElementById("search-input").value.trim();
    if (query) {
      window.location.href = userPageUrl(query);
    }
  });
}
