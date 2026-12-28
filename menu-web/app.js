// Clean inline SVG icons matching the reference category icon bar
const ICONS = {
  all: `<svg viewBox="0 0 24 24" fill="currentColor"><path d="M4 4h7v7H4V4Zm9 0h7v7h-7V4ZM4 13h7v7H4v-7Zm9 0h7v7h-7v-7Z"/></svg>`,
  nasi: `<svg viewBox="0 0 24 24" fill="currentColor"><path d="M12 4a6 6 0 0 0-5.9 5H4a1 1 0 0 0-.98 1.2A9 9 0 0 0 12 18a9 9 0 0 0 8.98-7.8A1 1 0 0 0 20 9h-2.1A6 6 0 0 0 12 4Zm0 2a4 4 0 0 1 3.86 3H8.14A4 4 0 0 1 12 6Zm-5 13h10v2H7v-2Z"/></svg>`,
  lauk: `<svg viewBox="0 0 24 24" fill="currentColor"><path d="M15.5 3a5.5 5.5 0 0 0-4.9 8L4.8 16.8a1.7 1.7 0 0 0-2.1 2.1l.4.4a1.7 1.7 0 0 0 2.1-2.1L11 11.4a5.5 5.5 0 1 0 4.5-8.4Zm0 3a2.5 2.5 0 1 1 0 5 2.5 2.5 0 0 1 0-5Z"/></svg>`,
  kuah: `<svg viewBox="0 0 24 24" fill="currentColor"><path d="M3 11h18a1 1 0 0 1 1 1 9 9 0 0 1-9 9h-2a9 9 0 0 1-9-9 1 1 0 0 1 1-1Zm4-6h2v4H7V5Zm4-2h2v6h-2V3Zm4 2h2v4h-2V5Z"/></svg>`,
  seblak: `<svg viewBox="0 0 24 24" fill="currentColor"><path d="M12 2c2 3 4 5.2 4 8a4 4 0 1 1-8 0c0-1.6.7-3 2-4.6C10.5 7 11.5 7 12 2Zm-9 11h18a9 9 0 0 1-18 0Z"/></svg>`,
  topping: `<svg viewBox="0 0 24 24" fill="currentColor"><circle cx="8" cy="14" r="4"/><circle cx="16" cy="14" r="4"/><circle cx="12" cy="8" r="4"/></svg>`,
  minuman: `<svg viewBox="0 0 24 24" fill="currentColor"><path d="M14 2h3v2h-1.4l-.8 3H19l-1.5 13a2 2 0 0 1-2 1.8H8.5a2 2 0 0 1-2-1.8L5 7h7.7l1.3-5Zm-6.8 7 1.3 10.8h7L16.8 9H7.2Z"/></svg>`
};

