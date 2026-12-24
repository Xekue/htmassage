/*
 * Step 6c: village checker on /contact.
 * Runs only in the browser: while you type, it looks for a place whose Bulgarian
 * or Latin name starts with the text, highlights it and shows "Да, идвам в ...!".
 * The texts come from data-yes / data-no on #village, so they are already translated.
 */
(function () {
    const box = document.getElementById('village');
    const input = document.getElementById('village-input');
    const result = document.getElementById('village-result');
    if (!box || !input || !result) {
        return; // not on the contact page
    }

    const chips = Array.from(box.querySelectorAll('.place-chips li'));
    const normalize = (text) => (text || '').toLowerCase().trim();

    input.addEventListener('input', function () {
        const query = normalize(input.value);
        chips.forEach((chip) => chip.classList.remove('match'));
        result.textContent = '';
        result.classList.remove('yes');

        if (query.length < 2) {
            return; // wait for at least 2 letters
        }

        const found = chips.find((chip) =>
            normalize(chip.dataset.bg).startsWith(query) || normalize(chip.dataset.en).startsWith(query));

        if (found) {
            found.classList.add('match');
            result.textContent = '✓ ' + box.dataset.yes + ' ' + found.textContent + '!';
            result.classList.add('yes');
        } else {
            result.textContent = box.dataset.no;
        }
    });
})();
