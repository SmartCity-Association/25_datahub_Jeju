(function () {
    const DH = window.DH;

    DH.parkingDetail = {
        async open(prkMngId) {
            let d;
            try {
                d = (await DH.get('/api/parking/view', { prkMngId })).data;
            } catch (e) {
                return DH.fail(e);
            }
            const p = d.parking;
            const name = DH.shortLot(p.pkltNm);
            const chgrCls = {
                1: 'text-red-700 font-bold',
                4: 'text-red-700 font-bold',
                5: 'text-amber-700 font-bold',
                3: 'text-blue-600 font-medium',
                2: 'text-emerald-700',
            };
            const openEvents = (d.recentEvents || []).filter((h) => h.prcsSttsCd === '01' || h.prcsSttsCd === '02');
            const zoneStat = (z) => {
                const list = (d.recentEvents || []).filter((h) => h.zoneId === z.zoneId);
                const open = openEvents.filter((h) => h.zoneId === z.zoneId);
                const level = open.reduce((m, h) => (h.riskLvlCd > m ? h.riskLvlCd : m), '00');
                return { total: list.length, open: open.length, level };
            };
            const comm = (dv) =>
                dv.operYn !== 'Y'
                    ? ['운영중지', 'text-slate-500']
                    : dv.lastRcptnDt
                        ? ['정상', 'text-emerald-700']
                        : ['수신대기', 'text-amber-700 font-bold'];

            const html = `
<div class="bg-white rounded-2xl shadow-2xl border border-gray-200 w-full max-w-5xl overflow-hidden flex flex-col">
  <div class="bg-blue-600 px-6 py-3.5 text-white flex items-center justify-between shadow-md">
    <div class="flex items-center gap-2">
      <span class="text-base font-bold tracking-tight">주차장 상세보기</span>
      <span class="text-blue-50 font-normal text-sm">- ${DH.esc(name)}</span>
    </div>
    <button data-close aria-label="닫기" class="p-1 rounded-lg hover:bg-blue-700 text-blue-50 hover:text-white transition-colors cursor-pointer">
      <i data-lucide="x" class="w-[18px] h-[18px]"></i>
    </button>
  </div>

  <div class="p-6 space-y-6 overflow-y-auto max-h-[80vh]">
    
    <div>
      <div class="flex items-center justify-between mb-2">
        <h4 class="font-bold text-gray-900 text-xs">주차장 기본 요약</h4>
      </div>
      <div class="bg-slate-50 rounded-xl p-4 border border-slate-200/80 grid grid-cols-2 sm:grid-cols-4 gap-3">
        <div><p class="text-gray-500 font-medium text-[11px]">주차장명</p><p class="font-bold text-gray-900 text-sm mt-0.5 truncate">${DH.esc(name)}</p></div>
        <div><p class="text-gray-500 font-medium text-[11px]">관리 ID</p><p class="font-bold text-gray-700 text-sm mt-0.5 break-keep leading-snug">${p.prkMngId}</p></div>
        <div><p class="text-gray-500 font-medium text-[11px]">관리주체</p><p class="font-bold text-gray-700 text-sm mt-0.5 break-keep leading-snug">${DH.esc(p.mnathNm)}</p></div>
        <div><p class="text-gray-500 font-medium text-[11px]">요금구분</p><p class="font-bold text-gray-700 text-sm mt-0.5 break-keep leading-snug">${DH.esc(p.prkChrgSeNm || '-')}</p></div>
        <div class="col-span-2 sm:col-span-4 pt-2 border-t border-slate-200/60 flex items-center gap-1.5 text-gray-600">
          <i data-lucide="map-pin" class="w-[13px] h-[13px] text-blue-600 shrink-0"></i>
          <span class="font-medium text-[11px] truncate">${DH.esc(p.rdnmadrNm || '-')}</span>
        </div>
      </div>
    </div>

  <div>
  <h4 class="font-bold text-gray-900 text-xs mb-2">구역별 위험 및 이벤트 현황</h4>

  <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-3">
    ${
                d.zones?.length
                    ? d.zones
                        .map((z) => {
                            const st = zoneStat(z);
                            return `
                <div class="bg-white p-3.5 rounded-xl border border-slate-200 shadow-sm flex flex-col justify-between">
                  <div>
                    <div class="flex items-start justify-between gap-2 mb-1">
                      <span class="font-bold text-gray-800 text-xs leading-snug line-clamp-2">
                        ${DH.esc(DH.shortZone(z.zoneNm))}
                      </span>
                      ${DH.risk(st.level, 'sm')}
                    </div>
                    <p class="font-mono text-[10px] text-gray-500 truncate mt-0.5">
                      ${DH.esc(z.zoneId)} · ${DH.code('ZONE_SE_CD', z.zoneSeCd)}
                    </p>
                  </div>
                  <div class="mt-3 pt-2 border-t border-gray-100 flex justify-between text-[11px]">
                    <span class="text-gray-500">최근 이벤트: <strong class="text-red-700">${st.total}건</strong></span>
                    <span class="text-gray-500">진행이벤트: <strong class="text-blue-600">${st.open}건</strong></span>
                  </div>
                </div>`;
                        })
                        .join('')
                    : `
          <div class="col-span-full text-center text-gray-500 py-6">
            등록된 구역 정보가 없습니다.
          </div>
        `
            }
  </div>
</div>
    
    <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
      
    <div>
      <h4 class="font-bold text-gray-900 text-xs mb-2">충전기 현황</h4>
      <div class="border border-gray-200 rounded-lg overflow-hidden shadow-sm bg-white">
        <table class="w-full text-center border-collapse table-fixed">
          <thead>
            <tr class="bg-slate-700 text-white font-medium text-[10px]">
              <th scope="col" class="py-2 px-2 text-left pl-3 w-[26%]">구역</th>
              <th scope="col" class="py-2 px-2 w-[28%]">충전기관리번호</th>
              <th scope="col" class="py-2 px-2 w-[18%]">충전기 상태</th>
              <th scope="col" class="py-2 px-2 w-[28%]">상태갱신일시</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-gray-100 text-[11px] bg-white">${
                    d.chargers.length
                        ? d.chargers
                            .map(
                                (c) => `
                  <tr class="hover:bg-slate-50">
                    <td class="py-2 px-2 text-left pl-3 text-gray-800 break-keep leading-tight">${DH.esc(DH.shortZone(c.zoneNm))}</td>
                    <td class="py-2 px-2 font-mono text-gray-800">${DH.esc(c.chgrMngNo)}</td>
                    <td class="py-2 px-2 ${chgrCls[c.chgrSttsCd] || ''}">${DH.code('CHGR_STTS_CD', c.chgrSttsCd)}</td>
                    <td class="py-2 px-2 text-gray-500 font-mono text-[10px]">${DH.dt(c.sttsUpdDt)}</td>
                    
                  </tr>`,
                            )
                            .join('')
                        : '<tr><td colspan="4" class="py-4 text-gray-500 text-center">등록된 충전기 정보가 없습니다.</td></tr>'
                }</tbody>
        </table>
      </div>
    </div>

      <div>
        <h4 class="font-bold text-gray-900 text-xs mb-2">연계 장치 현황</h4>
        <div class="border border-gray-200 rounded-lg overflow-hidden shadow-sm bg-white">
          <table class="w-full text-center border-collapse table-fixed">
            <thead>
              <tr class="bg-slate-700 text-white font-medium text-[10px]">
                <th scope="col" class="py-2 px-2 text-left pl-3 w-[24%]">구역</th>
                <th scope="col" class="py-2 px-2 w-[24%]">장치관리번호</th>
                <th scope="col" class="py-2 px-2 w-[16%]">유형</th>
                <th scope="col" class="py-2 px-2 w-[12%]">통신</th>
                <th scope="col" class="py-2 px-2 w-[24%]">최종수신</th>
              </tr>
            </thead>
            <tbody class="divide-y divide-gray-100 text-[11px]">${
                d.devices.length
                    ? d.devices
                        .map((dv) => {
                            const [label, cls] = comm(dv);
                            return `
              <tr class="hover:bg-slate-50">
                <td class="py-2 px-2 text-left pl-3 text-gray-800 font-medium break-keep leading-tight">${DH.esc(DH.shortZone(dv.zoneNm))}</td>
                <td class="py-2 px-2 font-mono text-gray-600 break-all leading-tight">${DH.esc(dv.dvcMngNo)}</td>
                <td class="py-2 px-2 text-gray-700 break-keep leading-tight">${DH.code('DVC_TYPE_CD', dv.dvcTypeCd)}</td>
                <td class="py-2 px-2 ${cls}">${label}</td>
                <td class="py-2 px-2 text-gray-500 font-mono text-[10px] leading-tight whitespace-nowrap">${dv.lastRcptnDt ? DH.dt(dv.lastRcptnDt).replace(' ', '<br/>') : '-'}</td>
              </tr>`;
                        })
                        .join('')
                    : '<tr><td colspan="5" class="py-4 text-gray-500 text-center">등록된 장치가 없습니다.</td></tr>'
            }
            </tbody>
          </table>
        </div>
      </div>

    </div>

    <div>
      <div class="flex items-center justify-between mb-2">
        <h4 class="font-bold text-gray-900 text-xs">이벤트 이력</h4>
        <span class="text-[10px] text-gray-500">※ 최근 10건, 전체 이력은 최종 이벤트 관리에서 조회</span>
      </div>
      <div class="border border-gray-200 rounded-lg overflow-hidden shadow-sm">
        <table class="w-full text-center border-collapse">
          <thead>
            <tr class="bg-slate-700 text-white font-medium text-[10px]">
              <th scope="col" class="py-2 px-2 w-[22%]">발생일시</th>
              <th scope="col" class="py-2 px-2 text-left pl-3 w-[28%]">구역</th>
              <th scope="col" class="py-2 px-2 w-[18%]">상황유형</th>
              <th scope="col" class="py-2 px-2 w-[12%]">위험단계</th>
              <th scope="col" class="py-2 px-2 w-[10%]">처리상태</th>
              <th scope="col" class="py-2 px-2 w-[10%]">기능</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-gray-100 text-[11px] bg-white">${
                d.recentEvents.length
                    ? d.recentEvents
                        .map(
                            (h) => `
            <tr class="hover:bg-slate-50">
              <td class="py-2 px-2 text-gray-500 font-mono text-[10px] whitespace-nowrap">${DH.dt(h.ocrnDt)}</td>
              <td class="py-2 px-2 text-left pl-3 text-gray-800 font-medium break-keep leading-tight">${DH.esc(DH.shortZone(h.zoneNm))}</td>
              <td class="py-2 px-2 text-gray-800 font-medium">${DH.esc(h.sttnNm)}</td>
              <td class="py-2 px-2">${DH.risk(h.riskLvlCd, 'sm')}</td>
              <td class="py-2 px-2 text-gray-700">${DH.status(h.prcsSttsCd)}</td>
              <td class="py-2 px-2"><button data-evt="${h.fnlevtNo}" class="bg-blue-600 hover:bg-blue-700 text-white px-2.5 py-1 rounded text-[10px] font-semibold transition-colors inline-flex items-center gap-0.5 cursor-pointer">상세보기 <i data-lucide="external-link" class="w-2.5 h-2.5"></i></button></td>
            </tr>`,
                        )
                        .join('')
                    : '<tr><td colspan="6" class="py-6 text-gray-500 text-center">최근 발생한 이벤트 이력이 없습니다.</td></tr>'
            }</tbody>
        </table>
      </div>
      <p class="text-[10px] text-gray-500 mt-1.5 pl-1">※ 운영기관 연락처는 이벤트 상세보기에서 확인</p>
    </div>

  </div>

  <div class="bg-slate-50 px-6 py-3 border-t border-gray-200 flex justify-end">
    <button data-close class="px-5 py-1.5 bg-slate-500 hover:bg-slate-600 text-white rounded-lg font-semibold text-xs shadow-sm transition-colors cursor-pointer">닫기</button>
  </div>
</div>`;

            const entry = DH.modal.open(html, {
                overlay: 'fixed inset-0 bg-black/50 backdrop-blur-sm flex items-center justify-center p-4 font-sans text-xs',
            });

            entry.el
                .querySelectorAll('[data-evt]')
                .forEach((b) => b.addEventListener('click', () => DH.eventDetail.open(Number(b.dataset.evt))));
        },
    };
})();