const MENU_GROUPS = [
  {
    id: "nasi",
    tabLabel: "Menu Nasi",
    title: "Menu Nasi",
    icon: ICONS.nasi,
    items: [
      { id: "n1", name: "Nasi Betutu Kampung", price: 35000, photo: "assets/photos/nasi_betutu.webp" },
      { id: "n2", name: "Nasi Betutu Bakar Kampung", price: 32000 },
      { id: "n3", name: "Nasi Betutu Bakar Horn", price: 20000 },
      { id: "n4", name: "Nasi Ayam Bacem Bakar Kampung", price: 32000 },
      { id: "n5", name: "Nasi Ayam Bacem Goreng", price: 30000 },
      { id: "n6", name: "Nasi Ayam Bacem Bakar Horn", price: 18000 },
      { id: "n7", name: "Nasi + Ayam Bacem Sambal Gami", price: 20000 },
      { id: "n8", name: "Nasi Koloke", price: 25000 }
    ]
  },
  {
    id: "lauk",
    tabLabel: "Ayam & Lauk",
    title: "Ayam dan Lauk",
    icon: ICONS.lauk,
    items: [
      { id: "l1", name: "Ayam Betutu Kampung", price: 35000 },
      { id: "l2", name: "Ayam Betutu Horn", price: 25000 },
      { id: "l3", name: "Ayam Bacem Sambal Gami", price: 20000, photo: "assets/photos/l3_ayam_bacem_sambal_gami.webp" },
      { id: "l4", name: "Ayam Bacem Bakar", price: 18000 },
      { id: "l5", name: "Ayam Bacem Goreng", price: 18000 },
      { id: "l6", name: "Ayam Laos", price: 18000 },
      { id: "l7", name: "Ayam Goreng Sambal Pencit", price: 22000 },
      { id: "l8", name: "Paru Sambal Gami", price: 20000 }
    ]
  },
  {
    id: "kuah",
    tabLabel: "Soto & Kuah",
    title: "Soto, Rawon, dan Kesrut",
    icon: ICONS.kuah,
    items: [
      { id: "k1", name: "Soto Mini", price: 8000 },
      { id: "k2", name: "Soto Babat", price: 18000 },
      { id: "k3", name: "Soto Daging", price: 20000, photo: "assets/photos/soto_rawon.webp" },
      { id: "k4", name: "Rawon", price: 20000 },
      { id: "k5", name: "Kesrut Kampung", price: 25000 },
      { id: "k6", name: "Kesrut Horn", price: 20000 },
      { id: "k7", name: "Kesrut Kikil", price: 22000 }
    ]
  },
  {
    id: "seblak",
    tabLabel: "Seblak",
    title: "Seblak",
    icon: ICONS.seblak,
    items: [
      { id: "s1", name: "Seblak Biasa", price: 15000, desc: "Mie, sayuran, sosis, pentol, krupuk, makaroni.", photo: "assets/photos/s1_seblak_biasa.webp" },
      { id: "s2", name: "Seblak Rambak", price: 18000, desc: "Seblak biasa + rambak." },
      { id: "s3", name: "Seblak Telur Orak Arik", price: 18000, desc: "Seblak biasa + telur orak arik." },
      { id: "s4", name: "Seblak Pentol Mercon", price: 20000, desc: "Seblak biasa + pentol mercon." },
      { id: "s5", name: "Seblak Pentol Urat", price: 20000, desc: "Seblak biasa + pentol urat." },
      { id: "s6", name: "Seblak Pentol Jamur", price: 20000, desc: "Seblak biasa + pentol jamur." },
      { id: "s7", name: "Seblak Spagety", price: 20000, desc: "Seblak biasa + spagety." },
      { id: "s8", name: "Seblak Siomay", price: 20000, desc: "Seblak biasa + siomay." },
      { id: "s9", name: "Seblak Jumbo", price: 25000, desc: "Seblak biasa 2 porsi." },
      { id: "s10", name: "Seblak Kerang", price: 25000, desc: "Kerang bambu, ijo, batik." }
    ]
  },
  {
    id: "topping",
    tabLabel: "Topping",
    title: "Topping Seblak",
    icon: ICONS.topping,
    hideTab: true,
    items: [
      { id: "t1", name: "Bakso Ikan", price: 1000, photo: "assets/photos/t1_bakso_ikan.webp" },
      { id: "t2", name: "Shrimp Tail", price: 2000 },
      { id: "t3", name: "Chicken Wings", price: 3000, photo: "assets/photos/t3_chicken_wings.webp" },
      { id: "t4", name: "Snow Strip", price: 1000 },
      { id: "t5", name: "Dumpling Keju", price: 2000, photo: "assets/photos/t5_dumpling_keju.webp" },
      { id: "t6", name: "Sosis", price: 2000 },
      { id: "t7", name: "Odeng", price: 1500 },
      { id: "t8", name: "Scallop", price: 2000 },
      { id: "t9", name: "Ceker", price: 2000, photo: "assets/photos/t9_ceker.webp" },
      { id: "t10", name: "Telur", price: 3000 },
      { id: "t11", name: "Enoki", price: 2000, photo: "assets/photos/t11_enoki.webp" },
      { id: "t12", name: "Squid Flower", price: 3000 },
      { id: "t13", name: "Bakso Udang", price: 1000, photo: "assets/photos/t13_bakso_udang.webp" },
      { id: "t14", name: "Selada", price: 1000 }
    ]
  },
  {
    id: "minuman",
    tabLabel: "Minuman",
    title: "Minuman",
    icon: ICONS.minuman,
    items: [
      { id: "m1", name: "Teh (Panas/Es)", price: 4000 },
      { id: "m2", name: "Teh Tawar (Panas/Es)", price: 3000 },
      { id: "m3", name: "Jeruk Manis (Panas/Es)", price: 6000 },
      { id: "m4", name: "Jeruk Nipis (Panas/Es)", price: 5000 },
      { id: "ms1", name: "Good Day (Panas/Es)", price: 7000 },
      { id: "ms2", name: "Milo (Panas/Es)", price: 8000 },
      { id: "ms3", name: "Es Nutrisari", price: 5000 },
      { id: "sg1", name: "Es Dawet", price: 8000 },
      { id: "sg2", name: "Es Kuwut", price: 8000 },
      { id: "sg3", name: "Sirup Markisa", price: 6000 },
      { id: "sg4", name: "Sirup Kopi", price: 6000 },
      { id: "sg5", name: "Sirup Limau", price: 7000 },
      { id: "sg6", name: "Sirup Cincau", price: 7000 },
      { id: "tr1", name: "Beras Kencur", price: 8000 },
      { id: "tr2", name: "Temulawak", price: 8000 },
      { id: "tr3", name: "Gula Asem", price: 8000 },
      { id: "tr4", name: "Wedang Jahe", price: 8000 },
      { id: "tr5", name: "Wedang Jahe Gula Aren", price: 10000, photo: "assets/photos/minuman_tradisional.webp" },
      { id: "kp1", name: "Kopi Susu", price: 6000 },
      { id: "kp2", name: "Kopi Hitam", price: 4000 },
      { id: "kp3", name: "White Coffee", price: 5000 },
      { id: "a1", name: "Air Mineral 600 ml", price: 4000 },
      { id: "a2", name: "Air Mineral 220 ml", price: 1500 }
    ]
  }
];

