(function () {
    const DH = window.DH;
    const { title } = DH.modalParts;

    DH.form = ({ title: heading, fields, submitText = '저장', width = 'w-[520px]', onSubmit }) => {
        const input = (f) => {
            const base =
                'w-full px-3.5 py-2 border border-gray-200 rounded-lg text-xs outline-none focus:border-blue-500 focus:ring-1 focus:ring-blue-500 transition-all disabled:bg-gray-50 disabled:text-gray-500';
            const attrs = `id="fm-${f.name}" name="${f.name}" ${f.readonly ? 'disabled' : ''} ${f.placeholder ? `placeholder="${DH.esc(f.placeholder)}"` : ''}`;
            if (f.type === 'select')
                return `<div class="relative w-full"><select ${attrs} class="${base} appearance-none bg-white cursor-pointer pr-8">${f.options}</select><div class="absolute right-3 top-1/2 -translate-y-1/2 pointer-events-none text-gray-500 text-xs">▼</div></div>`;
            if (f.type === 'textarea')
                return `<textarea ${attrs} class="${base} h-20 resize-none">${DH.esc(f.value ?? '')}</textarea>`;
            return `<input type="${f.type || 'text'}" ${attrs} value="${DH.esc(f.value ?? '')}" class="${base}">`;
        };
        const html = `
      <div class="bg-white rounded-xl shadow-2xl ${width} max-w-full overflow-hidden border border-slate-100">
        <div class="bg-slate-800 px-6 py-4 flex items-center justify-between text-white relative">
          <h2 class="text-lg font-extrabold tracking-wide mx-auto">${DH.esc(heading)}</h2>
          <button data-close class="absolute right-4 text-slate-400 hover:text-white text-xl font-bold transition-colors cursor-pointer" aria-label="닫기">✕</button>
        </div>
        <form class="p-6 space-y-3.5 max-h-[70vh] overflow-y-auto" data-form>
          ${fields
            .map((f) =>
                f.html
                    ? f.html
                    : `
            <div class="flex ${f.type === 'textarea' ? 'items-start' : 'items-center'} gap-4">
              <label for="fm-${f.name}" class="w-28 font-bold text-xs text-gray-700 shrink-0">${f.required ? '<span class="text-red-700">*</span> ' : ''}${DH.esc(f.label)}</label>
              ${input(f)}
            </div>`,
            )
            .join('')}
        </form>
        <div class="bg-slate-50 px-6 py-3 border-t border-gray-200 flex justify-end gap-2">
          <button data-close class="px-5 py-2 bg-white border border-gray-200 hover:bg-gray-50 text-gray-700 rounded-lg font-semibold text-xs transition-colors cursor-pointer">취소</button>
          <button data-submit class="px-6 py-2 bg-slate-800 text-white rounded-lg text-xs font-medium hover:bg-slate-900 transition-colors shadow-xs cursor-pointer">${DH.esc(submitText)}</button>
        </div>
      </div>`;
        const entry = DH.modal.open(html, {
            overlay: 'fixed inset-0 flex items-center justify-center bg-black/40 backdrop-blur-xs p-4 text-xs',
        });
        fields.forEach((f) => {
            if (f.type === 'select' && f.value !== undefined) {
                const sel = entry.el.querySelector(`[name="${f.name}"]`);
                if (sel) sel.value = f.value ?? '';
            }
        });
        const form = entry.el.querySelector('[data-form]');
        form.addEventListener('submit', (e) => e.preventDefault());
        entry.el.querySelector('[data-submit]').addEventListener('click', async () => {
            const values = {};
            fields
                .filter((f) => f.name)
                .forEach((f) => {
                    const el = form.querySelector(`[name="${f.name}"]`);
                    values[f.name] = el ? el.value.trim() : f.value;
                });
            const missing = fields.find((f) => f.required && !f.readonly && !values[f.name]);
            if (missing) return DH.toast(`${missing.label} 항목은 필수입니다.`, 'error');
            try {
                await onSubmit(values, entry.el);
                DH.modal.close(entry);
            } catch (e) {
                DH.fail(e);
            }
        });
        return entry;
    };
})();
