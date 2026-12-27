// 语镜 Spark Studio - 通用交互
(function () {
    'use strict';

    // 上传区域 (点击 / 拖拽)
    document.addEventListener('click', function (e) {
        const trigger = e.target.closest('[data-upload-trigger]');
        if (trigger) {
            const targetSel = trigger.getAttribute('data-upload-target');
            const target = targetSel ? document.querySelector(targetSel) : null;
            if (target) target.click();
        }
    });

    document.addEventListener('change', function (e) {
        if (e.target.matches('.upload-zone input[type=file]')) {
            const zone = e.target.closest('.upload-zone');
            const nameEl = zone ? zone.querySelector('.filename') : null;
            if (nameEl && e.target.files.length > 0) {
                nameEl.textContent = '已选择: ' + e.target.files[0].name;
                // 同步 URL 输入框
                const urlInput = zone.parentElement.querySelector('input[name$="Url"]');
                if (urlInput) urlInput.value = '';
            }
        }
    });

    // 拖拽上传
    document.addEventListener('dragover', function (e) {
        const zone = e.target.closest('.upload-zone');
        if (zone) { e.preventDefault(); zone.classList.add('drag-over'); }
    });
    document.addEventListener('dragleave', function (e) {
        const zone = e.target.closest('.upload-zone');
        if (zone) zone.classList.remove('drag-over');
    });
    document.addEventListener('drop', function (e) {
        const zone = e.target.closest('.upload-zone');
        if (!zone) return;
        e.preventDefault();
        zone.classList.remove('drag-over');
        const input = zone.querySelector('input[type=file]');
        if (input && e.dataTransfer.files.length > 0) {
            input.files = e.dataTransfer.files;
            const nameEl = zone.querySelector('.filename');
            if (nameEl) nameEl.textContent = '已选择: ' + e.dataTransfer.files[0].name;
        }
    });

    // 二次确认删除
    document.addEventListener('submit', function (e) {
        const form = e.target;
        if (form.matches('form[data-confirm]')) {
            const msg = form.getAttribute('data-confirm') || '确认此操作吗?';
            if (!confirm(msg)) e.preventDefault();
        }
    });

    // 自动隐藏 alert (3s)
    setTimeout(function () {
        document.querySelectorAll('.alert').forEach(function (el) {
            el.style.transition = 'opacity .4s';
            el.style.opacity = '0';
            setTimeout(function () { el.remove(); }, 400);
        });
    }, 3500);
})();