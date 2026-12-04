(function () {
  const DH = window.DH;

  function markerHtml(lot, selected) {
    const name = DH.esc(DH.shortLot(lot.pkltNm));
    const risk = lot.currentRiskLvlCd || '00';
    if (risk >= '03') {
      const c =
        risk === '04'
          ? ['bg-red-500/20', 'bg-red-500/25', 'bg-red-400/40', 'bg-red-600', 'border-red-600 text-red-700']
          : [
              'bg-orange-500/20',
              'bg-orange-500/25',
              'bg-orange-400/40',
              'bg-orange-500',
              'border-orange-500 text-orange-700',
            ];
      return `<div class="relative flex items-center justify-center cursor-pointer select-none" style="width:0;height:0">
        <div class="absolute w-24 h-24 rounded-full ${c[0]} animate-ping opacity-75"></div>
        <div class="absolute w-20 h-20 rounded-full ${c[1]}"></div>
        <div class="absolute w-14 h-14 rounded-full ${c[2]}"></div>
        <div class="relative z-10 w-5 h-5 rounded-full ${c[3]} border-2 border-white shadow-md"></div>
        <div class="absolute top-4 z-20 bg-white border ${c[4]} font-bold px-2 py-0.5 rounded-md text-[11px] shadow-sm tracking-tight whitespace-nowrap">${name} · ${DH.code('RISK_LVL_CD', risk)}</div>
      </div>`;
    }
    const pill = selected
      ? 'bg-blue-600 text-white border-blue-700 ring-2 ring-blue-300'
      : 'bg-white text-gray-900 border-gray-300 hover:bg-gray-50';
    const dot = selected ? 'bg-white' : risk === '00' ? 'bg-blue-600' : DH.RISK_DOT[risk];
    return `<div class="relative cursor-pointer select-none" style="width:0;height:0">
      <svg class="absolute" style="left:-13px;top:-34px" width="26" height="34" viewBox="0 0 26 34"><path d="M13 0C5.8 0 0 5.8 0 13c0 9.7 13 21 13 21s13-11.3 13-21C26 5.8 20.2 0 13 0z" fill="${selected ? '#2563EB' : '#3B82F6'}" stroke="#fff" stroke-width="2"/><circle cx="13" cy="13" r="4.5" fill="#fff"/></svg>
      <div class="absolute -translate-x-1/2 px-2.5 py-1 text-[11px] font-bold rounded-full border shadow-md flex items-center gap-1.5 whitespace-nowrap transition-all ${pill}" style="top:-66px">
        <span class="w-2 h-2 rounded-full ${dot}"></span>${name}
      </div>
    </div>`;
  }

  DH.lotMap = async (el, { onSelect } = {}) => {
    let cfg = { vworldKey: '', vworldLayer: 'Base', centerLat: 33.4868, centerLng: 126.4761, zoom: 16 };
    const res = await DH.get('/api/map/config').catch(() => null);
    if (res) cfg = res.data;
    const map = L.map(el, { zoomControl: false, attributionControl: true }).setView(
      [cfg.centerLat, cfg.centerLng],
      cfg.zoom,
    );
    const ZoomControl = L.Control.Zoom.extend({
      _createButton(html, title, className, container, fn) {
        const button = L.DomUtil.create('button', className, container);
        button.type = 'button';
        button.innerHTML = html;
        button.title = title;
        button.setAttribute('aria-label', title);
        L.DomEvent.disableClickPropagation(button);
        L.DomEvent.on(button, 'click', L.DomEvent.stop);
        L.DomEvent.on(button, 'click', fn, this);
        L.DomEvent.on(button, 'click', this._refocusOnMap, this);
        return button;
      },
    });
    new ZoomControl({ position: 'bottomright', zoomInTitle: '확대', zoomOutTitle: '축소' }).addTo(map);
    const note = document.createElement('div');
    note.className =
      'absolute left-3 bottom-3 z-[500] bg-white/90 border border-gray-200 rounded-lg px-2.5 py-1 text-[10px] text-gray-500 shadow-sm hidden';
    el.appendChild(note);
    if (cfg.vworldKey) {
      const ext = cfg.vworldLayer === 'Satellite' ? 'jpeg' : 'png';
      let errors = 0;
      L.tileLayer(`https://api.vworld.kr/req/wmts/1.0.0/${cfg.vworldKey}/${cfg.vworldLayer}/{z}/{y}/{x}.${ext}`, {
        minZoom: 6,
        maxZoom: 19,
        attribution: '© V-World (국토교통부)',
      })
        .on('tileerror', () => {
          if (++errors === 3) {
            note.textContent = 'V-World 타일 로드 실패 (인증키/도메인 확인)';
            note.classList.remove('hidden');
          }
        })
        .addTo(map);
    } else {
      el.classList.add('bg-slate-100');
      note.textContent = 'V-World 인증키 미설정';
      note.classList.remove('hidden');
    }
    const markers = {};
    let selected = null;
    let lots = [];
    let fitted = false;

    function draw() {
      Object.values(markers).forEach((m) => m.remove());
      lots
        .filter((l) => l.lat && l.lot)
        .forEach((l) => {
          const risk = l.currentRiskLvlCd || '00';
          const m = L.marker([Number(l.lat), Number(l.lot)], {
            icon: L.divIcon({ className: '', html: markerHtml(l, l.prkMngId === selected), iconSize: [0, 0] }),
            zIndexOffset: risk >= '03' ? 1000 : l.prkMngId === selected ? 500 : 0,
          }).addTo(map);
          m.on('click', () => onSelect && onSelect(l));
          markers[l.prkMngId] = m;
        });
      if (!fitted && lots.length) {
        const pts = lots.filter((l) => l.lat && l.lot).map((l) => [Number(l.lat), Number(l.lot)]);
        if (pts.length > 1) map.fitBounds(pts, { padding: [90, 90], maxZoom: 17 });
        fitted = true;
      }
    }

    return {
      update(list, sel) {
        lots = list;
        selected = sel;
        draw();
      },
      focus(lot) {
        selected = lot.prkMngId;
        draw();
        map.setView([Number(lot.lat), Number(lot.lot)], 18, { animate: true });
      },
      resize() {
        map.invalidateSize();
      },
    };
  };
})();
