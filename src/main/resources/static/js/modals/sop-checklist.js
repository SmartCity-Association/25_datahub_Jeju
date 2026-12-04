(function () {
    const DH = window.DH;

    DH.sopChecklist = {
        async open(fnlevtNo, onChange) {
            const expanded = new Set();
            let entry = null;
            const render = async () => {
                let sop, detail;
                try {
                    [sop, detail] = await Promise.all([
                        DH.get('/api/sopCheck/list', { fnlevtNo }).then((r) => r.data),
                        DH.get('/api/incident/view', { fnlevtNo }).then((r) => r.data),
                    ]);
                } catch (e) {
                    return DH.fail(e);
                }
                const closed = !(detail.nextStatuses || []).length;
                const items = sop ? sop.items : [];
                if (!expanded.size) {
                    const first = items.find((i) => i.flfmtYn !== 'Y');
                    if (first) expanded.add(first.chklstNo);
                }
                const html = `
          <div class="bg-white rounded-xl shadow-2xl w-[460px] overflow-hidden border border-slate-100">
            <div class="bg-slate-800 px-6 py-4 flex items-center justify-between text-white relative">
              <h2 class="text-xl font-extrabold tracking-wide mx-auto">SOP 체크리스트</h2>
              <button data-close class="absolute right-4 text-slate-400 hover:text-white text-xl font-bold transition-colors cursor-pointer" aria-label="닫기">✕</button>
            </div>
            <div class="px-5 pt-4 text-[11px] text-slate-500 flex items-center justify-between">
              <span class="font-bold text-slate-700">${sop ? DH.esc(sop.sopNm) : '매핑된 SOP 없음'}</span>
              <span>#${detail.event.fnlevtNo} · ${DH.esc(DH.shortLot(detail.event.pkltNm))} ${DH.esc(DH.shortZone(detail.event.zoneNm))}</span>
            </div>
            ${closed ? '<p class="px-5 pt-2 text-[11px] text-rose-700">종결된 이벤트는 수행 결과를 변경할 수 없습니다.</p>' : ''}
            <div class="p-5 space-y-3 bg-white max-h-[60vh] overflow-y-auto">
              ${
                    items
                        .map(
                            (i) => `
                <div class="space-y-2">
                  <div class="flex items-center gap-3">
                    <button type="button" data-check="${i.chklstNo}" class="flex items-center justify-center w-5 h-5 text-slate-700 hover:text-slate-900 focus:outline-none focus-visible:ring-2 focus-visible:ring-blue-500 rounded transition-colors cursor-pointer disabled:cursor-not-allowed" ${closed ? 'disabled' : ''}>
                      ${
                                i.flfmtYn === 'Y'
                                    ? '<svg class="w-5 h-5 text-slate-800" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z"/></svg>'
                                    : '<div class="w-4 h-4 border-2 border-slate-400 rounded-sm"></div>'
                            }
                    </button>
                    <button type="button" data-expand="${i.chklstNo}" class="flex-1 flex items-center justify-between bg-slate-100 hover:bg-slate-200 text-slate-800 font-bold text-sm px-4 py-2.5 rounded-md transition-colors cursor-pointer">
                      <span class="mx-auto pl-3 text-left">${i.esntlYn === 'Y' ? '<span class="text-rose-700">*</span> ' : ''}${DH.esc(i.artclCn)}</span>
                      <span class="text-xs text-slate-600 font-black">${expanded.has(i.chklstNo) ? '▲' : '▼'}</span>
                    </button>
                  </div>
                  ${
                                expanded.has(i.chklstNo)
                                    ? `
                  <div class="pl-8 pr-1 pt-1 pb-1 space-y-1">
                    <div class="flex gap-2">
                      <textarea data-memo="${i.chklstNo}" placeholder="조치결과 작성" class="flex-1 border-2 border-slate-700 rounded-xl p-3 text-xs text-slate-800 placeholder-slate-500 focus:outline-none resize-none h-20" ${closed ? 'disabled' : ''}>${DH.esc(i.flfmtMemo || '')}</textarea>
                      <button type="button" data-save="${i.chklstNo}" class="w-16 bg-slate-800 hover:bg-slate-900 text-white font-bold text-sm rounded-xl flex items-center justify-center shadow-xs transition-colors cursor-pointer disabled:opacity-40" ${closed ? 'disabled' : ''}>저장</button>
                    </div>
                    ${i.flfmtDt ? `<p class="text-[10px] text-slate-500 font-mono">${DH.dt(i.flfmtDt)} · ${DH.esc(i.prfmrNm || i.prfmrId)} · ${i.flfmtYn === 'Y' ? '수행' : '수행 취소'}</p>` : ''}
                  </div>`
                                    : ''
                            }
                </div>`,
                        )
                        .join('') || '<p class="text-center text-slate-500 py-6">체크리스트가 없습니다.</p>'
                }
            </div>
            <div class="px-5 pb-5 space-y-2">
              <p class="text-xs font-bold text-slate-700">현장 확인 내용</p>
              <div class="flex gap-2">
                <textarea data-onst placeholder="현장 확인 내용 · 담당자 메모" class="flex-1 border border-slate-300 rounded-xl p-3 text-xs text-slate-800 placeholder-slate-500 focus:outline-none focus:border-slate-700 resize-none h-16" ${closed ? 'disabled' : ''}></textarea>
                <button type="button" data-result class="w-16 bg-slate-800 hover:bg-slate-900 text-white font-bold text-sm rounded-xl flex items-center justify-center shadow-xs transition-colors cursor-pointer disabled:opacity-40" ${closed ? 'disabled' : ''}>등록</button>
              </div>
              ${detail.actionResults.length ? `<p class="text-[10px] text-slate-500">등록된 조치 결과 ${detail.actionResults.length}건 · 최근: ${DH.esc(detail.actionResults[detail.actionResults.length - 1].onstCnfmCn || '-')}</p>` : ''}
            </div>
          </div>`;
                entry = entry
                    ? DH.modal.replace(entry, html)
                    : DH.modal.open(html, {
                        overlay: 'fixed inset-0 flex items-center justify-center bg-black/40 backdrop-blur-xs p-4 text-xs',
                        onClose: () => onChange && onChange(),
                    });
                const el = entry.el;
                const fulfill = async (no, yn) => {
                    const memo = el.querySelector(`[data-memo="${no}"]`);
                    try {
                        await DH.post('/api/sopFulfill/save', {
                            fnlevtNo,
                            chklstNo: no,
                            flfmtYn: yn,
                            flfmtMemo: memo ? memo.value || null : null,
                        });
                        DH.changed();
                        render();
                        return true;
                    } catch (e) {
                        DH.fail(e);
                        return false;
                    }
                };
                el.querySelectorAll('[data-check]').forEach((b) =>
                    b.addEventListener('click', () => {
                        const item = items.find((i) => i.chklstNo === Number(b.dataset.check));
                        fulfill(item.chklstNo, item.flfmtYn === 'Y' ? 'N' : 'Y');
                    }),
                );
                el.querySelectorAll('[data-expand]').forEach((b) =>
                    b.addEventListener('click', () => {
                        const no = Number(b.dataset.expand);
                        expanded.has(no) ? expanded.delete(no) : expanded.add(no);
                        render();
                    }),
                );
                el.querySelectorAll('[data-save]').forEach((b) =>
                    b.addEventListener('click', async () => {
                        if (await fulfill(Number(b.dataset.save), 'Y')) {
                            DH.toast('조치결과를 저장했습니다.');
                        }
                    }),
                );
                el.querySelector('[data-result]').addEventListener('click', async () => {
                    const text = el.querySelector('[data-onst]').value.trim();
                    if (!text) return DH.toast('현장 확인 내용을 입력하세요.', 'error');
                    try {
                        await DH.post('/api/actnRslt/save', { fnlevtNo, onstCnfmCn: text, actnCmptnYn: 'Y' });
                        DH.toast('조치 결과를 등록했습니다.');
                        DH.changed();
                        render();
                    } catch (e) {
                        DH.fail(e);
                    }
                });
            };
            render();
        },
    };
})();
