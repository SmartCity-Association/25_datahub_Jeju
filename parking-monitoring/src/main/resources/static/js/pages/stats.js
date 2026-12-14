DH.ready(async () => {
  const $ = (id) => document.getElementById(id);
  const GROUPS = [
    { name: '화재·열폭주', color: '#EF4444', text: '#0F172A', codes: ['01', '02'] },
    { name: '충돌·인명', color: '#FACC15', text: '#0F172A', codes: ['03', '04'] },
    { name: '보안·환기', color: '#3B82F6', text: '#0F172A', codes: ['05', '06'] },
    { name: '충전기·감시 이상', color: '#2DD4BF', text: '#0F172A', codes: ['07', '08', '09'] },
    { name: '기타', color: '#7C3AED', text: '#FFFFFF', codes: ['10'] },
  ];
  const lots = (await DH.get('/api/parking/list')).data;
  $('f-lot').innerHTML =
    '<option value="">전체</option>' +
    lots.map((l) => `<option value="${l.prkMngId}">${DH.esc(l.pkltNm)}</option>`).join('');
  $('c-daily-legend').innerHTML = DH.riskLegend(true);

  function period(days) {
    $('f-to').value = DH.ymd();
    $('f-from').value = DH.ymd(DH.addDays(-days));
  }
  const rate = (a, b) => (b > 0 ? Math.round((a * 1000) / b) / 10 : null);

  async function search() {
    if (!DH.checkRange($('f-from'), $('f-to'))) return;
    try {
      const d = (
        await DH.get('/api/incident/statistics', {
          fromYmd: $('f-from').value,
          toYmd: $('f-to').value,
          prkMngId: $('f-lot').value,
        })
      ).data;
      const s = d.summary;
      $('k-total').textContent = DH.num(s.totalCnt);
      $('k-total-sub').innerHTML = `경계·심각 ${DH.num(s.highCnt)}건<br>미처리 ${DH.num(s.openCnt)}건`;
      $('k-done').textContent = s.completionRate ?? '-';
      $('k-done-sub').innerHTML =
        `오탐률 ${s.falseAlarmRate ?? '-'}%<br>완료 ${DH.num(s.doneCnt)} · 오탐 ${DH.num(s.falseCnt)}`;
      const avgTotal = DH.min(s.avgTotalSec);
      $('k-time').textContent = avgTotal ?? '-';
      $('k-time-sub').innerHTML =
        avgTotal === null
          ? `조치 완료된 Incident가 없어<br>평균 처리시간을 산정할 수 없습니다`
          : `탐지→확인 ${DH.min(s.avgConfirmSec) ?? '-'}분<br>확인→조치 ${DH.min(s.avgActionSec) ?? '-'}분`;
      $('criteria').textContent = `${d.criteria} · ${d.fromYmd} ~ ${d.toYmd}`;

      const days = [];
      for (let t = new Date(d.fromYmd); t <= new Date(d.toYmd); t.setDate(t.getDate() + 1)) days.push(DH.ymd(t));
      DH.stackedBars(
        $('c-daily'),
        DH.pivotRisk(d.daily, 'ymd', days, (k) => k.slice(5).replace('-', '.')),
      );

      const byType = Object.fromEntries(d.bySituation.map((r) => [r.code, Number(r.cnt)]));
      const items = GROUPS.map((g) => ({ ...g, value: g.codes.reduce((a, c) => a + (byType[c] || 0), 0) }));
      const total = items.reduce((a, i) => a + i.value, 0);
      DH.donut($('c-type'), items);
      $('c-type-total').textContent = DH.num(total);
      $('c-type-legend').innerHTML = items
        .map(
          (i) => `
        <div class="flex items-center justify-between text-xs" title="${i.codes.map((c) => `${DH.code('STTN_CD', c)} ${byType[c] || 0}건`).join(', ')}">
          <div class="flex items-center gap-2"><span class="w-3 h-3 rounded-xs inline-block" style="background:${i.color}"></span><span class="font-bold text-slate-800">${i.name}</span></div>
          <div class="font-medium text-slate-600 tabular-nums">${i.value}건 <span class="text-slate-500 font-normal">(${total ? ((i.value / total) * 100).toFixed(1) : '0.0'}%)</span></div>
        </div>`,
        )
        .join('');

      const lotRows = d.byLot
        .filter((l) => !$('f-lot').value || l.prkMngId === $('f-lot').value)
        .map((l) => ({
          label: DH.shortLot(l.pkltNm),
          toConfirm: DH.min(l.avgConfirmSec),
          toAction: DH.min(l.avgActionSec),
          toClose: DH.min(l.avgCloseSec),
          doneRate: rate(Number(l.doneCnt), Number(l.totalCnt) - Number(l.falseCnt)),
          falseRate: rate(Number(l.falseCnt), Number(l.totalCnt)),
          raw: l,
        }));
      DH.groupedBars(
        $('c-time'),
        lotRows.map((r) => ({ label: r.label, values: r })),
        [
          { key: 'toConfirm', color: '#3B82F6', name: '탐지→확인' },
          { key: 'toAction', color: '#2DD4BF', name: '확인→조치' },
          { key: 'toClose', color: '#FACC15', name: '조치→종결' },
        ],
        { unit: '분' },
      );
      DH.groupedBars(
        $('c-rate'),
        lotRows.map((r) => ({ label: r.label, values: r })),
        [
          { key: 'doneRate', color: '#1D4ED8', name: '조치완료율' },
          { key: 'falseRate', color: '#F87171', name: '오탐률' },
        ],
        { unit: '%', max: 100 },
      );
      const minutes = (v) => (v === null ? '-' : `${v}분`);
      DH.rows(
        $('lot-rows'),
        lotRows,
        [
          { cls: 'py-3 px-6 font-bold', render: (r) => DH.esc(r.raw.pkltNm) },
          { cls: 'py-3 px-6', render: (r) => DH.num(r.raw.totalCnt) },
          { cls: 'py-3 px-6', render: (r) => DH.num(r.raw.highCnt) },
          { cls: 'py-3 px-6', render: (r) => DH.num(r.raw.doneCnt) },
          { cls: 'py-3 px-6', render: (r) => DH.num(r.raw.falseCnt) },
          { cls: 'py-3 px-6 font-mono', render: (r) => minutes(r.toConfirm) },
          { cls: 'py-3 px-6 font-mono', render: (r) => minutes(r.toAction) },
          { cls: 'py-3 px-6 font-mono', render: (r) => minutes(r.toClose) },
          { cls: 'py-3 px-6 font-bold text-blue-700', render: (r) => (r.doneRate === null ? '-' : `${r.doneRate}%`) },
          { cls: 'py-3 px-6 font-bold text-red-700', render: (r) => (r.falseRate === null ? '-' : `${r.falseRate}%`) },
        ],
        { emptyRows: 0 },
      );
    } catch (e) {
      DH.fail(e);
    }
  }

  $('f-period').addEventListener('change', (e) => {
    if (e.target.value !== '') {
      period(Number(e.target.value));
      search();
    }
  });
  $('btn-search').addEventListener('click', search);
  $('btn-reset').addEventListener('click', () => {
    $('f-period').value = '13';
    $('f-lot').value = '';
    period(13);
    search();
  });
  $('f-period').value = '13';
  period(13);
  window.addEventListener('resize', search);
  search();
});
