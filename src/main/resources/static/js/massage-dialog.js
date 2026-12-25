/*
 * Step 6e: massage details windows on /massages.
 *
 * - Clicking a card (link "#classic") opens the <dialog id="classic"> as a window.
 * - Links from other pages (/massages#classic) open that window when the page loads.
 * - The window closes with ×, with Esc, or by clicking the dark area around it.
 * - The address bar follows: #classic while open, back to /massages when closed,
 *   so the browser's Back button and shared links behave as expected.
 */
(function () {
    // Tells the CSS that JavaScript works (without it, the details are shown as normal sections).
    document.documentElement.classList.add('js');

    const dialogs = document.querySelectorAll('.massage-dialog');
    if (!dialogs.length || typeof HTMLDialogElement === 'undefined') {
        return; // not on the massages page, or a very old browser
    }

    function open(id, updateAddress) {
        const dialog = document.getElementById(id);
        if (!dialog || !dialog.classList.contains('massage-dialog')) {
            return;
        }
        dialogs.forEach((d) => d.open && d.close());
        dialog.showModal();
        dialog.scrollTop = 0;
        if (updateAddress) {
            history.pushState(null, '', '#' + id);
        }
    }

    function closeAll() {
        dialogs.forEach((d) => d.open && d.close());
    }

    // Cards: open the window instead of jumping down the page
    document.querySelectorAll('.massage-pick').forEach((card) => {
        card.addEventListener('click', (event) => {
            event.preventDefault();
            open(card.getAttribute('href').slice(1), true);
        });
    });

    dialogs.forEach((dialog) => {
        // × button
        dialog.querySelector('[data-close]').addEventListener('click', () => dialog.close());
        // click on the dark backdrop (outside the white box) closes the window
        dialog.addEventListener('click', (event) => {
            if (event.target === dialog) {
                dialog.close();
            }
        });
        // when closed in any way (×, Esc, backdrop): remove #classic from the address
        dialog.addEventListener('close', () => {
            if (location.hash === '#' + dialog.id) {
                history.pushState(null, '', location.pathname + location.search);
            }
        });
    });

    // Back / Forward buttons
    window.addEventListener('popstate', () => {
        if (location.hash) {
            open(location.hash.slice(1), false);
        } else {
            closeAll();
        }
    });

    // Opened with /massages#classic from another page
    if (location.hash) {
        open(location.hash.slice(1), false);
    }
})();
