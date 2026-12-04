DH.ready(() => {
  const $ = (id) => document.getElementById(id);
  async function search() {
    try {
      const r = await DH.get('/api/parking/list', {
        prkMngId: $('f-no').value.trim(),
        pkltNm: $('f-name').value.trim(),
        rdnmadrNm: $('f-addr').value.trim(),
      });
      DH.rows($('rows'), r.data, [
        { cls: 'py-3.5 px-6 font-medium font-mono', render: (p) => p.prkMngId },
        { cls: 'py-3.5 px-6 text-gray-600', render: (p) => DH.esc(DH.shortLot(p.pkltNm)) },
        { render: (p) => DH.num(p.prkCmprtCo) },
        { render: (p) => DH.num(p.prkPosblCmprtCo) },
        { render: (p) => DH.esc(p.rdnmadrNm || '-') },
        {
          render: (p) =>
            `<button data-view="${p.prkMngId}" class="px-4 py-2 bg-slate-800 text-white rounded-lg text-xs font-medium hover:bg-slate-900 transition-colors shadow-xs cursor-pointer">상세보기</button>`,
        },
      ]);
      $('rows')
        .querySelectorAll('[data-view]')
        .forEach((b) => b.addEventListener('click', () => DH.parkingDetail.open(b.dataset.view)));
    } catch (e) {
      DH.fail(e);
    }
  }
  $('btn-search').addEventListener('click', search);
  $('btn-reset').addEventListener('click', () => {
    ['f-no', 'f-name', 'f-addr'].forEach((id) => ($(id).value = ''));
    search();
  });
  search();
});
