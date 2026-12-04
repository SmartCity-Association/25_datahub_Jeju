(function () {
    const DH = window.DH;
    const { title, SOURCE_KIND, ROLE, normLabel, scoreText, calcText } = DH.modalParts;
    const RISK_BOX = {
        '00': 'bg-emerald-50 text-emerald-700 border-emerald-200/80',
        '01': 'bg-blue-50 text-blue-600 border-blue-200/80',
        '02': 'bg-amber-50 text-amber-700 border-amber-200/80',
        '03': 'bg-orange-50 text-orange-700 border-orange-200/80',
        '04': 'bg-rose-50 text-rose-700 border-rose-200/80',
    };
    const isReport = (text) => /119|112/.test(text || '');
    const rawLabel = (r) => (r.sensorKind === 'CO2' ? `CO2 ${DH.num(r.coCncn)}ppm` : r.evtTypeNm || r.evtTypeCd || '-');

    function timeline(d) {
        const items = [];
        d.history.forEach((h) =>
            items.push({
                at: h.prcsDt,
                tab: '처리',
                color: 'bg-indigo-500',
                text: `처리상태 변경 (${DH.statusText(h.bfrPrcsSttsCd)} → ${DH.statusText(h.chgPrcsSttsCd)})${h.prcsMemo ? ' · ' + h.prcsMemo : ''}`,
            }),
        );
        (d.sop ? d.sop.items : [])
            .filter((i) => i.flfmtYn === 'Y' && i.flfmtDt)
            .forEach((i) =>
                items.push({
                    at: i.flfmtDt,
                    tab: isReport(i.artclCn) ? '신고·전파' : 'SOP',
                    color: isReport(i.artclCn) ? 'bg-rose-500' : 'bg-indigo-500',
                    text: `[SOP] ${i.artclCn}${i.flfmtMemo ? ' · ' + i.flfmtMemo : ''}`,
                }),
            );
        (d.actions || []).forEach((a) =>
            items.push({
                at: a.dmndDt,
                tab: '처리',
                color: a.actnSttsCd === 'REQUESTED' ? 'bg-amber-500' : a.actnSttsCd === 'ACKNOWLEDGED' ? 'bg-indigo-500' : 'bg-slate-400',
                text: `대응 요청 ${DH.codeText('ACTN_TYPE_CD', a.actnTypeCd)} · ${DH.codeText('ACTN_STTS_CD', a.actnSttsCd)}${a.idntyDt ? ` (확인 ${DH.dt(a.idntyDt, 'time')})` : ''}${a.actnEndDt ? ` (종료 ${DH.dt(a.actnEndDt, 'time')})` : ''}${a.actnOpnn ? ' · ' + a.actnOpnn : ''}`,
            }),
        );
        d.actionResults.forEach((a) =>
            items.push({
                at: a.regDt,
                tab: 'SOP',
                color: 'bg-emerald-500',
                text: `조치 결과 등록 (${a.onstCnfmCn || a.chrgrMemo || '-'})`,
            }),
        );
        return items.sort((a, b) => new Date(a.at) - new Date(b.at));
    }

    function detailHtml(d, tab) {
        const e = d.event;
        const closed = !(d.nextStatuses || []).length;
        const sop = d.sop;
        const items = sop ? sop.items : [];
        const done = items.filter((i) => i.flfmtYn === 'Y').length;
        const pct = items.length ? Math.round((done / items.length) * 100) : 0;
        const elapsed = DH.elapsed(e.ocrnDt, e.cmptnDt);
        const shot = DH.snapshotOf(d.rawEvents);
        const cctv = shot ? shot.raw : d.rawEvents[0] || {};
        const calc = d.analysis.latestCalc;
        const hist = timeline(d).filter((i) => tab === '전체' || i.tab === tab || (tab === 'SOP' && i.tab === '처리'));
        const analysis =
            d.normEvents
                .map(
                    (n) => `
      <tr class="hover:bg-slate-50/80 transition-colors">
        <td class="py-2 px-2 font-bold bg-slate-50/50 text-slate-700">${DH.esc(DH.SENSOR_SHORT[SOURCE_KIND[n.souEvtTypeCd]] || n.souEvtTypeCd)}</td>
        <td class="py-2 px-2">${DH.esc(normLabel(n, d.rawEvents))}</td>
        <td class="py-2 px-2 font-bold text-slate-900">${n.evtScr ?? '-'}</td>
        <td class="py-2 px-2 font-mono text-slate-500">${DH.esc(scoreText(n))}</td>
        <td class="py-2 px-2 ${n.lnkgYn === 'Y' ? 'text-emerald-700 font-bold' : 'text-slate-500'}" title="${DH.esc(n.exclRsn || '')}">${n.lnkgYn === 'Y' ? ROLE[n.bssRoleCd] || '반영' : '제외'}</td>
      </tr>`,
                )
                .join('') +
            (d.chargerRefs || [])
                .map(
                    (c) => `
      <tr class="hover:bg-slate-50/80 transition-colors">
        <td class="py-2 px-2 font-bold bg-slate-50/50 text-slate-700">EV 충전기 ${DH.esc(c.chgrMngNo)}</td>
        <td class="py-2 px-2">${DH.code('CHGR_STTS_CD', c.chgrSttsCd)}</td>
        <td class="py-2 px-2 font-bold text-slate-900">-</td>
        <td class="py-2 px-2 font-mono text-slate-500">-</td>
        <td class="py-2 px-2 text-slate-600 font-bold">참고</td>
      </tr>`,
                )
                .join('');
        const field = (
            label,
            value,
            cls = 'bg-slate-50 text-slate-800 font-bold text-center truncate border-slate-200/70',
        ) =>
            `<div class="flex items-center gap-2"><span class="w-16 font-semibold text-slate-600 shrink-0">${label}</span><span class="flex-1 px-2.5 py-1.5 rounded-lg border ${cls}">${value}</span></div>`;
        return `
      <div class="bg-white rounded-2xl shadow-2xl w-full max-w-5xl overflow-hidden border border-slate-200/80 flex flex-col max-h-[92vh]">
        <div class="bg-gradient-to-r from-slate-900 via-indigo-950 to-slate-900 px-6 py-4 flex items-center justify-between text-white relative shrink-0 border-b border-indigo-900/50">
          <h2 class="text-base font-bold tracking-wide mx-auto flex items-center gap-2 text-slate-100">
            <span class="w-2 h-2 rounded-full bg-indigo-400 animate-pulse"></span>이벤트 상세보기
            <span class="text-xs font-mono text-indigo-300 font-normal">#${e.fnlevtNo}</span>
          </h2>
          <button data-close class="absolute right-5 text-slate-400 hover:text-white text-base font-bold transition-colors cursor-pointer w-7 h-7 rounded-lg flex items-center justify-center hover:bg-white/10" aria-label="닫기">✕</button>
        </div>
        <div class="p-6 overflow-y-auto grid grid-cols-1 lg:grid-cols-12 gap-6 bg-slate-50/60">
          <div class="lg:col-span-6 space-y-4">
            <div class="bg-white p-4 rounded-xl border border-slate-200/80 shadow-xs">
              <div class="mb-3">${title('이벤트 정보')}</div>
              <div class="grid grid-cols-2 gap-2.5 text-xs">
                ${field('주차장', DH.esc(`${DH.shortLot(e.pkltNm)} ${DH.shortZone(e.zoneNm)}`))}
                ${field('상황유형', DH.esc(e.sttnNm))}
                ${field('위험단계', `${DH.code('RISK_LVL_CD', e.riskLvlCd)}${e.riskScr != null ? ` · ${e.riskScr}점` : ''}`, `font-extrabold text-center ${RISK_BOX[e.riskLvlCd]}`)}
                ${field(closed ? '처리시간' : '경과시간', `<span ${closed ? '' : `data-elapsed="${e.ocrnDt}"`}>${DH.hms(elapsed)}</span>`, `bg-slate-50 font-extrabold text-center font-mono border-slate-200/70 ${closed ? 'text-slate-700' : 'text-rose-700'}`)}
                <div class="flex items-center gap-2 col-span-2"><span class="w-16 font-semibold text-slate-600 shrink-0">발생일시</span>
                  <span class="px-2.5 py-1.5 bg-slate-50 text-slate-700 rounded-lg font-mono font-medium border border-slate-200/70 text-xs">${DH.dt(e.ocrnDt)}</span></div>
                <div class="flex items-center gap-2 col-span-2"><span class="w-16 font-semibold text-slate-600 shrink-0">처리상태</span>
                  <div class="flex items-center gap-2 flex-1">
                    <select data-status class="px-2.5 py-1.5 border border-slate-200 rounded-lg bg-white text-slate-800 font-bold focus:outline-none focus:border-indigo-500 cursor-pointer text-xs flex-1 shadow-2xs" ${closed ? 'disabled' : ''}>
                      <option value="">${DH.status(e.prcsSttsCd)} (현재)</option>
                      ${(d.nextStatuses || []).map((c) => `<option value="${c}">${DH.status(c)}</option>`).join('')}
                    </select>
                    <button data-status-save class="px-3 py-1.5 bg-slate-800 hover:bg-slate-900 text-white rounded-lg font-semibold cursor-pointer transition-colors text-[11px] shadow-2xs disabled:opacity-40 disabled:cursor-not-allowed" ${closed ? 'disabled' : ''}>상태변경</button>
                  </div></div>
                <div class="flex items-center gap-2 col-span-2"><span class="w-16 font-semibold text-slate-600 shrink-0">담당자</span>
                  <div class="flex items-center gap-2 flex-1">
                    <span class="px-2.5 py-1.5 border border-slate-200 rounded-lg bg-white text-slate-800 font-bold text-xs flex-1">${DH.esc(e.prcrNm || e.prcrId || '미지정')}</span>
                    <button class="px-3 py-1.5 bg-slate-800 text-white rounded-lg font-semibold text-[11px] shadow-2xs opacity-40 cursor-not-allowed" disabled title="SSO 연동 후 제공">지정</button>
                  </div></div>
              </div>
              ${d.remainingEssential ? `<p class="text-[10px] text-rose-700 mt-2.5">필수 SOP ${d.remainingEssential}건 미수행</p>` : ''}
            </div>
            <div class="bg-gradient-to-r from-indigo-50/60 to-slate-50 p-4 rounded-xl border border-indigo-100 shadow-xs">
              <div class="mb-1.5">${title('다중분석 결과 요약')}</div>
              <p class="text-[11px] text-slate-700 leading-relaxed font-medium">${DH.esc(d.analysis.summary)}</p>
            </div>
            <div>
              <div class="mb-2">${title('다중분석 판단 근거')}</div>
              <div class="border border-slate-200/80 rounded-xl overflow-hidden bg-white shadow-xs">
                <table class="w-full text-center border-collapse text-[11px]">
                  <thead><tr class="bg-slate-100/80 text-slate-700 font-bold border-b border-slate-200/80">
                    <th scope="col" class="py-2 px-2 border-r border-slate-200/60">원천</th><th scope="col" class="py-2 px-2 border-r border-slate-200/60">감지 내용</th>
                    <th scope="col" class="py-2 px-2 border-r border-slate-200/60">이벤트점수</th><th scope="col" class="py-2 px-2 border-r border-slate-200/60">산정</th><th scope="col" class="py-2 px-2">반영</th>
                  </tr></thead>
                  <tbody class="divide-y divide-slate-100 text-slate-800">${analysis}</tbody>
                </table>
                <div class="px-3 py-2 border-t border-slate-200/80 bg-slate-50/60 text-[11px] text-slate-600 flex items-center justify-between gap-2">
                  <span class="font-mono font-semibold text-slate-800">${DH.esc(calcText(calc))}</span>
                  <span class="text-slate-500 font-mono">${DH.esc(calc ? calc.rulVerId : '')} · 산정 ${d.analysis.calcHistory.length}회</span>
                </div>
              </div>
            </div>
            <div class="bg-white p-4 rounded-xl border border-slate-200/80 shadow-xs">
              <div class="flex justify-between items-center mb-2.5">${title('SOP 진행 현황')}
                <span class="font-bold text-indigo-600 text-xs bg-indigo-50 px-2 py-0.5 rounded-full border border-indigo-100">${done} / ${items.length} 완료</span></div>
              <p class="text-[11px] text-slate-500 mb-2">${sop ? DH.esc(sop.sopNm) : '매핑된 SOP가 없습니다.'}</p>
              <div class="w-full bg-slate-100 rounded-full h-2 mb-3.5 overflow-hidden border border-slate-200/60">
                <div class="bg-gradient-to-r from-indigo-500 to-indigo-600 h-2 rounded-full transition-all duration-300" style="width:${pct}%"></div>
              </div>
              <div class="space-y-2">${items
            .map(
                (i) => `
                <div class="flex items-center gap-2.5 text-[11px]">
                  <input type="checkbox" ${i.flfmtYn === 'Y' ? 'checked' : ''} readonly class="rounded pointer-events-none accent-indigo-600">
                  <span class="${i.flfmtYn === 'Y' ? 'text-slate-800 font-semibold' : 'text-slate-500'}">${DH.esc(i.artclCn)}${i.esntlYn === 'Y' ? ' <span class="text-rose-700 text-[10px] font-bold">필수</span>' : ''}</span>
                </div>`,
            )
            .join('')}</div>
            </div>
          </div>
          <div class="lg:col-span-6 space-y-4">
            <div>
              <div class="mb-2">${title('스냅샷 확인')}</div>
              <div data-snapshot-box class="bg-slate-900 rounded-xl text-white aspect-video relative overflow-hidden shadow-xs border border-slate-800">
                ${shot ? `<a href="${shot.src}" target="_blank" rel="noopener" title="원본 크기로 보기" class="invisible absolute inset-0"><img data-snapshot src="${shot.src}" alt="이벤트 스냅샷" class="w-full h-full object-contain"></a>` : ''}
                <div class="absolute left-3 bottom-3 text-[11px] font-mono text-slate-200 bg-slate-950/70 px-2.5 py-1 rounded-md border border-slate-800">발생 시점 ${DH.dt(shot ? cctv.ocrnDt : e.ocrnDt, 'time')} · ${DH.esc(cctv.dvcNm || '-')}</div>
                <div data-snapshot-msg class="absolute inset-0 flex items-center justify-center text-xs text-slate-400">${shot ? '스냅샷 불러오는 중' : '스냅샷 없음'}</div>
              </div>
            </div>
            <div>
              <div class="mb-2">${title('원천 이벤트 목록')}</div>
              <div class="border border-slate-200/80 rounded-xl overflow-hidden bg-white shadow-xs">
                <table class="w-full text-center border-collapse text-[11px]">
                  <thead><tr class="bg-slate-100/80 text-slate-700 font-bold border-b border-slate-200/80">
                    <th scope="col" class="py-2 px-2 border-r border-slate-200/60">이벤트 구분</th><th scope="col" class="py-2 px-2 border-r border-slate-200/60">원천 이벤트</th>
                    <th scope="col" class="py-2 px-2 border-r border-slate-200/60">발생일시</th><th scope="col" class="py-2 px-2">수신일시</th>
                  </tr></thead>
                  <tbody class="divide-y divide-slate-100 text-slate-800">${d.rawEvents
            .map(
                (r) => `
                    <tr class="hover:bg-slate-50/80 transition-colors">
                      <td class="py-2 px-2 font-bold bg-slate-50/50 text-slate-700">${DH.esc(DH.SENSOR_SHORT[r.sensorKind] || r.sensorKind)}</td>
                      <td class="py-2 px-2">${DH.esc(rawLabel(r))}</td>
                      <td class="py-2 px-2 font-mono text-slate-600">${DH.dt(r.ocrnDt)}</td>
                      <td class="py-2 px-2 font-mono text-slate-600">${DH.dt(r.rcptnDt)}</td>
                    </tr>`,
            )
            .join('')}</tbody>
                </table>
              </div>
            </div>
            <div class="bg-white p-4 rounded-xl border border-slate-200/80 shadow-xs">
              <div class="flex justify-between items-center mb-3">${title('대응 이력')}
                <div class="flex items-center gap-1 bg-slate-100/80 p-0.5 rounded-lg border border-slate-200/60 text-[11px]">
                  ${['전체', '신고·전파', 'SOP'].map((t) => `<button type="button" data-tab="${t}" class="px-2.5 py-1 rounded-md transition-all cursor-pointer font-semibold ${tab === t ? 'bg-white text-indigo-700 shadow-2xs font-bold' : 'text-slate-600 hover:text-slate-800'}">${t}</button>`).join('')}
                </div></div>
              <div class="bg-slate-50/60 p-3.5 rounded-xl border border-slate-200/60 space-y-3 max-h-40 overflow-y-auto">
                ${
            hist.length
                ? hist
                    .map(
                        (i) => `
                  <div class="flex items-center gap-3 text-[11px] relative">
                    <span class="font-mono font-semibold text-slate-500 w-12 shrink-0">${DH.dt(i.at, 'time')}</span>
                    <span class="w-2 h-2 rounded-full shrink-0 ${i.color}"></span>
                    <span class="text-slate-700 font-medium truncate" title="${DH.esc(i.text)}">${DH.esc(i.text)}</span>
                  </div>`,
                    )
                    .join('')
                : '<div class="text-center text-slate-500 text-[11px] py-2">대응 이력이 없습니다.</div>'
        }
              </div>
            </div>
          </div>
        </div>
        <div class="bg-slate-50 px-6 py-3.5 border-t border-slate-200/80 flex items-center justify-center gap-2.5 shrink-0">
          <button data-sop class="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white font-bold rounded-lg shadow-2xs transition-colors cursor-pointer text-xs flex items-center gap-1.5 disabled:opacity-40 disabled:cursor-not-allowed" ${sop ? '' : 'disabled'}>SOP 체크리스트 수행</button>
          <button data-report-call class="px-4 py-2 bg-slate-800 hover:bg-slate-900 text-white font-bold rounded-lg shadow-2xs transition-colors cursor-pointer text-xs disabled:opacity-40 disabled:cursor-not-allowed" ${closed ? 'disabled' : ''}>119/112 신고·전파</button>
          <button data-report class="px-4 py-2 bg-white hover:bg-slate-100 text-slate-700 font-bold border border-slate-200 rounded-lg shadow-2xs transition-colors cursor-pointer text-xs" title="보고서 생성 (새 창 열림)">보고서 생성<span class="sr-only"> (새 창 열림)</span></button>
          <button data-false class="px-4 py-2 bg-amber-700 hover:bg-amber-800 text-white font-bold rounded-lg shadow-2xs transition-colors cursor-pointer text-xs disabled:opacity-40 disabled:cursor-not-allowed" ${closed ? 'disabled' : ''}>오탐 처리</button>
          <button data-close class="px-4 py-2 bg-slate-200 hover:bg-slate-300 text-slate-700 font-bold rounded-lg shadow-2xs transition-colors cursor-pointer text-xs">닫기</button>
        </div>
      </div>`;
    }

    async function changeStatus(fnlevtNo, prcsSttsCd, prcsMemo) {
        await DH.post('/api/incident/statusUpdate', { fnlevtNo, prcsSttsCd, prcsMemo });
        DH.toast(`처리상태 변경: ${DH.statusText(prcsSttsCd)}`);
        DH.changed();
    }

    DH.eventDetail = {
        async open(fnlevtNo) {
            let tab = '전체';
            let entry = null;
            let ticker = null;
            const load = async () => (await DH.get('/api/incident/view', { fnlevtNo })).data;
            const render = (d) => {
                const html = detailHtml(d, tab);
                entry = entry ? DH.modal.replace(entry, html) : DH.modal.open(html, { onClose: () => clearInterval(ticker) });
                const el = entry.el;
                DH.loadSnapshots(el);
                clearInterval(ticker);
                ticker = setInterval(
                    () =>
                        el
                            .querySelectorAll('[data-elapsed]')
                            .forEach((s) => (s.textContent = DH.hms(DH.elapsed(s.dataset.elapsed)))),
                    1000,
                );
                el.querySelectorAll('[data-tab]').forEach((b) =>
                    b.addEventListener('click', () => {
                        tab = b.dataset.tab;
                        render(d);
                    }),
                );
                el.querySelector('[data-status-save]').addEventListener('click', async () => {
                    const to = el.querySelector('[data-status]').value;
                    if (!to) return DH.toast('변경할 처리상태를 선택하세요.', 'error');
                    if (
                        to === '04' &&
                        !(await DH.confirm({
                            title: '오탐 처리',
                            message: '해당 이벤트를 오탐으로 처리하시겠습니까?',
                            okText: '오탐 처리',
                            tone: 'amber',
                        }))
                    )
                        return;
                    try {
                        await changeStatus(fnlevtNo, to, null);
                        render(await load());
                    } catch (err) {
                        DH.fail(err);
                    }
                });
                el.querySelector('[data-false]').addEventListener('click', async () => {
                    if (
                        !(await DH.confirm({
                            title: '오탐 처리',
                            message: '해당 이벤트를 오탐으로 처리하시겠습니까?',
                            okText: '오탐 처리',
                            tone: 'amber',
                        }))
                    )
                        return;
                    try {
                        await changeStatus(fnlevtNo, '04', '관제 확인 결과 오탐');
                        render(await load());
                    } catch (err) {
                        DH.fail(err);
                    }
                });
                el.querySelector('[data-sop]').addEventListener('click', () =>
                    DH.sopChecklist.open(fnlevtNo, async () => render(await load())),
                );
                el.querySelector('[data-report]').addEventListener('click', () => DH.report(d));
                el.querySelector('[data-report-call]').addEventListener('click', async () => {
                    const targets = (d.sop ? d.sop.items : []).filter((i) => isReport(i.artclCn) && i.flfmtYn !== 'Y');
                    if (!targets.length) return DH.toast('미수행 신고·전파 항목 없음');
                    if (
                        !(await DH.confirm({
                            title: '119/112 신고·전파',
                            message: `${targets.map((t) => t.artclCn).join(', ')} 수행을 기록하시겠습니까?`,
                            okText: '수행 기록',
                            tone: 'blue',
                        }))
                    )
                        return;
                    try {
                        for (const t of targets)
                            await DH.post('/api/sopFulfill/save', {
                                fnlevtNo,
                                chklstNo: t.chklstNo,
                                flfmtYn: 'Y',
                                flfmtMemo: '관제 화면 신고·전파 기록',
                            });
                        DH.toast('신고·전파 기록 완료');
                        DH.changed();
                        render(await load());
                    } catch (err) {
                        DH.fail(err);
                    }
                });
            };
            try {
                render(await load());
            } catch (e) {
                DH.fail(e);
            }
        },
    };
})();
