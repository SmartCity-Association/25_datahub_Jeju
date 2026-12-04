DH.ready(() => {
  const TABS = [
    { id: 'VIDEO', label: '영상분석 이벤트', group: 'VIDEO_EVT_TYPE_CD' },
    { id: 'SOUND', label: '음원분석 이벤트', group: 'SND_EVT_TYPE_CD' },
    { id: 'CO2', label: 'CO2감지 이벤트', group: null },
  ];
  const STATUS = { SCORED: '', PENDING_SCORE_RULE: '규칙 대기', DUPLICATE: '중복', IGNORED: '미반영', EXCLUDED: '제외' };
  let tab = 'VIDEO';
  let pageNo = 1;
  const $ = (id) => document.getElementById(id);

  function renderTabs() {
    $('tabs').innerHTML = TABS.map(
      (t) => `
      <button data-tab="${t.id}" class="py-3.5 px-4 rounded-xl font-bold text-sm transition-all duration-150 shadow-sm cursor-pointer ${tab === t.id ? 'bg-blue-600 text-white shadow-blue-200 shadow-md' : 'bg-white text-gray-700 hover:bg-gray-50 border border-gray-100'}">${t.label}</button>`,
    ).join('');
    $('tabs')
      .querySelectorAll('[data-tab]')
      .forEach((b) =>
        b.addEventListener('click', () => {
          tab = b.dataset.tab;
          pageNo = 1;
          renderTabs();
          typeOptions();
          search();
        }),
      );
  }

  function typeOptions() {
    const t = TABS.find((x) => x.id === tab);
    $('f-type').innerHTML = t.group ? DH.options(t.group) : '<option value="">전체</option>';
    $('f-type').disabled = !t.group;
  }

  function reset() {
    $('f-lot').value = '';
    $('f-type').value = '';
    $('f-from').value = DH.ymd();
    $('f-to').value = DH.ymd();
  }

  function measure(e) {
    switch (e.sensorKind) {
      case 'SOUND':
        return `유사도 ${e.smlrtRt == null ? '-' : `${Number(e.smlrtRt)}%`} · 방향 ${e.drctCd || '-'}`;
      case 'CO2':
        return `${DH.num(e.coCncn)}ppm`;
      default:
        return '-';
    }
  }

  function normalized(e) {
    if (!e.evtId) return '<span class="text-gray-500">-</span>';
    const status = STATUS[e.evtPrcsSttsCd] ?? e.evtPrcsSttsCd;
    return `<span class="font-mono">${DH.esc(e.normEvtTypeCd)}</span>${e.evtScr != null ? ` · <b>${e.evtScr}</b>점` : ''}${status ? ` <span class="text-gray-500">(${status})</span>` : ''}`;
  }

  async function search() {
    if (!DH.checkRange($('f-from'), $('f-to'))) return;
    try {
      const r = await DH.get('/api/event/list', {
        sensorKind: tab,
        pkltNm: $('f-lot').value.trim(),
        evtTypeCd: $('f-type').value,
        fromYmd: $('f-from').value,
        toYmd: $('f-to').value,
        pageNo,
        pageSize: 15,
      });
      DH.rows(
        $('rows'),
        r.data,
        [
          {
            render: (e) =>
              `${DH.esc(DH.shortLot(e.pkltNm))} <span class="text-gray-500 font-normal">${DH.esc(DH.shortZone(e.zoneNm))}</span>`,
          },
          { cls: 'py-3.5 px-6 text-gray-600 font-mono', render: (e) => DH.esc(e.dvcMngNo || '-') },
          {
            cls: 'py-3.5 px-6 text-gray-600',
            render: (e) => (e.sensorKind === 'CO2' ? 'CO2 농도' : DH.esc(e.evtTypeNm || e.evtTypeCd)),
          },
          { cls: 'py-3.5 px-6 text-gray-600', render: measure },
          { cls: 'py-3.5 px-6 text-gray-600', render: normalized },
          { cls: 'py-3.5 px-6 text-gray-500 font-mono', render: (e) => DH.dt(e.ocrnDt) },
          { cls: 'py-3.5 px-6 text-gray-500 font-mono', render: (e) => DH.dt(e.rcptnDt) },
        ],
        { onRow: (e) => (e.fnlevtNo ? DH.eventDetail.open(e.fnlevtNo) : DH.toast('연결된 최종 이벤트 없음')) },
      );
      DH.pager($('pager'), { pageNo, pageSize: 15, total: r.totalCount }, (p) => {
        pageNo = p;
        search();
      });
    } catch (e) {
      DH.fail(e);
    }
  }

  renderTabs();
  typeOptions();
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
  search();
});
