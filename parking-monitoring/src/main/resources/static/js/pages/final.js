DH.ready(() => {
  const $ = (id) => document.getElementById(id);
  let pageNo = 1;
  let rows = [];

  $('f-type').innerHTML = DH.options('STTN_CD');
  $('f-risk').innerHTML = DH.options('RISK_LVL_CD');
  $('f-status').innerHTML = DH.options('PRCS_STTS_CD');

  function params() {
    return {
      pkltNm: $('f-lot').value.trim(),
      sttnCd: $('f-type').value,
      riskLvlCd: $('f-risk').value,
      prcsSttsCd: $('f-status').value,
      fromYmd: $('f-from').value,
      toYmd: $('f-to').value,
    };
  }

  function reset() {
    ['f-lot', 'f-type', 'f-risk', 'f-status'].forEach((id) => ($(id).value = ''));
    $('f-from').value = DH.ymd(DH.addDays(-6));
    $('f-to').value = DH.ymd();
  }

  async function renderTabs() {
    const counts = Object.fromEntries(
      (await DH.get('/api/incident/statusCounts', params())).data.map((c) => [c.code, Number(c.cnt)]),
    );
    const total = Object.values(counts).reduce((a, b) => a + b, 0);
    const current = $('f-status').value;
    const tabs = [{ key: '', label: '전체', cnt: total }].concat(
      DH.codes('PRCS_STTS_CD').map((c) => ({ key: c.cd, label: c.cdNm, cnt: counts[c.cd] || 0 })),
    );
    $('status-tabs').innerHTML = tabs
      .map(
        (t) => `
      <button data-st="${t.key}" class="p-4 rounded-2xl border text-center transition-all cursor-pointer ${current === t.key ? 'bg-slate-800 text-white border-slate-800 shadow-sm font-bold' : 'bg-white text-slate-700 border-gray-100 shadow-sm hover:border-slate-300'}">
        <div class="text-xs opacity-80">${t.label}</div><div class="text-lg font-bold mt-1">${DH.num(t.cnt)}건</div>
      </button>`,
      )
      .join('');
    $('status-tabs')
      .querySelectorAll('[data-st]')
      .forEach((b) =>
        b.addEventListener('click', () => {
          $('f-status').value = b.dataset.st;
          pageNo = 1;
          search();
        }),
      );
  }

  function elapsed(e) {
    const open = ['01', '02'].includes(e.prcsSttsCd);
    return `<span ${open ? `data-elapsed="${e.ocrnDt}"` : ''}>${DH.hms(DH.elapsed(e.ocrnDt, open ? null : e.cmptnDt))}</span>`;
  }

  async function search() {
    if (!DH.checkRange($('f-from'), $('f-to'))) return;
    try {
      const r = await DH.get('/api/incident/list', { ...params(), pageNo, pageSize: 12 });
      rows = r.data;
      DH.rows(
        $('rows'),
        rows,
        [
          {
            render: (e) =>
              `${DH.esc(DH.shortLot(e.pkltNm))} <span class="text-gray-500 font-normal">${DH.esc(DH.shortZone(e.zoneNm))}</span>`,
          },
          { cls: 'py-3.5 px-6 text-gray-600', render: (e) => DH.esc(e.sttnNm) },
          {
            render: (e) =>
              `${DH.risk(e.riskLvlCd)}${e.riskScr != null ? ` <span class="text-gray-500 font-mono">${e.riskScr}점</span>` : ''}`,
          },
          { render: (e) => DH.status(e.prcsSttsCd) },
          { cls: 'py-3.5 px-6 text-gray-500 font-mono', render: (e) => DH.dt(e.ocrnDt) },
          { cls: 'py-3.5 px-6 font-mono font-medium', render: elapsed },
          {
            render: (e) => `<div class="flex items-center gap-2">
            <button data-detail="${e.fnlevtNo}" class="px-4 py-2 bg-slate-800 text-white rounded-lg text-xs font-medium hover:bg-slate-900 transition-colors shadow-xs cursor-pointer">상세보기</button>
            ${e.prcsSttsCd === '03' ? `<button data-report="${e.fnlevtNo}" class="px-4 py-2 bg-emerald-600 text-white rounded-lg text-xs font-medium hover:bg-emerald-700 transition-colors shadow-xs cursor-pointer">보고서</button>` : ''}
          </div>`,
          },
        ],
        { rowClass: (e) => (e.prcsSttsCd === '02' ? 'dh-open' : '') },
      );
      $('rows')
        .querySelectorAll('tr.dh-open td:nth-child(6)')
        .forEach((td) => td.classList.add('text-red-700', 'font-bold'));
      $('rows')
        .querySelectorAll('[data-detail]')
        .forEach((b) => b.addEventListener('click', () => DH.eventDetail.open(Number(b.dataset.detail))));
      $('rows')
        .querySelectorAll('[data-report]')
        .forEach((b) =>
          b.addEventListener('click', async () => {
            try {
              DH.report((await DH.get('/api/incident/view', { fnlevtNo: Number(b.dataset.report) })).data);
            } catch (err) {
              DH.fail(err);
            }
          }),
        );
      DH.pager($('pager'), { pageNo, pageSize: 12, total: r.totalCount }, (p) => {
        pageNo = p;
        search();
      });
      renderTabs();
    } catch (e) {
      DH.fail(e);
    }
  }

  setInterval(
    () =>
      document
        .querySelectorAll('[data-elapsed]')
        .forEach((s) => (s.textContent = DH.hms(DH.elapsed(s.dataset.elapsed)))),
    1000,
  );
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
