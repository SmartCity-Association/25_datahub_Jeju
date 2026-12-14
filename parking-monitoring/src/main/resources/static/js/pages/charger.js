DH.ready(() => {
  const $ = (id) => document.getElementById(id);
  const ORDER = ['2', '3', '5', '4', '1', '0'];
  const GRAY = { dot: 'bg-gray-400', badge: 'bg-gray-50 text-gray-700 border-gray-200' };
  const RED = { dot: 'bg-red-500', badge: 'bg-red-50 text-red-800 border-red-200' };
  const STATUS = {
    '': { dot: 'bg-slate-700', badge: '' },
    2: { dot: 'bg-emerald-500', badge: 'bg-emerald-50 text-emerald-800 border-emerald-200' },
    3: { dot: 'bg-blue-500', badge: 'bg-blue-50 text-blue-800 border-blue-200' },
    5: { dot: 'bg-amber-500', badge: 'bg-amber-50 text-amber-800 border-amber-200' },
    4: RED,
    1: RED,
    6: { dot: 'bg-violet-500', badge: 'bg-violet-50 text-violet-800 border-violet-200' },
  };
  const LINK = { '01': 'text-emerald-700', '02': 'text-red-700', '03': 'text-amber-700', '04': 'text-orange-700' };
  const status = (cd) => STATUS[cd] || GRAY;
  const badge = (cd) =>
    `<span class="inline-flex items-center gap-1.5 px-2 py-0.5 rounded-full border text-[11px] font-semibold ${status(cd).badge}"><span class="w-1.5 h-1.5 rounded-full ${status(cd).dot}"></span>${DH.code('CHGR_STTS_CD', cd)}</span>`;
  $('f-status').innerHTML = DH.options('CHGR_STTS_CD');

  async function basis() {
    const link = (await DH.get('/api/link/list', { linkDataTypeCd: '02' })).data[0];
    $('basis').innerHTML = link
      ? `조회 시각 ${DH.dt(new Date(), 'time')} · 마지막 수집 ${DH.dt(link.mdfcnDt)} · 수집 상태 <b class="${LINK[link.linkSttsCd] || ''}">${DH.code('LINK_STTS_CD', link.linkSttsCd)}</b>`
      : `조회 시각 ${DH.dt(new Date(), 'time')} · 수집 정보 없음`;
  }

  async function summary() {
    const s = (await DH.get('/api/chgr/summary')).data;
    const total = Object.values(s).reduce((a, b) => a + Number(b), 0);
    const items = [{ label: '전체', cd: '', count: total }].concat(
      ORDER.map((cd) => ({ label: DH.code('CHGR_STTS_CD', cd), cd, count: s[cd] || 0 })),
    );
    $('summary').innerHTML = items
      .map((it) => {
        const active = $('f-status').value === it.cd;
        return `
      <button data-cd="${it.cd}" aria-pressed="${active}" class="flex-1 flex flex-col items-center justify-center gap-1 px-4 py-5 rounded-lg border shadow-sm cursor-pointer transition-colors ${active ? 'bg-blue-50 border-blue-600 ring-2 ring-blue-600' : 'bg-white border-gray-200 hover:border-slate-400'}">
        <span class="flex items-center gap-1.5 text-sm font-bold text-gray-800"><span class="w-2.5 h-2.5 rounded-full ${status(it.cd).dot}"></span>${it.label}</span><span class="text-lg font-mono font-bold text-gray-900">${it.count}</span>
      </button>`;
      })
      .join('');
    $('summary')
      .querySelectorAll('[data-cd]')
      .forEach((b) =>
        b.addEventListener('click', () => {
          $('f-status').value = b.dataset.cd;
          search();
        }),
      );
  }

  function detail(c) {
    const row = (k, v) =>
      `<div class="flex justify-between items-center border-b border-gray-100 py-2"><span class="text-gray-500 font-medium">${k}</span><span class="font-semibold text-gray-800">${v}</span></div>`;
    DH.modal.open(
      `
      <div class="bg-white rounded-2xl shadow-2xl border border-gray-200 w-full max-w-lg overflow-hidden flex flex-col">
        <div class="bg-blue-600 px-6 py-3.5 text-white flex items-center justify-between shadow-md">
          <div class="flex items-center gap-2"><span class="text-base font-bold tracking-tight">EV 충전기 상세보기</span><span class="text-blue-50 font-normal text-sm">- ${DH.esc(c.chgrMngNo)}</span></div>
          <button data-close aria-label="닫기" class="p-1 rounded-lg hover:bg-blue-500 text-blue-100 hover:text-white transition-colors cursor-pointer"><i data-lucide="x" class="w-[18px] h-[18px]"></i></button>
        </div>
        <div class="p-6 text-xs">
          ${row('충전기관리번호', `<span class="font-mono">${DH.esc(c.chgrMngNo)}</span>`)}${row('충전소명 / 충전소ID', `${DH.esc(c.chrstnNm)} / <span class="font-mono">${DH.esc(c.chrstnId)}</span>`)}
          ${row('설치 구역명', DH.esc(c.zoneNm))}${row('충전기 유형', DH.code('CHGR_TYPE_CD', c.chgrTypeCd))}
          ${row('충전용량', `${DH.esc(c.chrgCapa || '-')}kW`)}${row('설치 위치', `${DH.esc(c.dtlLocExpln || '-')} (${DH.esc(c.flrCnt || '-')}층 ${DH.code('FLR_SE_CD', c.flrSeCd)})`)}
          ${row('이용가능시간', DH.esc(c.useAvlblTm || '-'))}${row('운영기관', DH.esc(c.operInstNm || '-'))}
          ${row('충전기 상태', badge(c.chgrSttsCd))}${row('상태갱신일시', `<span class="font-mono">${DH.dt(c.sttsUpdDt)}</span>`)}
          ${row('설치년도', DH.esc(c.instlYr || '-'))}${row('동기화일시', `<span class="font-mono">${DH.dt(c.syncDt)}</span>`)}
        </div>
        <div class="bg-slate-50 px-6 py-3 border-t border-gray-200 flex justify-end">
          <button data-close class="px-5 py-1.5 bg-slate-500 hover:bg-slate-600 text-white rounded-lg font-semibold text-xs shadow-sm transition-colors cursor-pointer">닫기</button>
        </div>
      </div>`,
      { overlay: 'fixed inset-0 bg-black/50 backdrop-blur-sm flex items-center justify-center p-4 font-sans text-xs' },
    );
  }

  async function search() {
    try {
      const r = await DH.get('/api/chgr/list', {
        chgrMngNo: $('f-no').value.trim(),
        chrstnNm: $('f-name').value.trim(),
        chgrSttsCd: $('f-status').value,
      });
      DH.rows(
        $('rows'),
        r.data,
        [
          { cls: 'py-3.5 px-6 font-medium font-mono', render: (c) => DH.esc(c.chgrMngNo) },
          { render: (c) => DH.esc(c.zoneNm)},
          { render: (c) => DH.esc(c.chrstnNm) },
          { render: (c) => badge(c.chgrSttsCd) },
          { cls: 'py-3.5 px-6 font-medium font-mono', render: (c) => DH.dt(c.sttsUpdDt) },
          {
            render: (c) =>
              `<button data-view="${DH.esc(c.chgrMngNo)}" class="px-4 py-2 bg-slate-800 text-white rounded-lg text-xs font-medium hover:bg-slate-900 transition-colors shadow-xs cursor-pointer">상세보기</button>`,
          },
        ],
        { emptyRows: 0 },
      );
      $('rows')
        .querySelectorAll('[data-view]')
        .forEach((b) => b.addEventListener('click', () => detail(r.data.find((c) => c.chgrMngNo === b.dataset.view))));
      summary();
      basis();
    } catch (e) {
      DH.fail(e);
    }
  }
  $('btn-search').addEventListener('click', search);
  $('btn-reset').addEventListener('click', () => {
    ['f-no', 'f-name', 'f-status'].forEach((id) => ($(id).value = ''));
    search();
  });
  search();
});