const ALL_ITEMS = new Map();
MENU_GROUPS.forEach((g) => g.items.forEach((it) => ALL_ITEMS.set(it.id, { ...it, group: g })));

let activeCategory = "all";
let searchQuery = "";
let visibleItemIds = [];
let currentDetailId = null;

const categoryTabs = document.getElementById("categoryTabs");
const activeCategoryTitle = document.getElementById("activeCategoryTitle");
const searchInput = document.getElementById("searchInput");
const clearSearchBtn = document.getElementById("clearSearchBtn");
const seblakStrip = document.getElementById("seblak-info");
const menuContainer = document.getElementById("menuContainer");
const emptyState = document.getElementById("emptyState");
const scrollTopBtn = document.getElementById("scrollTopBtn");

// Detail modal elements
const detailDialog = document.getElementById("detailDialog");
const detailCloseBottomBtn = document.getElementById("detailCloseBottomBtn");
const detailPrevOverlayBtn = document.getElementById("detailPrevOverlayBtn");
const detailNextOverlayBtn = document.getElementById("detailNextOverlayBtn");
const detailMedia = document.getElementById("detailMedia");
const detailCategory = document.getElementById("detailCategory");
const detailCounter = document.getElementById("detailCounter");
const detailTitle = document.getElementById("detailTitle");
const detailDesc = document.getElementById("detailDesc");
const detailPrice = document.getElementById("detailPrice");
const detailExtra = document.getElementById("detailExtra");

const formatRupiah = (n) => "Rp" + Number(n).toLocaleString("id-ID");

