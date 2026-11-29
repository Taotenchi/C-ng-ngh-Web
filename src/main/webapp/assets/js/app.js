// FILE: src/main/webapp/assets/js/app.js
// NhàĐấtVN - Client-side helpers (Validation sau blur/submit + preview ảnh + inline edit)

'use strict';

// ============================================================
// 1. Validation sạch (không tô đỏ ô chưa chạm, xóa lỗi khi gõ)
// ============================================================
(function () {
    const forms = document.querySelectorAll('.needs-validation');

    function getErrorEl(field) {
        const parent = field.closest('.mb-2, .mb-3, .mb-4, .col-md-6, .col-md-4, .col-md-3, .col-12, .input-group') || field.parentElement;
        if (!parent) return null;
        let errEl = parent.querySelector('.nd-field-error[data-for="' + field.name + '"]');
        if (!errEl) {
            errEl = document.createElement('div');
            errEl.className = 'nd-field-error d-none';
            errEl.setAttribute('data-for', field.name);
            parent.appendChild(errEl);
        }
        return errEl;
    }

    function showFieldState(field) {
        const errEl = getErrorEl(field);
        if (field.checkValidity()) {
            field.classList.remove('nd-field-invalid');
            if (field.value.trim() !== '') {
                field.classList.add('nd-field-valid');
            } else {
                field.classList.remove('nd-field-valid');
            }
            if (errEl) {
                errEl.textContent = '';
                errEl.classList.add('d-none');
            }
        } else {
            field.classList.remove('nd-field-valid');
            field.classList.add('nd-field-invalid');
            if (errEl) {
                errEl.textContent = field.validationMessage || 'Thông tin chưa hợp lệ.';
                errEl.classList.remove('d-none');
            }
        }
    }

    function clearFieldError(field) {
        field.classList.remove('nd-field-invalid');
        const errEl = getErrorEl(field);
        if (errEl) {
            errEl.textContent = '';
            errEl.classList.add('d-none');
        }
    }

    forms.forEach(function (form) {
        const fields = form.querySelectorAll('input:not([type="hidden"]), select, textarea');

        fields.forEach(function (field) {
            field.addEventListener('blur', function () {
                if (field.value.trim() !== '' || field.dataset.touched === 'true') {
                    field.dataset.touched = 'true';
                    showFieldState(field);
                }
            });

            field.addEventListener('input', function () {
                field.dataset.touched = 'true';
                clearFieldError(field);
                if (field.checkValidity() && field.value.trim() !== '') {
                    field.classList.add('nd-field-valid');
                } else {
                    field.classList.remove('nd-field-valid');
                }
            });

            field.addEventListener('change', function () {
                field.dataset.touched = 'true';
                showFieldState(field);
            });
        });

        form.addEventListener('submit', function (event) {
            if (!form.checkValidity()) {
                event.preventDefault();
                event.stopPropagation();

                let firstInvalid = null;
                fields.forEach(function (field) {
                    field.dataset.touched = 'true';
                    showFieldState(field);
                    if (!field.checkValidity() && !firstInvalid) {
                        firstInvalid = field;
                    }
                });

                if (firstInvalid) {
                    firstInvalid.focus();
                }
            }
        }, false);
    });
})();

// ============================================================
// 2. Xác nhận mật khẩu khớp (trang đăng ký)
// ============================================================
(function () {
    const confirmInput = document.getElementById('regConfirmPassword');
    const passwordInput = document.getElementById('regPassword');
    if (!confirmInput || !passwordInput) return;

    function validateMatch() {
        if (confirmInput.value && passwordInput.value !== confirmInput.value) {
            confirmInput.setCustomValidity('Mật khẩu xác nhận không khớp.');
        } else {
            confirmInput.setCustomValidity('');
        }
    }

    confirmInput.addEventListener('input', validateMatch);
    passwordInput.addEventListener('input', validateMatch);
})();

// ============================================================
// 3. Preview ảnh upload trước khi submit (trang đăng / sửa tin)
// ============================================================
(function () {
    const imgInput = document.getElementById('propImages');
    const previewContainer = document.getElementById('imagePreview');
    const msgEl = document.getElementById('imageValidationMsg');
    if (!imgInput || !previewContainer) return;

    const MAX_IMAGES = 5;
    const MAX_SIZE_BYTES = 5 * 1024 * 1024;
    const ALLOWED_TYPES = ['image/jpeg', 'image/jpg', 'image/png', 'image/webp'];

    imgInput.addEventListener('change', function () {
        previewContainer.innerHTML = '';
        if (msgEl) {
            msgEl.textContent = '';
            msgEl.classList.add('d-none');
        }

        const existingCount = parseInt(imgInput.dataset.existingCount || '0', 10);
        const selectedFiles = Array.from(this.files);
        const errors = [];

        if (existingCount + selectedFiles.length > MAX_IMAGES) {
            errors.push(`Tổng số ảnh không được vượt quá ${MAX_IMAGES}. Hiện đã có ${existingCount} ảnh.`);
        }

        selectedFiles.forEach(function (file) {
            if (!ALLOWED_TYPES.includes(file.type)) {
                errors.push(`"${file.name}": Chỉ chấp nhận JPG, PNG, WEBP.`);
            } else if (file.size > MAX_SIZE_BYTES) {
                errors.push(`"${file.name}": Vượt quá 5MB (${(file.size / 1024 / 1024).toFixed(1)} MB).`);
            } else {
                const col = document.createElement('div');
                col.className = 'col-6 col-md-3';
                const wrapper = document.createElement('div');
                wrapper.className = 'preview-img-wrapper';

                const img = document.createElement('img');
                img.alt = file.name;
                const reader = new FileReader();
                reader.onload = function (e) { img.src = e.target.result; };
                reader.readAsDataURL(file);

                const label = document.createElement('div');
                label.className = 'small text-muted text-truncate px-2 py-1';
                label.textContent = file.name + ' (' + (file.size / 1024).toFixed(0) + ' KB)';

                wrapper.appendChild(img);
                wrapper.appendChild(label);
                col.appendChild(wrapper);
                previewContainer.appendChild(col);
            }
        });

        if (errors.length > 0 && msgEl) {
            msgEl.textContent = errors.join(' | ');
            msgEl.classList.remove('d-none');
        }
    });
})();

