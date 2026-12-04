(function () {
  const DH = window.DH;
  const LEVELS = ['02', '03', '04'];
  const AXIS = '#64748B';
  const GRID = '#F1F5F9';

  function axis(v, steps = 6) {
    const top = Math.max(1, Math.ceil(v));
    if (top <= steps) return { max: top, ticks: top };
    const raw = top / steps;
    const mag = Math.pow(10, Math.floor(Math.log10(raw)));
    const step = [1, 2, 5, 10].map((m) => m * mag).find((s) => s >= raw);
    return { max: step * steps, ticks: steps };
  }

  function yGrid({ max, ticks }, x0, x1, top, height, labelX, anchor = 'end') {
    let svg = '';
    for (let i = 0; i <= ticks; i++) {
      const y = top + height - (height * i) / ticks;
      svg += `<line x1="${x0}" x2="${x1}" y1="${y}" y2="${y}" stroke="${GRID}" stroke-dasharray="3 3"/>`;
      svg += `<text x="${labelX}" y="${y + 4}" text-anchor="${anchor}" font-size="11" fill="${AXIS}">${(max * i) / ticks}</text>`;
    }
    return svg;
  }

  function tooltip(el) {
    let tip = el.querySelector('.dh-tip');
    if (!tip) {
      tip = document.createElement('div');
      tip.className =
        'dh-tip pointer-events-none absolute z-10 hidden rounded-lg bg-[#1E293B] px-3 py-2 text-[12px] text-white shadow-lg whitespace-nowrap';
      el.appendChild(tip);
    }
    el.style.position = 'relative';
    el.querySelectorAll('[data-tip]').forEach((n) => {
      n.addEventListener('mousemove', (e) => {
        const r = el.getBoundingClientRect();
        tip.innerHTML = n.dataset.tip;
        tip.classList.remove('hidden');
        tip.style.left = Math.min(e.clientX - r.left + 12, r.width - tip.offsetWidth - 4) + 'px';
        tip.style.top = e.clientY - r.top - tip.offsetHeight - 8 + 'px';
      });
      n.addEventListener('mouseleave', () => tip.classList.add('hidden'));
    });
  }

  DH.stackedBars = (el, rows, { height, showTotal = true } = {}) => {
    const w = Math.max(el.clientWidth || 320, 240);
    const h = height || el.clientHeight || 300;
    const padL = 32,
      padR = 10,
      padT = 26,
      padB = 26;
    const totals = rows.map((r) => LEVELS.reduce((s, k) => s + (r.byRisk[k] || 0), 0));
    const scale = axis(Math.max(...totals, 0));
    const max = scale.max;
    const plotW = w - padL - padR,
      plotH = h - padT - padB;
    const bw = plotW / Math.max(rows.length, 1);
    const barW = Math.max(3, bw * 0.6);
    let svg = `<svg width="${w}" height="${h}" viewBox="0 0 ${w} ${h}" style="display:block">`;
    svg += yGrid(scale, padL, w - padR, padT, plotH, padL - 8);
    svg += `<line x1="${padL}" x2="${w - padR}" y1="${padT + plotH}" y2="${padT + plotH}" stroke="#E2E8F0"/>`;
    const every = Math.ceil(rows.length / Math.max(1, Math.floor(plotW / 42)));
    rows.forEach((r, i) => {
      const x = padL + i * bw + (bw - barW) / 2;
      let y = padT + plotH;
      const tip = [`<b>${DH.esc(r.label)}</b>`]
        .concat(LEVELS.map((k) => `${DH.code('RISK_LVL_CD', k)} : ${r.byRisk[k] || 0}`))
        .join('<br>');
      LEVELS.forEach((k) => {
        const v = r.byRisk[k] || 0;
        if (!v) return;
        const bh = (plotH * v) / max;
        y -= bh;
        svg += `<rect x="${x}" y="${y}" width="${barW}" height="${bh}" fill="${DH.RISK_HEX[k]}" data-tip="${DH.esc(tip)}"/>`;
      });
      if (!totals[i])
        svg += `<rect x="${x}" y="${padT}" width="${barW}" height="${plotH}" fill="transparent" data-tip="${DH.esc(tip)}"/>`;
      if (showTotal && totals[i])
        svg += `<text x="${x + barW / 2}" y="${y - 8}" text-anchor="middle" font-size="12" font-weight="bold" fill="#1E293B">${totals[i]}</text>`;
      if (i % every === 0)
        svg += `<text x="${x + barW / 2}" y="${h - 8}" text-anchor="middle" font-size="11" fill="${AXIS}">${DH.esc(r.label)}</text>`;
    });
    el.innerHTML = svg + '</svg>';
    tooltip(el);
  };

  DH.riskLegend = (square = true) =>
    LEVELS.map((k) =>
      square
        ? `<span class="flex items-center gap-1.5"><span class="w-3 h-3 inline-block" style="background:${DH.RISK_HEX[k]}"></span>${DH.code('RISK_LVL_CD', k)}</span>`
        : `<span class="flex items-center gap-1"><i class="w-1.5 h-1.5 rounded-full" style="background:${DH.RISK_HEX[k]}"></i>${DH.code('RISK_LVL_CD', k)}</span>`,
    ).join('');

  DH.lineChart = (el, rows, { height, unit = '건', every = 2 } = {}) => {
    const w = Math.max(el.clientWidth || 300, 200);
    const h = height || el.clientHeight || 140;
    const padL = 30,
      padR = 8,
      padT = 22,
      padB = 18;
    const plotW = w - padL - padR,
      plotH = h - padT - padB;
    const scale = axis(Math.max(0, ...rows.flatMap((r) => LEVELS.map((k) => r.byRisk[k] || 0))), 4);
    const max = scale.max;
    const sx = (i) => padL + (i * plotW) / Math.max(rows.length - 1, 1);
    const sy = (v) => padT + plotH - (v / max) * plotH;
    let svg = `<svg width="${w}" height="${h}" viewBox="0 0 ${w} ${h}" style="display:block;overflow:visible">`;
    svg += `<text x="${padL - 6}" y="9" text-anchor="end" font-size="10" fill="${AXIS}">(${unit})</text>`;
    svg += yGrid(scale, padL, w - padR, padT, plotH, padL - 6);
    svg += `<line x1="${padL}" x2="${w - padR}" y1="${padT + plotH}" y2="${padT + plotH}" stroke="#E2E8F0"/>`;
    rows.forEach((r, i) => {
      if (i % every === 0)
        svg += `<text x="${sx(i)}" y="${h - 4}" text-anchor="middle" font-size="10" fill="${AXIS}">${DH.esc(r.label)}</text>`;
    });
    LEVELS.forEach((k) => {
      const pts = rows.map((r, i) => [sx(i), sy(r.byRisk[k] || 0)]);
      let d = `M${pts[0][0]},${pts[0][1]}`;
      for (let i = 1; i < pts.length; i++) {
        const [x0, y0] = pts[i - 1];
        const [x1, y1] = pts[i];
        const cx = (x0 + x1) / 2;
        d += ` C${cx},${y0} ${cx},${y1} ${x1},${y1}`;
      }
      svg += `<path d="${d}" fill="none" stroke="${DH.RISK_HEX[k]}" stroke-width="2" stroke-linecap="round"/>`;
    });
    rows.forEach((r, i) => {
      const total = LEVELS.reduce((s, k) => s + (r.byRisk[k] || 0), 0);
      const tip = [`<b>${DH.esc(r.label)}시</b>`]
        .concat(LEVELS.map((k) => `${DH.code('RISK_LVL_CD', k)} : ${r.byRisk[k] || 0}${unit}`))
        .join('<br>');
      svg += `<rect x="${sx(i) - plotW / rows.length / 2}" y="${padT}" width="${plotW / rows.length}" height="${plotH}" fill="transparent" data-tip="${DH.esc(tip)}"/>`;
      if (total)
        svg += `<circle cx="${sx(i)}" cy="${sy(Math.max(...LEVELS.map((k) => r.byRisk[k] || 0)))}" r="2.5" fill="#1E293B"/>`;
    });
    el.innerHTML = svg + '</svg>';
    tooltip(el);
  };

  DH.donut = (el, items, { size = 200 } = {}) => {
    const total = items.reduce((s, i) => s + i.value, 0);
    const r1 = 88,
      r0 = 52,
      c = size / 2;
    let angle = -Math.PI / 2;
    let svg = `<svg width="${size}" height="${size}" viewBox="0 0 ${size} ${size}">`;
    if (!total) {
      svg += `<circle cx="${c}" cy="${c}" r="${(r0 + r1) / 2}" fill="none" stroke="#E2E8F0" stroke-width="${r1 - r0}"/>`;
    }
    items.forEach((it) => {
      if (!it.value) return;
      const frac = it.value / total;
      const a0 = angle,
        a1 = angle + frac * Math.PI * 2;
      angle = a1;
      const large = a1 - a0 > Math.PI ? 1 : 0;
      const p = (r, a) => `${c + r * Math.cos(a)},${c + r * Math.sin(a)}`;
      const d =
        frac >= 0.9999
          ? `M${c},${c - r1} A${r1},${r1} 0 1 1 ${c - 0.01},${c - r1} L${c - 0.01},${c - r0} A${r0},${r0} 0 1 0 ${c},${c - r0} Z`
          : `M${p(r1, a0)} A${r1},${r1} 0 ${large} 1 ${p(r1, a1)} L${p(r0, a1)} A${r0},${r0} 0 ${large} 0 ${p(r0, a0)} Z`;
      svg += `<path d="${d}" fill="${it.color}" stroke="#ffffff" stroke-width="1.5" data-tip="${DH.esc(`${it.name} : ${it.value}건`)}"/>`;
      const mid = (a0 + a1) / 2,
        lr = r0 + (r1 - r0) * 0.55;
      if (frac >= 0.06)
        svg += `<text x="${c + lr * Math.cos(mid)}" y="${c + lr * Math.sin(mid)}" fill="${it.text}" text-anchor="middle" dominant-baseline="central" font-size="10" font-weight="500">${(frac * 100).toFixed(1)}%</text>`;
    });
    el.innerHTML = svg + '</svg>';
    tooltip(el);
  };

  DH.groupedBars = (el, rows, series, { height, max, unit = '' } = {}) => {
    const w = Math.max(el.clientWidth || 320, 240);
    const h = height || el.clientHeight || 160;
    const padL = 32,
      padR = 8,
      padT = 8,
      padB = 20;
    const plotW = w - padL - padR,
      plotH = h - padT - padB;
    const scale = max
      ? { max, ticks: 5 }
      : axis(Math.max(0, ...rows.flatMap((r) => series.map((s) => r.values[s.key] || 0))), 4);
    const gw = plotW / Math.max(rows.length, 1);
    const bw = Math.max(4, (gw * 0.7 - (series.length - 1) * 3) / series.length);
    const sy = (v) => padT + plotH - (Math.min(v, scale.max) / scale.max) * plotH;
    let svg = `<svg width="${w}" height="${h}" viewBox="0 0 ${w} ${h}" style="display:block">`;
    svg += yGrid(scale, padL, w - padR, padT, plotH, padL - 6);
    svg += `<line x1="${padL}" x2="${w - padR}" y1="${padT + plotH}" y2="${padT + plotH}" stroke="#E2E8F0"/>`;
    rows.forEach((r, i) => {
      const gx = padL + i * gw + (gw - (bw * series.length + (series.length - 1) * 3)) / 2;
      const tip =
        `<b>${DH.esc(r.label)}</b><br>` +
        series.map((s) => `${s.name} : ${r.values[s.key] ?? '-'}${r.values[s.key] == null ? '' : unit}`).join('<br>');
      series.forEach((s, j) => {
        const v = r.values[s.key];
        if (v === null || v === undefined) return;
        const x = gx + j * (bw + 3);
        svg += `<rect x="${x}" y="${sy(v)}" width="${bw}" height="${padT + plotH - sy(v)}" fill="${s.color}" rx="2"/>`;
      });
      svg += `<rect x="${padL + i * gw}" y="${padT}" width="${gw}" height="${plotH}" fill="transparent" data-tip="${DH.esc(tip)}"/>`;
      svg += `<text x="${padL + i * gw + gw / 2}" y="${h - 5}" text-anchor="middle" font-size="10" font-weight="500" fill="${AXIS}">${DH.esc(r.label)}</text>`;
    });
    el.innerHTML = svg + '</svg>';
    tooltip(el);
  };

  DH.pivotRisk = (list, keyName, keys, labelFn) => {
    const map = Object.fromEntries(keys.map((k) => [String(k), {}]));
    list.forEach((r) => {
      const k = String(r[keyName]);
      if (map[k]) map[k][r.riskLvlCd] = (map[k][r.riskLvlCd] || 0) + Number(r.cnt);
    });
    return keys.map((k) => ({ label: labelFn ? labelFn(k) : String(k), byRisk: map[String(k)] }));
  };
})();
