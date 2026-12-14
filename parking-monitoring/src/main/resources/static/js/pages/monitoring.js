DH.ready(async () => {
  let lots = [];
  let selected = null;
  let details = {};
  const kw = document.getElementById('kw');
  const map = await DH.lotMap(document.getElementById('map'), { onSelect: (l) => select(l, true) });

  document.getElementById('legend').innerHTML = DH.riskLegend(false);

  function renderLots() {
    const q = kw.value.trim();
    const filtered = lots.filter((l) => !q || l.pkltNm.includes(q) || l.prkMngId.includes(q));
    document.getElementById('lot-count').textContent = `총 ${filtered.length}개소`;
    document.getElementById('lot-list').innerHTML = filtered.length
      ? filtered
          .map(
            (l) => `
        <div data-lot="${DH.esc(l.prkMngId)}" tabindex="0" role="button" data-kbd class="flex items-center justify-between p-2 rounded-lg cursor-pointer focus-visible:outline-2 focus-visible:outline-blue-500 focus-visible:-outline-offset-2 transition-all ${selected === l.prkMngId ? 'bg-blue-50 border border-blue-200 text-blue-700 font-medium' : 'hover:bg-gray-50 border border-transparent text-gray-700'}">
          <span class="font-semibold text-[11px] flex items-center gap-1.5"><span class="w-2 h-2 rounded-full ${DH.RISK_DOT[l.currentRiskLvlCd] || 'bg-emerald-500'}"></span>${DH.esc(DH.shortLot(l.pkltNm))}</span>
          <span class="text-gray-600 font-mono text-[10px]">${DH.esc(l.prkMngId)}</span>
        </div>`,
          )
          .join('')
      : '<div class="text-center py-3 text-gray-500 text-[11px]">검색 결과가 없습니다.</div>';
    document.querySelectorAll('[data-lot]').forEach((el) =>
      el.addEventListener('click', () =>
        select(
          lots.find((l) => l.prkMngId === el.dataset.lot),
          true,
        ),
      ),
    );
  }

  async function renderDetail() {
    const el = document.getElementById('lot-detail');
    const lot = lots.find((l) => l.prkMngId === selected);
    if (!lot) {
      el.innerHTML = '';
      return;
    }
    if (!details[selected]) details[selected] = (await DH.get('/api/parking/view', { prkMngId: selected })).data;
    const { chargers, zones } = details[selected];
    const primary = chargers.find((c) => ['1', '4', '5'].includes(c.chgrSttsCd)) || chargers[0];
    const secondary = chargers.find((c) => c !== primary);
    const stCls = {
      1: 'bg-red-50 text-red-700 border-red-100',
      4: 'bg-red-50 text-red-700 border-red-100',
      5: 'bg-amber-50 text-amber-700 border-amber-100',
      3: 'bg-blue-50 text-blue-600 border-blue-100',
      2: 'bg-green-50 text-green-700 border-green-100',
    };
    const row = (k, v, cls = 'font-mono text-gray-800 font-semibold') =>
      `<div class="flex justify-between items-center border-b border-gray-50 pb-1.5"><span class="text-gray-500 font-medium">${k}</span><span class="${cls}">${v}</span></div>`;
    el.innerHTML = `
      <div class="flex items-center justify-between border-b border-gray-100 pb-3 mb-4">
        <div class="flex items-center gap-2">
          <h3 class="font-bold text-gray-900 text-sm">${DH.esc(lot.pkltNm)}</h3>
          <span class="bg-gray-100 text-gray-600 font-mono text-[10px] px-2 py-0.5 rounded font-medium">${DH.esc(lot.prkMngId)}</span>
          ${DH.risk(lot.currentRiskLvlCd, 'sm')}
        </div>
        <button id="lot-more" class="text-gray-500 hover:text-gray-600 text-[11px] flex items-center gap-0.5 transition-colors cursor-pointer">상세보기 <i data-lucide="chevron-right" class="w-[13px] h-[13px]"></i></button>
      </div>
      <div class="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-4 gap-6 text-[11px]">
      <div class="space-y-2.5">${row('요금구분', DH.esc(DH.shortLot(lot.prkChrgSeNm)), 'font-bold text-gray-900')}${row('주차장구분', DH.esc(DH.shortLot(lot.mnathNm)), 'font-bold text-gray-900')}</div>
        <div class="space-y-2.5">${row('관리구역', `${DH.num(zones.length)}개 (충전 ${zones.filter((z) => z.zoneSeCd === '2').length})`, 'font-bold text-gray-900')}${row('충전기대수', `${DH.num(chargers.length)}대`, 'font-bold text-gray-900')}</div>
        <div class="space-y-2.5">${row('총주차면수', DH.num(lot.prkCmprtCo), 'font-mono text-gray-800')}${row('가능주차면수', DH.num(lot.prkPosblCmprtCo), 'font-mono text-gray-800')}</div>
        <div class="space-y-2.5">${row('위험 감지 건수', `${DH.num(lot.totalEventCnt)}건`, 'font-mono font-bold text-red-700')}${row('최근 갱신 일시', primary ? DH.dt(lot.syncDt) : '-', 'text-gray-500 font-mono text-[10px]')}</div>
      </div>
      <div class="mt-3.5 pt-3 border-t border-gray-100 flex items-center justify-between text-[11px]">
        <span class="text-gray-500 font-medium">주소</span>
        <span class="text-gray-700 font-medium">${DH.esc(lot.rdnmadrNm || '-')}</span>
      </div>`;
    document.getElementById('lot-more').addEventListener('click', () => DH.parkingDetail.open(selected));
    DH.icons();
  }

  function select(lot, focus) {
    if (!lot) return;
    selected = lot.prkMngId;
    renderLots();
    renderDetail();
    if (focus) map.focus(lot);
    else map.update(lots, selected);
  }

  async function load() {
    try {
      const [dash, parking] = await Promise.all([DH.get('/api/dashboard/summary'), DH.get('/api/parking/list')]);
      const d = dash.data;
      const byRisk = Object.fromEntries(d.byRisk.map((r) => [r.code, r.cnt]));
      document.getElementById('k-risk').innerHTML =
        `주의 <span class="text-amber-700 font-extrabold">${byRisk['02'] || 0}</span> / 경계 <span class="text-orange-700 font-extrabold">${byRisk['03'] || 0}</span> / 심각 <span class="text-red-700 font-extrabold">${byRisk['04'] || 0}</span>`;
      document.getElementById('k-total').textContent = DH.num(d.summary.totalCnt);
      document.getElementById('k-chgr').textContent = DH.num(d.chargerErrorCnt);
      document.getElementById('k-open').textContent = DH.num(d.openTotal);
      const openByRisk = Object.fromEntries(d.openByRisk.map((r) => [r.code, r.cnt]));
      document.getElementById('k-risk-open').textContent =
        `미조치 주의 ${openByRisk['02'] || 0} · 경계 ${openByRisk['03'] || 0} · 심각 ${openByRisk['04'] || 0}`;
      document.getElementById('k-open-sub').textContent = d.openBefore
        ? `이전 발생 ${DH.num(d.openBefore)}건 포함`
        : '모두 금일 발생';
      const today = DH.dt(d.asOf, 'date');
      document.getElementById('as-of').textContent =
        `금일 집계 기준 ${today} 00:00 ~ · 마지막 갱신 ${DH.dt(d.asOf, 'time')}`;
      document.getElementById('hourly-basis').textContent =
        `금일 00시 ~ ${DH.dt(d.asOf, 'time').slice(0, 5)} · 최종 이벤트(주의 이상) 발생 건수`;
      DH.lineChart(
        document.getElementById('hourly'),
        DH.pivotRisk(
          d.hourly,
          'hour',
          Array.from({ length: 24 }, (_, i) => i),
          (h) => String(h).padStart(2, '0'),
        ),
      );
      const tbody = document.getElementById('pending');
      tbody.innerHTML = d.pending.length
        ? d.pending
            .map(
              (e) => `
          <tr class="hover:bg-gray-50/50 transition-colors cursor-pointer focus-visible:outline-2 focus-visible:outline-blue-500 focus-visible:-outline-offset-2" data-evt="${e.fnlevtNo}" tabindex="0" data-kbd>
            <td class="py-2 px-2.5 font-bold text-gray-800">${DH.esc(DH.shortLot(e.pkltNm))} <span class="text-gray-500 font-medium">${DH.esc(DH.shortZone(e.zoneNm).replace(/\s*전기차충전구역|\s*일반구역/, ''))}</span></td>
            <td class="py-2 px-2 text-gray-600">${DH.esc(e.sttnNm)}</td>
            <td class="py-2 px-2">${DH.risk(e.riskLvlCd, 'sm')}</td>
            <td class="py-2 px-2.5 text-right text-gray-500 font-mono text-[10px]">${DH.dt(e.ocrnDt)}${DH.dt(e.ocrnDt, 'date') < today ? '<span class="block font-sans text-[9px] text-gray-600">이전 발생 · 미조치</span>' : ''}</td>
          </tr>`,
            )
            .join('')
        : '<tr><td colspan="4" class="py-6 text-center text-gray-500">조치 대기 이벤트가 없습니다.</td></tr>';
      tbody
        .querySelectorAll('[data-evt]')
        .forEach((tr) => tr.addEventListener('click', () => DH.eventDetail.open(Number(tr.dataset.evt))));
      lots = parking.data;
      if (!selected && lots.length) selected = lots[0].prkMngId;
      details = {};
      map.update(lots, selected);
      renderLots();
      renderDetail();
    } catch (e) {
      DH.fail(e);
    }
  }

  kw.addEventListener('input', renderLots);
  DH.onChange(load);
  window.addEventListener('resize', () => map.resize());
  await load();
  setInterval(() => {
    if (!DH.modal.isOpen()) load();
  }, 5000);
});