// ============================================================
// 4. Inline edit danh mục (trang admin/categories)
// ============================================================
(function () {
    document.querySelectorAll('.btn-edit-cat').forEach(function (btn) {
        btn.addEventListener('click', function () {
            const catId = this.dataset.catId;
            const label = document.querySelector('.edit-cat-label[data-cat-id="' + catId + '"]');
            const form = document.querySelector('.edit-cat-form[data-cat-id="' + catId + '"]');
            if (label) label.classList.add('d-none');
            if (form) form.classList.remove('d-none');
            if (form) form.querySelector('input[name="name"]').focus();
        });
    });

    document.querySelectorAll('.btn-cancel-edit').forEach(function (btn) {
        btn.addEventListener('click', function () {
            const catId = this.dataset.catId;
            const label = document.querySelector('.edit-cat-label[data-cat-id="' + catId + '"]');
            const form = document.querySelector('.edit-cat-form[data-cat-id="' + catId + '"]');
            if (label) label.classList.remove('d-none');
            if (form) form.classList.add('d-none');
        });
    });
})();

// ============================================================
// 5. Inline edit khu vực (trang admin/locations) — load vào form
// ============================================================
(function () {
    const locForm = document.getElementById('locationForm');
    if (!locForm) return;

    const locAction = document.getElementById('locAction');
    const locId = document.getElementById('locId');
    const locCity = document.getElementById('locCity');
    const locDistrict = document.getElementById('locDistrict');
    const locWard = document.getElementById('locWard');
    const locTitle = document.getElementById('locFormTitle');
    const locSubmitBtn = document.getElementById('locSubmitBtn');
    const locCancelBtn = document.getElementById('locCancelBtn');

    document.querySelectorAll('.btn-edit-loc').forEach(function (btn) {
        btn.addEventListener('click', function () {
            locAction.value = 'update';
            locId.value = this.dataset.locId;
            locCity.value = this.dataset.locCity || '';
            locDistrict.value = this.dataset.locDistrict || '';
            locWard.value = this.dataset.locWard || '';
            locTitle.textContent = 'Cập nhật khu vực';
            locSubmitBtn.textContent = 'Lưu thay đổi';
            locCancelBtn.classList.remove('d-none');
            locForm.scrollIntoView({ behavior: 'smooth', block: 'start' });
            locCity.focus();
        });
    });

    if (locCancelBtn) {
        locCancelBtn.addEventListener('click', function () {
            locAction.value = 'create';
            locId.value = '';
            locCity.value = '';
            locDistrict.value = '';
            locWard.value = '';
            locTitle.textContent = 'Thêm khu vực mới';
            locSubmitBtn.textContent = 'Thêm khu vực';
            locCancelBtn.classList.add('d-none');
            locForm.querySelectorAll('.nd-field-invalid, .nd-field-valid').forEach(function (el) {
                el.classList.remove('nd-field-invalid', 'nd-field-valid');
            });
            locForm.querySelectorAll('.nd-field-error').forEach(function (el) {
                el.classList.add('d-none');
                el.textContent = '';
            });
        });
    }
})();

// ============================================================
// 6. Tự động ẩn alert sau 6 giây
// ============================================================
(function () {
    document.querySelectorAll('.alert.alert-success, .alert.alert-warning').forEach(function (el) {
        setTimeout(function () {
            const bsAlert = bootstrap.Alert.getOrCreateInstance(el);
            if (bsAlert) bsAlert.close();
        }, 6000);
    });
})();

// ============================================================
// 7. Khóa nút submit sau khi click để tránh double-submit
// ============================================================
(function () {
    document.querySelectorAll('form').forEach(function (form) {
        form.addEventListener('submit', function () {
            const submitBtn = form.querySelector('button[type="submit"]');
            if (submitBtn && form.checkValidity()) {
                setTimeout(function () {
                    submitBtn.disabled = true;
                    submitBtn.textContent = 'Đang xử lý...';
                }, 50);
            }
        });
    });
})();
