DH.ready(() => {
  const $ = (id) => document.getElementById(id);
  let rows = [];
  let selected = null;
  let zones = [];
  $('f-oper').innerHTML =
    '<option value="">전체</option><option value="Y">운영중</option><option value="N">운영중지</option>';

  async function search() {
    try {
      rows = (
        await DH.get('/api/device/list', {
          dvcMngNo: $('f-no').value.trim(),
          prkMngId: $('f-lot').value,
          operYn: $('f-oper').value,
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
        { cls: 'py-3.5 px-6 font-medium font-mono', render: (d) => d.dvcMngNo },
        {
          cls: 'py-3.5 px-6 text-gray-600',
          render: (d) =>
            `${DH.esc(DH.shortLot(d.pkltNm))} <span class="text-gray-500">${DH.esc(DH.shortZone(d.zoneNm))}</span>`,
        },
        { render: (d) => DH.esc(d.dvcNm) },
        { render: (d) => DH.code('DVC_TYPE_CD', d.dvcTypeCd) },
        { render: (d) => DH.esc(d.mkrNm || '-') },
        { render: (d) => DH.esc(d.srlno || '-') },
        { render: (d) => (d.operYn === 'Y' ? '운영중' : '<span class="text-gray-500">운영중지</span>') },
      ],
      {
        rowKey: 'dvcMngNo',
        selectedKey: selected,
        onRow: (d) => {
          selected = selected === d.dvcMngNo ? null : d.dvcMngNo;
          render();
        },
      },
    );
  }

  function form(d) {
    const edit = !!d;
    DH.form({
      title: edit ? '인프라 정보 수정' : '인프라 정보 등록',
      fields: [
        {
          name: 'dvcMngNo',
          label: '장치관리번호',
          value: edit ? d.dvcMngNo : '',
          readonly: true,
          placeholder: '등록 시 자동 생성',
        },
        {
          name: 'zoneId',
          label: '설치 구역',
          type: 'select',
          required: true,
          readonly: edit,
          value: edit ? d.zoneId : '',
          options: zones
            .map((z) => `<option value="${z.zoneId}">${DH.esc(DH.shortLot(z.pkltNm))} ${DH.esc(DH.shortZone(z.zoneNm))}</option>`)
            .join(''),
        },
        {
          name: 'dvcTypeCd',
          label: '장치유형',
          type: 'select',
          required: true,
          readonly: edit,
          value: edit ? d.dvcTypeCd : '01',
          options: DH.options('DVC_TYPE_CD', { all: '' }),
        },
        { name: 'dvcNm', label: '장치명', required: true, readonly: edit, value: edit ? d.dvcNm : '' },
        { name: 'mkrNm', label: '제조사명', value: edit ? d.mkrNm : '' },
        { name: 'mdlNm', label: '모델명', value: edit ? d.mdlNm : '' },
        { name: 'srlno', label: '시리얼번호', value: edit ? d.srlno : '' },
        { name: 'instlLocExpln', label: '설치위치', value: edit ? d.instlLocExpln : '' },
        { name: 'instlYmd', label: '설치일자', placeholder: 'YYYYMMDD', value: edit ? d.instlYmd : '' },
        { name: 'ipAddr', label: 'IP주소', value: edit ? d.ipAddr : '' },
        {
          name: 'operYn',
          label: '운영여부',
          type: 'select',
          value: edit ? d.operYn : 'Y',
          options: '<option value="Y">운영중</option><option value="N">운영중지</option>',
        },
      ],
      onSubmit: async (v) => {
        const body = edit
          ? { ...d, ...v, dvcMngNo: d.dvcMngNo, zoneId: d.zoneId, dvcTypeCd: d.dvcTypeCd, dvcNm: d.dvcNm }
          : { ...v, dvcMngNo: null };
        const saved = (await DH.post('/api/device/save', body)).data;
        DH.toast(`${saved.dvcMngNo} 장치 정보를 저장했습니다.`);
        selected = saved.dvcMngNo;
        search();
      },
    });
  }

  $('btn-new')?.addEventListener('click', () => form(null));
  $('btn-edit')?.addEventListener('click', () => {
    const d = rows.find((r) => r.dvcMngNo === selected);
    if (!d) return DH.toast('수정할 장치를 목록에서 선택하세요.', 'error');
    form(d);
  });
  $('btn-search').addEventListener('click', search);
  $('btn-reset').addEventListener('click', () => {
    ['f-no', 'f-lot', 'f-oper'].forEach((id) => ($(id).value = ''));
    search();
  });
  DH.get('/api/zone/list').then((r) => (zones = r.data));
  DH.get('/api/parking/list').then((r) => {
    $('f-lot').innerHTML =
      '<option value="">전체</option>' +
      r.data.map((l) => `<option value="${l.prkMngId}">${DH.esc(DH.shortLot(l.pkltNm))}</option>`).join('');
  });
  search();
});
