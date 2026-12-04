(function () {
    const DH = window.DH;
    const { title, SOURCE_KIND, ROLE, scoreText, calcText } = DH.modalParts;

    DH.situationDetail = {
        async open(sttnId) {
            let d;
            try {
                d = (await DH.get('/api/situation/view', { sttnId })).data;
            } catch (e) {
                return DH.fail(e);
            }
            const st = d.situation;
            const field = (label, value) =>
                `<div><p class="text-[10px] text-slate-500 font-medium">${label}</p><div class="mt-0.5 font-bold text-slate-800 text-xs">${value}</div></div>`;
            const th = (cols) =>
                `<thead><tr class="bg-slate-100/80 text-slate-700 font-bold border-b border-slate-200/80">${cols.map((c) => `<th scope="col" class="py-2 px-2">${c}</th>`).join('')}</tr></thead>`;
            const events = d.events
                .map(
                    (n) => `
          <tr class="hover:bg-slate-50/80">
            <td class="py-2 px-2 font-bold text-slate-700">${DH.esc(DH.SENSOR_SHORT[SOURCE_KIND[n.souEvtTypeCd]] || n.souEvtTypeCd)} ${DH.esc(n.dvcNm || n.dvcMngNo || n.chgrMngNo || '')}</td>
            <td class="py-2 px-2">${DH.esc(n.evtTypeCd)}${n.simlrtyVal != null ? ` (${Math.round(n.simlrtyVal * 100)}%)` : ''}${n.evtVal != null ? ` ${DH.num(n.evtVal)}ppm` : ''}</td>
            <td class="py-2 px-2 font-mono text-slate-500">${DH.dt(n.evtOcrnDt, 'time')}</td>
            <td class="py-2 px-2 font-bold">${n.evtScr ?? '-'}</td>
            <td class="py-2 px-2 font-mono text-slate-500">${DH.esc(scoreText(n))}</td>
            <td class="py-2 px-2 ${n.lnkgYn === 'Y' ? 'text-emerald-700 font-bold' : 'text-slate-500'}" title="${DH.esc(n.exclRsn || '')}">${n.lnkgYn === 'Y' ? ROLE[n.bssRoleCd] || '반영' : '제외'}</td>
          </tr>`,
                )
                .join('');
            const calcs = d.calcHistory
                .map(
                    (c) => `
          <tr class="hover:bg-slate-50/80">
            <td class="py-2 px-2 font-mono text-slate-500">${DH.dt(c.calcDt, 'time')}</td>
            <td class="py-2 px-2 font-mono">${DH.esc(calcText(c))}</td>
            <td class="py-2 px-2">${c.riskGrdCd ? DH.risk(c.riskGrdCd, 'sm') : '<span class="text-slate-500">대기</span>'}</td>
            <td class="py-2 px-2 text-left text-slate-600">${DH.esc(c.calcRsn || '-')}</td>
          </tr>`,
                )
                .join('');
            const actions = d.actions
                .map(
                    (a) => `
          <div class="flex items-center gap-3 text-[11px]">
            <span class="font-mono text-slate-500 w-14 shrink-0">${DH.dt(a.dmndDt, 'time')}</span>
            <span class="font-semibold text-slate-700">${DH.code('ACTN_TYPE_CD', a.actnTypeCd)}</span>
            <span class="px-2 py-0.5 rounded-full border border-slate-200 bg-slate-50 text-[10px] font-bold">${DH.code('ACTN_STTS_CD', a.actnSttsCd)}</span>
            <span class="text-slate-500 truncate">${a.idntyDt ? `확인 ${DH.dt(a.idntyDt, 'time')}` : ''}${a.endDt ? ` · 종료 ${DH.dt(a.endDt, 'time')}` : ''}${a.actnOpnn ? ` · ${DH.esc(a.actnOpnn)}` : ''}</span>
          </div>`,
                )
                .join('');
            const html = `
      <div class="bg-white rounded-2xl shadow-2xl w-full max-w-4xl overflow-hidden border border-slate-200/80 flex flex-col max-h-[90vh]">
        <div class="bg-gradient-to-r from-slate-900 via-indigo-950 to-slate-900 px-6 py-4 flex items-center justify-between text-white relative shrink-0">
          <h2 class="text-base font-bold tracking-wide mx-auto">현장상황 상세 <span class="text-xs font-mono text-indigo-300 font-normal">${DH.esc(st.sttnId)}</span></h2>
          <button data-close class="absolute right-5 text-slate-400 hover:text-white text-base font-bold cursor-pointer w-7 h-7 rounded-lg flex items-center justify-center hover:bg-white/10" aria-label="닫기">✕</button>
        </div>
        <div class="p-6 overflow-y-auto space-y-5 bg-slate-50/60">
          <div class="bg-white p-4 rounded-xl border border-slate-200/80 grid grid-cols-2 md:grid-cols-4 gap-4">
            ${field('주차장 · 구역', `${DH.esc(DH.shortLot(st.pkltNm))} ${DH.esc(DH.shortZone(st.zoneNm))}`)}
            ${field('상황 유형', DH.esc(st.sttnNm))}
            ${field('위험도', st.nowRiskGrdCd ? `${DH.risk(st.nowRiskGrdCd, 'sm')} ${st.nowRiskScr}점` : '점수 대기')}
            ${field('상황상태', DH.esc(DH.STTN_STTS[st.sttnSttsCd] || st.sttnSttsCd))}
            ${field('최초 발생', `<span class="font-mono">${DH.dt(st.frstOcrnDt)}</span>`)}
            ${field('최근 갱신', `<span class="font-mono">${DH.dt(st.lastMdfcnDt)}</span>`)}
            ${field('종료', `<span class="font-mono">${DH.dt(st.endDt)}</span>`)}
            ${field('적용 규칙', DH.esc(st.rulVerId))}
          </div>
          <div>
            <div class="mb-2">${title('연결 이벤트')}</div>
            <div class="border border-slate-200/80 rounded-xl overflow-hidden bg-white">
              <table class="w-full text-center border-collapse text-[11px]">${th(['원천', '감지 내용', '발생', '점수', '산정', '반영'])}<tbody class="divide-y divide-slate-100">${events}</tbody></table>
            </div>
          </div>
          <div>
            <div class="mb-2">${title('위험도 산정 이력')}</div>
            <div class="border border-slate-200/80 rounded-xl overflow-hidden bg-white">
              <table class="w-full text-center border-collapse text-[11px]">${th(['산정', '계산', '등급', '근거'])}<tbody class="divide-y divide-slate-100">${calcs}</tbody></table>
            </div>
          </div>
          <div class="bg-white p-4 rounded-xl border border-slate-200/80 space-y-2">
            <div class="mb-1">${title('대응 이력')}</div>
            ${actions || '<p class="text-[11px] text-slate-500">대응 요청 이력이 없습니다.</p>'}
          </div>
        </div>
        <div class="bg-slate-50 px-6 py-3 border-t border-slate-200/80 flex items-center justify-center gap-2.5 shrink-0">
          ${st.fnlevtNo ? `<button data-evt="${st.fnlevtNo}" class="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white font-bold rounded-lg text-xs cursor-pointer">관제 이벤트 #${st.fnlevtNo} 상세보기</button>` : ''}
          <button data-close class="px-4 py-2 bg-slate-200 hover:bg-slate-300 text-slate-700 font-bold rounded-lg text-xs cursor-pointer">닫기</button>
        </div>
      </div>`;
            const entry = DH.modal.open(html, {
                overlay: 'fixed inset-0 flex items-center justify-center bg-black/40 backdrop-blur-xs p-4 text-xs',
            });
            const evt = entry.el.querySelector('[data-evt]');
            if (evt) evt.addEventListener('click', () => DH.eventDetail.open(Number(evt.dataset.evt)));
        },
    };
})();
