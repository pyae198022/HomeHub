(() => {
  const cards = [...document.querySelectorAll(".property-card")];
  const filterForm = document.querySelector("#property-filters");
  const searchForm = document.querySelector("#search-form");
  const queryInput = document.querySelector("#search-query");
  const regionInput = document.querySelector("#region");
  const townshipInput = document.querySelector("#township");
  const minPriceInput = document.querySelector("#min-price");
  const maxPriceInput = document.querySelector("#max-price");
  const sortInput = document.querySelector("#sort-by");
  const resultCount = document.querySelector("#result-count");
  const filteredCount = document.querySelector("#filtered-count");
  const title = document.querySelector("#results-title");
  const emptyState = document.querySelector("#empty-results");
  const pagination = document.querySelector("#pagination");
  const pageSize = 4;
  let listingType = "sale";
  let page = 0;
  let matches = [];

  const selectedBedrooms = () => Number(document.querySelector('input[name="bedrooms"]:checked')?.value || 0);
  const selectedTypes = () => [...document.querySelectorAll('.type-filter input:checked')].map((input) => input.value);

  function render() {
    const query = queryInput.value.trim().toLowerCase();
    const region = regionInput.value.toLowerCase();
    const township = townshipInput.value.toLowerCase();
    const minPrice = minPriceInput.value === "" ? 0 : Number(minPriceInput.value);
    const maxPrice = maxPriceInput.value === "" ? Number.POSITIVE_INFINITY : Number(maxPriceInput.value);
    const minBedrooms = selectedBedrooms();
    const types = selectedTypes();

    matches = cards.filter((card) => {
      const text = card.innerText.toLowerCase();
      return card.dataset.listing === listingType
        && (!query || text.includes(query))
        && (!region || card.dataset.region.toLowerCase() === region)
        && (!township || card.dataset.township.toLowerCase() === township)
        && (!types.length || types.includes(card.dataset.type))
        && Number(card.dataset.price) >= minPrice
        && Number(card.dataset.price) <= maxPrice
        && (minBedrooms === 0 || Number(card.dataset.beds) >= minBedrooms);
    });

    if (sortInput.value === "price-low") matches.sort((a, b) => Number(a.dataset.price) - Number(b.dataset.price));
    else if (sortInput.value === "price-high") matches.sort((a, b) => Number(b.dataset.price) - Number(a.dataset.price));
    else matches.sort((a, b) => Number(b.dataset.date) - Number(a.dataset.date));

    const pageCount = Math.max(1, Math.ceil(matches.length / pageSize));
    page = Math.min(page, pageCount - 1);
    cards.forEach((card) => { card.hidden = true; });
    matches.slice(page * pageSize, (page + 1) * pageSize).forEach((card) => { card.hidden = false; });
    resultCount.textContent = String(matches.length);
    filteredCount.textContent = String(matches.length);
    title.textContent = listingType === "sale" ? "Properties for sale" : "Properties for rent";
    emptyState.hidden = matches.length > 0;
    pagination.replaceChildren();

    if (pageCount > 1) {
      if (page > 0) addPageButton("Previous", page - 1);
      for (let index = 0; index < pageCount; index += 1) addPageButton(String(index + 1), index, index === page);
      if (page < pageCount - 1) addPageButton("Next", page + 1);
    }
  }

  function addPageButton(label, destination, current = false) {
    const button = document.createElement("button");
    button.type = "button";
    button.textContent = label;
    button.setAttribute("aria-label", current ? `Page ${label}, current page` : `Go to page ${label}`);
    if (current) {
      button.classList.add("current");
      button.setAttribute("aria-current", "page");
    }
    button.addEventListener("click", () => {
      page = destination;
      render();
      document.querySelector(".results-heading").scrollIntoView({ behavior: "smooth", block: "start" });
    });
    pagination.append(button);
  }

  const filterPanel = document.querySelector("#filter-panel");
  const mobileFilterToggle = document.querySelector("#mobile-filter-toggle");

  if (mobileFilterToggle && filterPanel) {
    mobileFilterToggle.addEventListener("click", () => {
      const isOpen = filterPanel.classList.toggle("open");
      mobileFilterToggle.setAttribute("aria-expanded", String(isOpen));
    });
  }

  filterForm.addEventListener("submit", (event) => {
    event.preventDefault();
    page = 0;
    render();
    if (filterPanel && mobileFilterToggle && window.matchMedia("(max-width: 680px)").matches) {
      filterPanel.classList.remove("open");
      mobileFilterToggle.setAttribute("aria-expanded", "false");
    }
  });
  filterForm.addEventListener("reset", () => { window.setTimeout(() => { page = 0; queryInput.value = ""; render(); }, 0); });
  searchForm.addEventListener("submit", (event) => { event.preventDefault(); page = 0; render(); });
  sortInput.addEventListener("change", () => { page = 0; render(); });
  // document.querySelectorAll("[data-listing]").forEach((link) => {
    document.querySelectorAll(".market-nav [data-listing]").forEach((link) => {
    link.addEventListener("click", (event) => {
      event.preventDefault();
      listingType = link.dataset.listing;
      page = 0;
      document.querySelectorAll(".market-nav [data-listing]").forEach((navLink) => navLink.classList.toggle("selected", navLink.dataset.listing === listingType));
      render();
      document.querySelector(".results-area").scrollIntoView({ behavior: "smooth", block: "start" });
    });
  });
  document.querySelector("#empty-reset").addEventListener("click", () => {
    filterForm.reset();
    sortInput.value = "newest";
  });

  render();
})();