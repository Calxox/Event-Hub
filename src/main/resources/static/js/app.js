// app.js — tiny UX helpers
(function () {
    // ===== Theme toggle (light/dark) =====
    const STORAGE_KEY = "eh-theme";
    const root = document.documentElement;
    const saved = localStorage.getItem(STORAGE_KEY);
    if (saved === "dark" || (saved === null && window.matchMedia && window.matchMedia("(prefers-color-scheme: dark)").matches)) {
      root.setAttribute("data-theme", "dark");
    }
    const themeBtn = document.getElementById("themeToggle");
    if (themeBtn) {
      themeBtn.addEventListener("click", () => {
        const isDark = root.getAttribute("data-theme") === "dark";
        root.setAttribute("data-theme", isDark ? "light" : "dark");
        localStorage.setItem(STORAGE_KEY, isDark ? "light" : "dark");
      });
    }
  
    // ===== Mobile nav toggle =====
    const navBtn = document.getElementById("navToggle");
    const nav = document.getElementById("primaryNav");
    if (navBtn && nav) {
      navBtn.addEventListener("click", () => {
        const open = nav.getAttribute("data-open") === "true";
        nav.setAttribute("data-open", String(!open));
        navBtn.setAttribute("aria-expanded", String(!open));
      });
    }
  
    // ===== Live search =====
    const searchInput = document.getElementById("eventSearch");
    if (searchInput) {
      const cards = Array.from(document.querySelectorAll(".event-card"));
      const normalize = s => (s || "").toLowerCase();
      searchInput.addEventListener("input", () => {
        const q = normalize(searchInput.value);
        cards.forEach(card => {
          const hay = normalize(card.dataset.title + " " + card.dataset.meta + " " + card.textContent);
          card.style.display = hay.includes(q) ? "" : "none";
        });
      });
    }
  
    // ===== Fake RSVP demo =====
    document.addEventListener("click", (e) => {
      const el = e.target.closest("[data-demo-rsvp]");
      if (!el) return;
      e.preventDefault();
      el.disabled = true;
      el.textContent = "⏳ Saving...";
      setTimeout(() => {
        el.textContent = "RSVP’d ✓";
      }, 700);
    });
  })();


// === Password Show

function togglePassword() {
    const passwordField = document.getElementById("password");
    passwordField.type = passwordField.type === "password" ? "text" : "password";
}

function toggleConfirmPassword() {
    const passwordField = document.getElementById("confirmPassword");
    passwordField.type = passwordField.type === "password" ? "text" : "password";
}

//Disable button after submitting
//Requires a form with id 'form' and a button with id 'submit-btn'
document.getElementById("form").addEventListener("submit",function (){
    const submitButton = document.getElementById("submit-btn");
    submitButton.disabled = true;
    submitButton.innerText = "Submitting...";
});