function renderTabs() {
  const tabs = [
    { id: "all", label: "Semua", icon: ICONS.all },
    ...MENU_GROUPS.filter((g) => !g.hideTab).map((g) => ({ id: g.id, label: g.tabLabel, icon: g.icon }))
  ];
  categoryTabs.innerHTML = "";
  tabs.forEach((t) => {
    const btn = document.createElement("button");
    btn.type = "button";
    btn.className = "cat-tab" + (activeCategory === t.id ? " active" : "");
    btn.setAttribute("role", "tab");
    btn.setAttribute("aria-selected", String(activeCategory === t.id));
    btn.innerHTML = `${t.icon}<span>${t.label}</span>`;
    btn.addEventListener("click", () => {
      activeCategory = t.id;
      const found = MENU_GROUPS.find((g) => g.id === t.id);
      activeCategoryTitle.textContent = found ? found.title : "Semua Menu";
      renderTabs();
      renderMenu();
      window.scrollTo({ top: 0, behavior: "smooth" });
    });
    categoryTabs.appendChild(btn);
  });
}

function openDetailModal(item) {
  currentDetailId = item.id;

  detailMedia.innerHTML = "";
  const makePlaceholder = () => {
    const ph = document.createElement("div");
    ph.className = "thumb-placeholder";
    ph.innerHTML = `${item.group.icon}<span>${item.group.tabLabel}</span>`;
    return ph;
  };
  if (item.photo) {
    const img = document.createElement("img");
    img.src = item.photo;
    img.alt = item.name;
    img.onerror = () => {
      img.onerror = null;
      detailMedia.innerHTML = "";
      detailMedia.appendChild(makePlaceholder());
    };
    detailMedia.appendChild(img);
  } else {
    detailMedia.appendChild(makePlaceholder());
  }

  detailCategory.textContent = item.group.title;
  const posIdx = visibleItemIds.indexOf(item.id);
  detailCounter.textContent = posIdx >= 0 ? `${posIdx + 1} / ${visibleItemIds.length}` : "";

  const canNav = visibleItemIds.length > 1;
  detailPrevOverlayBtn.hidden = !canNav;
  detailNextOverlayBtn.hidden = !canNav;

  detailTitle.textContent = item.name;
  if (item.desc) {
    detailDesc.hidden = false;
    detailDesc.textContent = item.desc;
  } else {
    detailDesc.hidden = true;
  }
  detailPrice.textContent = formatRupiah(item.price);

  if (item.group.id === "seblak") {
    detailExtra.hidden = false;
    detailExtra.innerHTML = `<strong>Pilihan Rasa:</strong> Pedas Manis &bull; Pedas Gurih &bull; Goreng<br><strong>Level Pedas:</strong> Lvl 1 (Gratis) &bull; Lvl 2 (+Rp1.000) &bull; Lvl 3 (+Rp2.000)`;
  } else if (item.name.includes("(Panas/Es)")) {
    detailExtra.hidden = false;
    detailExtra.innerHTML = `<strong>Penyajian:</strong> Tersedia Panas / Hangat atau Es / Dingin.`;
  } else {
    detailExtra.hidden = true;
  }

  if (!detailDialog.open) detailDialog.showModal();
}

function navigateDetail(step) {
  if (!currentDetailId || visibleItemIds.length <= 1) return;
  const idx = visibleItemIds.indexOf(currentDetailId);
  const nextIdx = (idx + step + visibleItemIds.length) % visibleItemIds.length;
  const nextItem = ALL_ITEMS.get(visibleItemIds[nextIdx]);
  if (nextItem) openDetailModal(nextItem);
}

function closeDetailModal() {
  detailDialog.close();
}

detailPrevOverlayBtn.addEventListener("click", () => navigateDetail(-1));
detailNextOverlayBtn.addEventListener("click", () => navigateDetail(1));
detailCloseBottomBtn.addEventListener("click", closeDetailModal);
detailDialog.addEventListener("click", (e) => {
  if (e.target === detailDialog || e.target.classList.contains("detail-stage")) closeDetailModal();
});
window.addEventListener("keydown", (e) => {
  if (!detailDialog.open) return;
  if (e.key === "ArrowLeft") navigateDetail(-1);
  else if (e.key === "ArrowRight") navigateDetail(1);
});

