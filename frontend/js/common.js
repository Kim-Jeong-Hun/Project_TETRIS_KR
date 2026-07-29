// 국기 이모지는 Windows에서 렌더링되지 않으므로(국가 코드 글자로 표시됨) 이미지를 쓴다.
// 외부 CDN 대신 프로젝트에 포함된 SVG를 사용한다 (assets/flags/, flag-icons MIT).
// 모두 4:3 비율이라 CSS에서 높이만 정하면 크기가 자동으로 통일된다.
const FLAG_ASSET_BASE = "assets/flags";

// 국가명은 브라우저 내장 Intl.DisplayNames로 한국어 표기를 얻는다 (별도 테이블 불필요).
const REGION_NAMES = (() => {
  try {
    return new Intl.DisplayNames(["ko"], { type: "region" });
  } catch (err) {
    return null;
  }
})();

function countryName(countryCode) {
  const code = countryCode.toUpperCase();
  if (REGION_NAMES) {
    try {
      return REGION_NAMES.of(code) || code;
    } catch (err) {
      // 표준 ISO 코드가 아닌 값이면 아래에서 코드 자체를 반환한다.
    }
  }
  return code;
}

/**
 * 국기 이미지를 담은 <span>을 만든다. 이미지 로드에 실패하면
 * (해당 국가 SVG가 없는 비표준 코드 등) 국가 코드 텍스트로 대체한다.
 */
function createFlagElement(countryCode) {
  const code = countryCode.toLowerCase();
  const name = countryName(countryCode);

  const wrapper = document.createElement("span");
  wrapper.className = "flag";
  wrapper.title = name;

  const img = document.createElement("img");
  img.className = "flag-img";
  img.src = `${FLAG_ASSET_BASE}/${code}.svg`;
  img.alt = name;
  img.loading = "lazy";
  img.addEventListener("error", () => {
    wrapper.textContent = countryCode.toUpperCase();
    wrapper.classList.add("flag-fallback");
  });

  wrapper.appendChild(img);
  return wrapper;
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
