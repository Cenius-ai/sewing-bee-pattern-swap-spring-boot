/* Sewing Bee Pattern Swap — small, dependency-free behaviour.
   Password reveal on the sign-in cards, confirmations for destructive actions,
   and the hero's two-layer depth drift (transform only, reduced-motion aware). */
(function () {
  "use strict";

  var reduceMotion = window.matchMedia("(prefers-reduced-motion: reduce)");

  function wirePasswordToggles() {
    var toggles = document.querySelectorAll("[data-toggle-password]");
    Array.prototype.forEach.call(toggles, function (toggle) {
      var field = document.getElementById(toggle.getAttribute("data-toggle-password"));
      if (!field) {
        return;
      }
      toggle.addEventListener("click", function () {
        var revealed = field.getAttribute("type") === "text";
        field.setAttribute("type", revealed ? "password" : "text");
        toggle.setAttribute("aria-pressed", revealed ? "false" : "true");
        toggle.textContent = revealed ? "Show" : "Hide";
        field.focus();
      });
    });
  }

  function wireConfirmations() {
    var forms = document.querySelectorAll("form[data-confirm]");
    Array.prototype.forEach.call(forms, function (form) {
      form.addEventListener("submit", function (event) {
        if (!window.confirm(form.getAttribute("data-confirm"))) {
          event.preventDefault();
        }
      });
    });
  }

  function wireGuardedSubmits() {
    var forms = document.querySelectorAll("form[data-guard]");
    Array.prototype.forEach.call(forms, function (form) {
      form.addEventListener("submit", function (event) {
        if (form.dataset.submitting === "true") {
          event.preventDefault();
          return;
        }
        form.dataset.submitting = "true";
        var buttons = form.querySelectorAll("button[type=submit]");
        Array.prototype.forEach.call(buttons, function (button) {
          button.disabled = true;
          if (button.dataset.busyLabel) {
            button.textContent = button.dataset.busyLabel;
          }
        });
      });
    });
  }

  function wireHeroDrift() {
    var layers = document.querySelectorAll("[data-drift]");
    if (!layers.length || reduceMotion.matches) {
      return;
    }
    var ticking = false;
    function update() {
      var offset = Math.min(window.scrollY, 240);
      Array.prototype.forEach.call(layers, function (layer) {
        var ratio = parseFloat(layer.getAttribute("data-drift")) || 1;
        var shift = Math.max(-40, Math.min(40, (offset - 120) * (ratio - 1) * 0.35));
        layer.style.transform = "translate3d(0," + shift.toFixed(2) + "px,0)";
      });
      ticking = false;
    }
    window.addEventListener("scroll", function () {
      if (!ticking) {
        ticking = true;
        window.requestAnimationFrame(update);
      }
    }, { passive: true });
  }

  function init() {
    wirePasswordToggles();
    wireConfirmations();
    wireGuardedSubmits();
    wireHeroDrift();
  }

  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", init);
  } else {
    init();
  }
})();