function renderMenu() {
  const q = searchQuery.trim().toLowerCase();
  const groups = MENU_GROUPS.filter(
    (g) => activeCategory === "all" || g.id === activeCategory || (activeCategory === "seblak" && g.id === "topping")
  );
  seblakStrip.hidden = !(activeCategory === "all" || activeCategory === "seblak");

  menuContainer.innerHTML = "";
  visibleItemIds = [];
  let totalShown = 0;

  groups.forEach((group) => {
    const items = group.items
      .filter((it) => {
        if (!q) return true;
        return (
          it.name.toLowerCase().includes(q) ||
          (it.desc && it.desc.toLowerCase().includes(q)) ||
          group.title.toLowerCase().includes(q)
        );
      })
      .slice()
      .sort((a, b) => a.name.localeCompare(b.name, "id", { sensitivity: "base" }));
    if (items.length === 0) return;
    totalShown += items.length;
    items.forEach((it) => visibleItemIds.push(it.id));

    const section = document.createElement("section");
    section.className = "menu-section";
    if (activeCategory === "all" || group.hideTab) {
      const heading = document.createElement("h2");
      heading.className = "menu-section-heading";
      heading.textContent = group.title;
      section.appendChild(heading);
    }

    const grid = document.createElement("div");
    grid.className = "menu-grid";

    items.forEach((it) => {
      const fullItem = ALL_ITEMS.get(it.id);
      const imgSrc = it.photo || "";

      const card = document.createElement("article");
      card.className = "menu-card";
      card.setAttribute("role", "button");
      card.setAttribute("tabindex", "0");
      card.setAttribute("aria-label", `Lihat detail ${it.name}`);
      card.addEventListener("click", () => openDetailModal(fullItem));
      card.addEventListener("keydown", (e) => {
        if (e.key === "Enter" || e.key === " ") {
          e.preventDefault();
          openDetailModal(fullItem);
        }
      });

      const thumbWrap = document.createElement("div");
      thumbWrap.className = "thumb-wrap";
      const makePlaceholder = () => {
        const placeholder = document.createElement("div");
        placeholder.className = "thumb-placeholder";
        placeholder.innerHTML = `${group.icon}<span>${group.tabLabel}</span>`;
        return placeholder;
      };
      if (imgSrc) {
        const img = document.createElement("img");
        img.className = "thumb-img";
        img.src = imgSrc;
        img.alt = it.name;
        img.loading = "lazy";
        img.decoding = "async";
        img.onerror = () => {
          img.onerror = null;
          thumbWrap.replaceChild(makePlaceholder(), img);
        };
        thumbWrap.appendChild(img);
      } else {
        thumbWrap.appendChild(makePlaceholder());
      }

      const title = document.createElement("h3");
      title.className = "card-title";
      title.textContent = it.name;

      card.append(thumbWrap, title);
      if (it.desc) {
        const desc = document.createElement("p");
        desc.className = "card-desc";
        desc.textContent = it.desc;
        card.appendChild(desc);
      }

      const price = document.createElement("div");
      price.className = "card-price";
      price.textContent = formatRupiah(it.price);
      card.appendChild(price);

      grid.appendChild(card);
    });

    section.appendChild(grid);
    menuContainer.appendChild(section);
  });

  emptyState.hidden = totalShown > 0;
}

searchInput.addEventListener("input", () => {
  searchQuery = searchInput.value;
  clearSearchBtn.hidden = searchQuery.length === 0;
  renderMenu();
});

clearSearchBtn.addEventListener("click", () => {
  searchInput.value = "";
  searchQuery = "";
  clearSearchBtn.hidden = true;
  renderMenu();
  searchInput.focus();
});

window.addEventListener("scroll", () => {
  scrollTopBtn.hidden = window.scrollY < 320;
}, { passive: true });
scrollTopBtn.addEventListener("click", () => {
  window.scrollTo({ top: 0, behavior: "smooth" });
});

renderTabs();
renderMenu();

