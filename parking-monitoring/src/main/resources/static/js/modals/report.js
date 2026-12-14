(function () {
    const DH = window.DH;
    const { title, SOURCE_KIND, ROLE, normLabel, scoreText, calcText } = DH.modalParts;

    DH.report = (d) => {
        const e = d.event;
        const w = window.open('', '_blank', 'width=900,height=1000');
        if (!w) return DH.toast('팝업 차단을 해제하세요.', 'error');
        const rows = (list) =>
            list
                .map(
                    (r) =>
                        `<tr>${r.map((c) => `<td class="border border-slate-300 px-2 py-1.5">${DH.esc(c)}</td>`).join('')}</tr>`,
                )
                .join('');
        const head = (list) =>
            `<tr class="bg-slate-100">${list.map((c) => `<th scope="col" class="border border-slate-300 px-2 py-1.5 font-bold">${c}</th>`).join('')}</tr>`;
        w.document
            .write(`<!DOCTYPE html><html lang="ko"><head><meta charset="UTF-8"><title>사건 보고서 #${e.fnlevtNo}</title>
      <link rel="stylesheet" href="/vendor/pretendard/pretendard.css"><link rel="stylesheet" href="/css/app.css"></head>
      <body class="bg-white text-slate-800 text-xs p-10 space-y-6">
        <div class="flex items-end justify-between border-b-2 border-slate-800 pb-3">
          <div><p class="text-[11px] text-slate-500">제주 공영주차장 AI 감시·대응</p><h1 class="text-xl font-extrabold">사건 처리 보고서</h1></div>
          <p class="font-mono text-slate-500">사건번호 #${e.fnlevtNo} · 출력 ${DH.dt(new Date())}</p>
        </div>
        <table class="w-full border-collapse">${rows([
                ['주차장', `${e.pkltNm} ${DH.shortZone(e.zoneNm)}`, '관리번호', e.prkMngId],
                ['상황 유형', e.sttnNm, '위험 단계', `${DH.codeText('RISK_LVL_CD', e.riskLvlCd)}${e.riskScr != null ? ` (${e.riskScr}점)` : ''}`],
                ['발생일시', DH.dt(e.ocrnDt), '처리상태', DH.statusText(e.prcsSttsCd)],
                ['완료일시', DH.dt(e.cmptnDt), '총 처리시간', d.timeline.totalText],
                ['담당자', e.prcrNm || e.prcrId || '-', '현장상황 ID', e.sttnId],
            ])}</table>
        <div><h2 class="font-bold text-sm mb-2">다중분석 결과 요약</h2><p class="leading-relaxed border border-slate-300 p-3">${DH.esc(d.analysis.summary)}</p></div>
        <div><h2 class="font-bold text-sm mb-2">다중분석 판단 근거</h2><table class="w-full border-collapse text-center">${head(['원천', '감지 내용', '이벤트점수', '산정', '반영'])}${rows(d.normEvents.map((n) => [DH.SENSORS[SOURCE_KIND[n.souEvtTypeCd]] || n.souEvtTypeCd, normLabel(n, d.rawEvents), n.evtScr ?? '-', scoreText(n), n.lnkgYn === 'Y' ? ROLE[n.bssRoleCd] || '반영' : '제외']))}</table><p class="mt-2 font-mono">${DH.esc(calcText(d.analysis.latestCalc))}</p></div>
        <div><h2 class="font-bold text-sm mb-2">SOP 수행 결과 ${d.sop ? '- ' + DH.esc(d.sop.sopNm) : ''}</h2><table class="w-full border-collapse">${head(['순번', '항목', '필수', '수행', '수행일시', '메모'])}${rows((d.sop ? d.sop.items : []).map((i) => [i.stepSn, i.artclCn, i.esntlYn === 'Y' ? '필수' : '', i.flfmtYn === 'Y' ? '수행' : '미수행', i.flfmtDt ? DH.dt(i.flfmtDt) : '-', i.flfmtMemo || '']))}</table></div>
        <div><h2 class="font-bold text-sm mb-2">처리 이력</h2><table class="w-full border-collapse">${head(['일시', '변경', '처리자', '메모'])}${rows(d.history.map((h) => [DH.dt(h.prcsDt), `${DH.statusText(h.bfrPrcsSttsCd)} → ${DH.statusText(h.chgPrcsSttsCd)}`, h.prcrNm || h.prcrId, h.prcsMemo || '']))}</table></div>
        <div><h2 class="font-bold text-sm mb-2">조치 결과</h2><table class="w-full border-collapse">${head(['등록일시', '현장 확인 내용', '담당자 메모'])}${rows(d.actionResults.map((a) => [DH.dt(a.regDt), a.onstCnfmCn || '', a.chrgrMemo || '']))}</table></div>
        <script>window.onload = () => setTimeout(() => window.print(), 300);<\/script>
      </body></html>`);
        w.document.close();
    };
})();
