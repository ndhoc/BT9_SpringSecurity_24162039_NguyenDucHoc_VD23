document.querySelectorAll('[data-password-toggle]').forEach((button) => {
    const field = document.getElementById(button.getAttribute('aria-controls'));
    if (!(field instanceof HTMLInputElement)) return;
    button.hidden = false;
    button.addEventListener('click', () => {
        const show = field.type === 'password';
        field.type = show ? 'text' : 'password';
        button.firstChild.nodeValue = show ? 'Ẩn' : 'Hiện';
    });
});
