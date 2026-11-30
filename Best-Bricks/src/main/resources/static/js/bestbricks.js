document.addEventListener('DOMContentLoaded', () => {
    const mobileBtn = document.getElementById('mobileMenuBtn');
    const headerNav = document.getElementById('headerNav');
    if (mobileBtn && headerNav) {
        mobileBtn.addEventListener('click', () => {
            headerNav.classList.toggle('open');
        });
    }

    // Galeria multi-angulo na pagina de produto
    const mainImg = document.getElementById('galleryMainImg');
    const thumbs = document.querySelectorAll('.gallery-thumb');
    thumbs.forEach(thumb => {
        thumb.addEventListener('click', () => {
            const src = thumb.getAttribute('data-image');
            const alt = thumb.getAttribute('data-alt');
            if (mainImg && src) {
                mainImg.src = src;
                if (alt) mainImg.alt = alt;
                thumbs.forEach(t => t.classList.remove('active'));
                thumb.classList.add('active');
            }
        });
    });

    // Alternar detalhes PIX / Cartao no checkout
    const methodRadios = document.querySelectorAll('input[name="paymentMethod"]');
    const cardSection = document.getElementById('cardFieldsSection');
    const pixNote = document.getElementById('pixNoteSection');
    const syncPaymentSections = () => {
        const selected = document.querySelector('input[name="paymentMethod"]:checked');
        if (!selected) return;
        const isCard = selected.value === 'CREDIT_CARD';
        if (cardSection) cardSection.style.display = isCard ? 'block' : 'none';
        if (pixNote) pixNote.style.display = isCard ? 'none' : 'block';
    };
    methodRadios.forEach(r => r.addEventListener('change', syncPaymentSections));
    syncPaymentSections();

    // Copiar codigo PIX
    const copyBtn = document.getElementById('copyPixBtn');
    const pixCode = document.getElementById('pixCopyPasteCode');
    const copyFeedback = document.getElementById('copyPixFeedback');
    if (copyBtn && pixCode) {
        copyBtn.addEventListener('click', async () => {
            try {
                await navigator.clipboard.writeText(pixCode.value || pixCode.textContent);
                if (copyFeedback) {
                    copyFeedback.textContent = 'Código PIX copiado!';
                    copyFeedback.style.display = 'block';
                }
            } catch (err) {
                pixCode.select?.();
                document.execCommand?.('copy');
                if (copyFeedback) {
                    copyFeedback.textContent = 'Código selecionado para cópia.';
                    copyFeedback.style.display = 'block';
                }
            }
        });
    }
});
