// --- JS Logic for Modals ---

// 1. Функции открытия
window.showLoginModal = function() {
    const registerModal = document.getElementById('registerModal');
    const loginModal = document.getElementById('loginModal');

    if (registerModal) registerModal.style.display = "none";
    if (loginModal) loginModal.style.display = "block";
}

window.showRegisterModal = function() {
    const registerModal = document.getElementById('registerModal');
    const loginModal = document.getElementById('loginModal');

    if (loginModal) loginModal.style.display = "none";
    if (registerModal) registerModal.style.display = "block";
}

// 2. Функция закрытия
window.closeModal = function(modalId) {
    const modal = document.getElementById(modalId);
    if (modal) {
        modal.style.display = "none";
    }
}

// 3. Автоматическое открытие модального окна (очень важно для ошибок валидации/входа)
document.addEventListener('DOMContentLoaded', function() {
    const urlParams = new URLSearchParams(window.location.search);
    const hasError = urlParams.has('error');
    const hasSuccess = urlParams.has('success');

    // Проверяем, есть ли ошибки валидации (для формы регистрации)
    const registerErrorMessages = document.querySelectorAll('#registerModal .error-message');
    let hasValidationErrors = false;
    registerErrorMessages.forEach(msg => {
        if (msg.textContent.trim().length > 0) {
        hasValidationErrors = true;
    }
});

    if (hasValidationErrors) {
        // Ошибка валидации DTO
        showRegisterModal();
    } else if (hasError || hasSuccess) {
        // Ошибка аутентификации или успех регистрации
        showLoginModal();
    }
});
