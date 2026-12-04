DH.ready(() => {
  const $ = (id) => document.getElementById(id);
  $('f-type').innerHTML = DH.options('LINK_DATA_TYPE_CD');
  $('f-status').innerHTML = DH.options('LINK_STTS_CD');
  const statusCls = { '01': 'text-emerald-700', '02': 'text-red-700 font-bold', '03': 'text-amber-700 font-bold', '04': 'text-orange-700 font-bold' };

  async function search() {
    try {
      const r = await DH.get('/api/link/list', {
        linkDataTypeCd: $('f-type').value,
        linkInfoNm: $('f-name').value.trim(),
        linkSttsCd: $('f-status').value,
      });
      DH.rows($('rows'), r.data, [
        { render: (l) => DH.code('LINK_DATA_TYPE_CD', l.linkDataTypeCd) },
        {
          cls: 'py-3.5 px-6 text-gray-600',
          render: (l) =>
            `${DH.esc(l.linkInfoNm)}${l.errCn ? `<div class="text-[10px] text-red-700 mt-0.5">${DH.esc(l.errCn)}</div>` : ''}`,
        },
        { render: (l) => DH.code('LINK_INFO_SE_CD', l.linkInfoSeCd) },
        { render: (l) => DH.code('LINK_MTHD_CD', l.linkMthdCd) },
        { render: (l) => DH.esc(l.pvsnInstNm || '-') },
        { render: (l) => DH.cycle(l.collCycMin) },
        {
          render: (l) =>
            `<span class="${statusCls[l.linkSttsCd] || ''}">${DH.code('LINK_STTS_CD', l.linkSttsCd)}</span>`,
        },
        { cls: 'py-3.5 px-6 text-gray-500 font-mono', render: (l) => DH.dt(l.mdfcnDt) },
      ]);
    } catch (e) {
      DH.fail(e);
    }
  }
  $('btn-search').addEventListener('click', search);
  $('btn-reset').addEventListener('click', () => {
    ['f-type', 'f-name', 'f-status'].forEach((id) => ($(id).value = ''));
    search();
  });
  search();
  setInterval(search, 10000);
});
