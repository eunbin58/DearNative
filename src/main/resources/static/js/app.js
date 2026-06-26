document.addEventListener("DOMContentLoaded", function () {
  document.querySelectorAll("form[data-confirm]").forEach(function (form) {
    form.addEventListener("submit", function (event) {
      var message = form.getAttribute("data-confirm") || "계속 진행할까요?";
      if (!window.confirm(message)) {
        event.preventDefault();
      }
    });
  });

  document.querySelectorAll("form[data-correct-form]").forEach(function (form) {
    form.addEventListener("submit", function () {
      var button = form.querySelector("[data-loading-text]");
      if (!button) {
        return;
      }
      button.textContent = button.getAttribute("data-loading-text");
      button.disabled = true;
    });
  });

  document.querySelectorAll("textarea[data-countable]").forEach(function (textarea) {
    var counter = document.querySelector('[data-count-for="' + textarea.id + '"]');
    if (!counter) {
      return;
    }

    var updateCount = function () {
      counter.textContent = textarea.value.length + "자";
    };

    textarea.addEventListener("input", updateCount);
    updateCount();
  });
});
