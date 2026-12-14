DH.ready(async () => {
  const $ = (id) => document.getElementById(id);
  const GRADES = [
    ['WATCH', '01'],
    ['CAUTION', '02'],
    ['WARNING', '03'],
    ['CRITICAL', '04'],
  ];
  let pageNo = 1;
  const lots = (await DH.get('/api/parking/list')).data;
  $('f-lot').innerHTML =
    '<option value="">전체</option>' +
    lots.map((l) => `<option value="${l.prkMngId}">${DH.esc(DH.shortLot(l.pkltNm))}</option>`).join('');
  $('f-type').innerHTML = DH.options('STTN_CD');
  $('f-risk').innerHTML =
    '<option value="">전체</option>' +
    GRADES.map(([g, cd]) => `<option value="${g}">${DH.code('RISK_LVL_CD', cd)}</option>`).join('');
  $('f-status').innerHTML =
    '<option value="">전체</option>' +
    Object.entries(DH.STTN_STTS)
      .map(([k, v]) => `<option value="${k}">${v}</option>`)
      .join('');

  function params() {
    return {
      prkMngId: $('f-lot').value,
      sttnCd: $('f-type').value,
      nowRiskGrdCd: $('f-risk').value,
      sttnSttsCd: $('f-status').value,
      fromYmd: $('f-from').value,
      toYmd: $('f-to').value,
    };
  }

  function reset() {
    ['f-lot', 'f-type', 'f-risk', 'f-status'].forEach((id) => ($(id).value = ''));
    $('f-from').value = DH.ymd(DH.addDays(-6));
    $('f-to').value = DH.ymd();
  }

  function renderTabs() {
    const current = $('f-risk').value;
    const tabs = [{ key: '', label: '전체' }].concat(GRADES.map(([g, cd]) => ({ key: g, label: DH.code('RISK_LVL_CD', cd) })));
    $('grade-tabs').innerHTML = tabs
      .map(
        (t) => `
      <button data-g="${t.key}" class="p-4 rounded-2xl border text-center transition-all cursor-pointer ${current === t.key ? 'bg-slate-800 text-white border-slate-800 shadow-sm font-bold' : 'bg-white text-slate-700 border-gray-100 shadow-sm hover:border-slate-300'}">
        <div class="text-sm font-bold">${t.label}</div>
      </button>`,
      )
      .join('');
    $('grade-tabs')
      .querySelectorAll('[data-g]')
      .forEach((b) =>
        b.addEventListener('click', () => {
          $('f-risk').value = b.dataset.g;
          pageNo = 1;
          search();
        }),
      );
  }

  function score(s) {
    if (!s.nowRiskGrdCd) return '<span class="text-gray-500">점수 대기</span>';
    return `${DH.risk(s.nowRiskGrdCd)} <span class="text-gray-500 font-mono">${s.nowRiskScr ?? '-'}점</span>`;
  }

  async function search() {
    if (!DH.checkRange($('f-from'), $('f-to'))) return;
    try {
      const r = await DH.get('/api/situation/list', { ...params(), pageNo, pageSize: 12 });
      DH.rows(
        $('rows'),
        r.data,
        [
          { cls: 'py-3.5 px-6 text-gray-500 font-mono', render: (s) => DH.dt(s.frstOcrnDt) },
          {
            render: (s) =>
              `${DH.esc(DH.shortLot(s.pkltNm))} <span class="text-gray-500 font-normal">${DH.esc(DH.shortZone(s.zoneNm))}</span>`,
          },
          { cls: 'py-3.5 px-6 text-gray-600', render: (s) => DH.esc(s.sttnNm) },
          { render: score },
          { render: (s) => DH.esc(DH.STTN_STTS[s.sttnSttsCd] || s.sttnSttsCd) },
          { cls: 'py-3.5 px-6 font-mono', render: (s) => `${s.eventCnt ?? 0}건` },
          { cls: 'py-3.5 px-6 text-gray-500 font-mono', render: (s) => DH.dt(s.lastMdfcnDt) },
          {
            render: (s) =>
              s.fnlevtNo
                ? `<button data-evt="${s.fnlevtNo}" class="px-3 py-1.5 bg-slate-800 text-white rounded-lg text-xs font-medium hover:bg-slate-900 transition-colors cursor-pointer">#${s.fnlevtNo}</button>`
                : '<span class="text-gray-500">-</span>',
          },
        ],
        { onRow: (s) => DH.situationDetail.open(s.sttnId) },
      );
      $('rows')
        .querySelectorAll('[data-evt]')
        .forEach((b) => b.addEventListener('click', () => DH.eventDetail.open(Number(b.dataset.evt))));
      DH.pager($('pager'), { pageNo, pageSize: 12, total: r.totalCount }, (p) => {
        pageNo = p;
        search();
      });
      renderTabs();
    } catch (e) {
      DH.fail(e);
    }
  }

  reset();
  $('btn-search').addEventListener('click', () => {
    pageNo = 1;
    search();
  });
  $('btn-reset').addEventListener('click', () => {
    reset();
    pageNo = 1;
    search();
  });
  DH.onChange(search);
  search();
});