// Live Date & Time in Header (Bahasa Indonesia)
const liveTimeEl = document.getElementById("liveTime");
const liveDateEl = document.getElementById("liveDate");
if (liveTimeEl && liveDateEl) {
  const dateFmt = new Intl.DateTimeFormat("id-ID", {
    weekday: "long",
    day: "numeric",
    month: "short",
    year: "numeric"
  });
  const timeFmt = new Intl.DateTimeFormat("id-ID", {
    hour: "2-digit",
    minute: "2-digit",
    second: "2-digit",
    hour12: false
  });
  const updateClock = () => {
    const now = new Date();
    liveTimeEl.textContent = timeFmt.format(now).replace(/\./g, ":");
    liveDateEl.textContent = dateFmt.format(now);
  };
  updateClock();
  setInterval(updateClock, 1000);
}

// Fullscreen Toggle Button
const fullscreenBtn = document.getElementById("fullscreenBtn");
if (fullscreenBtn) {
  const iconEnter = fullscreenBtn.querySelector(".icon-enter");
  const iconExit = fullscreenBtn.querySelector(".icon-exit");
  const docEl = document.documentElement;
  const canFullscreen = Boolean(
    docEl.requestFullscreen || docEl.webkitRequestFullscreen
  );

  if (!canFullscreen) {
    fullscreenBtn.hidden = true;
  } else {
    const isFullscreen = () =>
      Boolean(document.fullscreenElement || document.webkitFullscreenElement);

    const syncFullscreenUI = () => {
      const active = isFullscreen();
      fullscreenBtn.setAttribute("aria-pressed", String(active));
      const label = active ? "Keluar Layar Penuh" : "Layar Penuh";
      fullscreenBtn.setAttribute("aria-label", label);
      fullscreenBtn.setAttribute("title", label);
      if (iconEnter) iconEnter.hidden = active;
      if (iconExit) iconExit.hidden = !active;
    };

    fullscreenBtn.addEventListener("click", async () => {
      try {
        if (!isFullscreen()) {
          if (docEl.requestFullscreen) {
            await docEl.requestFullscreen();
          } else if (docEl.webkitRequestFullscreen) {
            docEl.webkitRequestFullscreen();
          }
        } else {
          if (document.exitFullscreen) {
            await document.exitFullscreen();
          } else if (document.webkitExitFullscreen) {
            document.webkitExitFullscreen();
          }
        }
      } catch {
        // Ignore browser fullscreen rejection
      } finally {
        syncFullscreenUI();
      }
    });

    document.addEventListener("fullscreenchange", syncFullscreenUI);
    document.addEventListener("webkitfullscreenchange", syncFullscreenUI);
    syncFullscreenUI();
  }
}

// Welcome Popup (auto-closes after 30 seconds)
const welcomeDialog = document.getElementById("welcomeDialog");
const welcomeCloseBtn = document.getElementById("welcomeCloseBtn");
const welcomeCountdown = document.getElementById("welcomeCountdown");
if (welcomeDialog && welcomeCloseBtn && welcomeCountdown) {
  let remainingSec = 30;
  let countdownInterval = null;
  let autoCloseTimeout = null;

  const stopWelcomeTimers = () => {
    if (countdownInterval) {
      clearInterval(countdownInterval);
      countdownInterval = null;
    }
    if (autoCloseTimeout) {
      clearTimeout(autoCloseTimeout);
      autoCloseTimeout = null;
    }
  };

  const closeWelcome = () => {
    stopWelcomeTimers();
    if (welcomeDialog.open) welcomeDialog.close();
  };

  welcomeCloseBtn.addEventListener("click", closeWelcome);
  welcomeDialog.addEventListener("click", (e) => {
    if (e.target === welcomeDialog) closeWelcome();
  });
  welcomeDialog.addEventListener("close", stopWelcomeTimers);

  try {
    welcomeDialog.showModal();
    welcomeCountdown.textContent = String(remainingSec);
    countdownInterval = setInterval(() => {
      remainingSec = Math.max(0, remainingSec - 1);
      welcomeCountdown.textContent = String(remainingSec);
      if (remainingSec <= 0) closeWelcome();
    }, 1000);
    autoCloseTimeout = setTimeout(closeWelcome, 30000);
  } catch {
    // Fallback ignored if dialog unsupported
  }
}
