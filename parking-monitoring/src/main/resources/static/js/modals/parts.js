(function () {
    const DH = window.DH;
    const title = (text, extra = '') =>
        `<h3 class="text-xs font-bold text-slate-800 flex items-center gap-1.5"><span class="w-1 h-3.5 bg-indigo-600 rounded-full inline-block"></span>${text}</h3>${extra}`;
    const SOURCE_KIND = { VURIX: 'VIDEO', SOUND: 'SOUND', CO2: 'CO2', EV_CHARGER: 'CHARGER', DEVICE: 'DEVICE' };
    const ROLE = { PRIMARY: '대표', SUPPORT: '보조' };
    const normLabel = (n, raws) => {
        const raw = raws.find((r) => r.evtId === n.evtId);
        if (n.souEvtTypeCd === 'CO2') return `CO2 ${DH.num(n.evtVal)}ppm`;
        const sim = n.simlrtyVal != null ? ` (유사도 ${Math.round(n.simlrtyVal * 100)}%)` : '';
        return (raw ? raw.evtTypeNm || n.evtTypeCd : n.evtTypeCd) + sim;
    };
    const scoreText = (n) => {
        if (n.evtScr == null) return n.prcsSttsCd === 'PENDING_SCORE_RULE' ? '규칙 대기' : '-';
        let t = `${n.bscScr} × ${Number(n.qltyCfc).toFixed(2)}`;
        if (n.iflrtCrctScr) t += ` + 추세 ${n.iflrtCrctScr}`;
        if (n.reptCrctScr) t += ` + 반복 ${n.reptCrctScr}`;
        return t;
    };
    const calcText = (c) =>
        !c
            ? '-'
            : c.resultScr == null
              ? '점수 규칙 대기'
              : `B ${c.baseScr} + X ${c.crossScr} + C ${c.chargeScr} = ${c.sumScr}${c.upperScr != null ? ` (상한 ${c.upperScr})` : ''}${c.lowerScr != null ? ` (하한 ${c.lowerScr})` : ''} → ${c.resultScr}점`;

    DH.modalParts = { title, SOURCE_KIND, ROLE, normLabel, scoreText, calcText };
})();
