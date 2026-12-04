DH.ready(() => {
  const $ = (id) => document.getElementById(id);
  let rows = [];
  let selected = null;
  $('f-type').innerHTML = DH.options('STTN_CD');
  $('f-risk').innerHTML = DH.options('RISK_LVL_CD', { exclude: ['00'] });
  $('f-use').innerHTML =
    '<option value="">전체</option><option value="Y">사용</option><option value="N">사용안함</option>';
  const ymd = (v) => (v && v.length === 8 ? `${v.slice(0, 4)}-${v.slice(4, 6)}-${v.slice(6)}` : v || '-');

  async function search() {
    try {
      rows = (
        await DH.get('/api/sop/list', {
          sttnCd: $('f-type').value,
          minRiskLvlCd: $('f-risk').value,
          useYn: $('f-use').value,
        })
      ).data;
      render();
    } catch (e) {
      DH.fail(e);
    }
  }

  function render() {
    DH.rows(
      $('rows'),
      rows,
      [
        {
          render: (s) =>
            `${DH.esc(s.sopNm)}<div class="text-[10px] text-gray-500 mt-0.5">체크리스트 ${s.itemCnt}항목</div>`,
        },
        { cls: 'py-3.5 px-6 text-gray-600', render: (s) => DH.code('STTN_CD', s.sttnCd) },
        { render: (s) => `${DH.risk(s.minRiskLvlCd)} <span class="text-gray-500">이상</span>` },
        { render: (s) => s.prrtyRnkyRnk ?? '-' },
        { render: (s) => ymd(s.aplcnBgngYmd) },
        { render: (s) => ymd(s.aplcnEndYmd) },
        { render: (s) => (s.useYn === 'Y' ? '사용' : '<span class="text-gray-500">사용안함</span>') },
        {
          render: (s) =>
            `<button data-check="${s.sopMngNo}" class="px-4 py-2 bg-slate-800 text-white rounded-lg text-xs font-medium hover:bg-slate-900 transition-colors shadow-xs cursor-pointer">체크리스트 확인</button>`,
        },
      ],
      {
        rowKey: 'sopMngNo',
        selectedKey: selected,
        onRow: (s) => {
          selected = selected === s.sopMngNo ? null : s.sopMngNo;
          render();
        },
      },
    );
    $('rows')
      .querySelectorAll('[data-check]')
      .forEach((b) => b.addEventListener('click', () => view(Number(b.dataset.check))));
  }

  async function view(sopMngNo) {
    try {
      const [sop, maps] = await Promise.all([
        DH.get('/api/sopCheck/list', { sopMngNo }).then((r) => r.data),
        DH.get('/api/sop/mappings').then((r) => r.data),
      ]);
      const mapped = maps.filter((m) => m.sopMngNo === sopMngNo);
      DH.modal.open(
        `
        <div class="bg-white rounded-xl shadow-2xl w-[460px] overflow-hidden border border-slate-100">
          <div class="bg-slate-800 px-6 py-4 flex items-center justify-between text-white relative">
            <h2 class="text-xl font-extrabold tracking-wide mx-auto">SOP 체크리스트</h2>
            <button data-close aria-label="닫기" class="absolute right-4 text-slate-400 hover:text-white text-xl font-bold transition-colors cursor-pointer">✕</button>
          </div>
          <div class="px-5 pt-4 space-y-1">
            <p class="font-bold text-slate-800 text-sm">${DH.esc(sop.sopNm)}</p>
            <p class="text-[11px] text-slate-500">${DH.esc(sop.sopExpln || '')}</p>
          </div>
          <div class="p-5 space-y-2.5">${
            sop.items
              .map(
                (i) => `
            <div class="flex items-center gap-3">
              <span class="w-5 text-center font-bold text-slate-500">${i.stepSn}</span>
              <div class="flex-1 bg-slate-100 text-slate-800 font-bold text-sm px-4 py-2.5 rounded-md">${i.esntlYn === 'Y' ? '<span class="text-rose-500">*</span> ' : ''}${DH.esc(i.artclCn)}</div>
            </div>`,
              )
              .join('') || '<p class="text-center text-slate-500">등록된 항목이 없습니다.</p>'
          }</div>
          <div class="px-5 pb-5">
            <p class="text-xs font-bold text-slate-700 mb-2">적용 상황 (상황코드 · 등급 이상)</p>
            <div class="flex flex-wrap gap-1.5">${mapped.map((m) => `<span class="px-2 py-0.5 rounded-md border text-[10px] font-bold ${DH.RISK_CLS[m.minRiskLvlCd]}">${DH.code('STTN_CD', m.sttnCd)} · ${DH.code('RISK_LVL_CD', m.minRiskLvlCd)} 이상</span>`).join('') || '<span class="text-[11px] text-slate-500">매핑 없음</span>'}</div>
          </div>
        </div>`,
        { overlay: 'fixed inset-0 flex items-center justify-center bg-black/40 backdrop-blur-xs p-4 text-xs' },
      );
    } catch (e) {
      DH.fail(e);
    }
  }

  async function form(s) {
    const sop = s ? (await DH.get('/api/sopCheck/list', { sopMngNo: s.sopMngNo })).data : null;
    const items = sop ? sop.items.map((i) => ({ ...i })) : [{ artclCn: '', esntlYn: 'Y' }];
    const itemsHtml = () =>
      items
        .map(
          (i, idx) => `
      <div class="flex items-center gap-2" data-row="${idx}">
        <span class="w-5 text-center font-bold text-slate-500">${idx + 1}</span>
        <input data-art="${idx}" value="${DH.esc(i.artclCn)}" placeholder="체크리스트 항목" class="flex-1 px-3 py-2 border border-gray-200 rounded-lg text-xs outline-none focus:border-blue-500">
        <label class="flex items-center gap-1 text-[11px] text-gray-600 shrink-0"><input type="checkbox" data-ess="${idx}" ${i.esntlYn === 'Y' ? 'checked' : ''} class="accent-slate-800">필수</label>
        <button type="button" data-del="${idx}" class="text-gray-500 hover:text-red-700 px-1 cursor-pointer">✕</button>
      </div>`,
        )
        .join('');
    const entry = DH.form({
      title: s ? 'SOP 수정' : 'SOP 등록',
      width: 'w-[620px]',
      fields: [
        { name: 'sopNm', label: 'SOP명', required: true, value: s ? s.sopNm : '' },
        {
          name: 'sttnCd',
          label: '상황 유형',
          type: 'select',
          value: s ? s.sttnCd : '01',
          options: DH.options('STTN_CD', { all: '' }),
        },
        {
          name: 'minRiskLvlCd',
          label: '적용 등급(이상)',
          type: 'select',
          value: s ? s.minRiskLvlCd : '02',
          options: DH.options('RISK_LVL_CD', { all: '', exclude: ['00'] }),
        },
        { name: 'prrtyRnkyRnk', label: '우선순위', type: 'number', value: s ? s.prrtyRnkyRnk : 1 },
        {
          name: 'aplcnBgngYmd',
          label: '적용시작일자',
          placeholder: 'YYYYMMDD',
          value: s ? s.aplcnBgngYmd : DH.ymd().replace(/-/g, ''),
        },
        { name: 'aplcnEndYmd', label: '적용종료일자', placeholder: 'YYYYMMDD', value: s ? s.aplcnEndYmd : '99991231' },
        {
          name: 'useYn',
          label: '사용여부',
          type: 'select',
          value: s ? s.useYn : 'Y',
          options: '<option value="Y">사용</option><option value="N">사용안함</option>',
        },
        { name: 'sopExpln', label: 'SOP설명', type: 'textarea', value: s ? s.sopExpln : '' },
        {
          html: `<div class="space-y-2 pt-2 border-t border-gray-100"><div class="flex items-center justify-between"><span class="font-bold text-xs text-gray-700">체크리스트 항목</span><button type="button" data-add class="text-blue-600 hover:text-blue-800 text-[11px] font-bold cursor-pointer">+ 항목 추가</button></div><div class="space-y-2" data-items>${itemsHtml()}</div></div>`,
        },
      ],
      onSubmit: async (v, el) => {
        sync(el);
        const list = items.filter((i) => i.artclCn.trim());
        if (!list.length) throw new Error('체크리스트 항목을 1개 이상 입력하세요.');
        const saved = (
          await DH.post('/api/sop/save', {
            ...v,
            sopMngNo: s ? s.sopMngNo : null,
            prrtyRnkyRnk: Number(v.prrtyRnkyRnk || 1),
            items: list.map((i, idx) => ({
              chklstNo: i.chklstNo || null,
              stepSn: idx + 1,
              artclCn: i.artclCn.trim(),
              esntlYn: i.esntlYn,
            })),
          })
        ).data;
        DH.toast('SOP를 저장했습니다.');
        selected = saved.sopMngNo;
        search();
      },
    });
    const box = entry.el.querySelector('[data-items]');
    const sync = (el) =>
      el.querySelectorAll('[data-art]').forEach((inp) => {
        const idx = Number(inp.dataset.art);
        items[idx].artclCn = inp.value;
        items[idx].esntlYn = el.querySelector(`[data-ess="${idx}"]`).checked ? 'Y' : 'N';
      });
    const bind = () =>
      box.querySelectorAll('[data-del]').forEach((b) =>
        b.addEventListener('click', () => {
          sync(entry.el);
          items.splice(Number(b.dataset.del), 1);
          box.innerHTML = itemsHtml();
          bind();
        }),
      );
    entry.el.querySelector('[data-add]').addEventListener('click', () => {
      sync(entry.el);
      items.push({ artclCn: '', esntlYn: 'N' });
      box.innerHTML = itemsHtml();
      bind();
    });
    bind();
  }

  $('btn-new')?.addEventListener('click', () => form(null));
  $('btn-edit')?.addEventListener('click', () => {
    const s = rows.find((r) => r.sopMngNo === selected);
    if (!s) return DH.toast('수정할 SOP를 목록에서 선택하세요.', 'error');
    form(s);
  });
  $('btn-search').addEventListener('click', search);
  $('btn-reset').addEventListener('click', () => {
    ['f-type', 'f-risk', 'f-use'].forEach((id) => ($(id).value = ''));
    search();
  });
  search();
});
