(function () {
  const DH = (window.DH = {});
  const codes = {};
  let codesReady;
  const listeners = [];

  DH.esc = (v) =>
    v === null || v === undefined
      ? ''
      : String(v).replace(
          /[&<>"']/g,
          (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' })[c],
        );

  const meta = (name) => document.querySelector(`meta[name="${name}"]`)?.content;

  let loggingOut = false;
  document.addEventListener('submit', (e) => {
    if (e.target.matches('form[action$="/logout"]')) loggingOut = true;
  });

  const loginRemain = Number(meta('dh-login-remain'));
  if (loginRemain > 0) {
    setTimeout(() => {
      const end = new Date(Date.now() + Math.min(loginRemain, 300) * 1000);
      const bar = document.createElement('div');
      bar.setAttribute('role', 'alert');
      bar.className = 'fixed top-3 left-1/2 -translate-x-1/2 z-[10002] px-4 py-2.5 rounded-lg text-xs font-semibold shadow-lg text-white bg-slate-800';
      bar.textContent = `${end.toTimeString().slice(0, 5)}에 보안 확인을 위해 화면을 새로고침합니다. 작성 중인 내용은 미리 저장하십시오.`;
      document.body.appendChild(bar);
    }, Math.max(0, loginRemain - 300) * 1000);
    setTimeout(() => {
      if (!loggingOut) window.location.reload();
    }, (loginRemain + 1) * 1000);
  }

  async function refreshCsrf() {
    const res = await fetch('/api/csrf');
    if (!res.ok) return false;
    const json = await res.json();
    document.querySelector('meta[name="_csrf"]')?.setAttribute('content', json.data.token);
    document.querySelector('meta[name="_csrf_header"]')?.setAttribute('content', json.data.headerName);
    return true;
  }

  async function request(method, url, body, retried) {
    const headers = body ? { 'Content-Type': 'application/json' } : {};
    const csrfHeader = meta('_csrf_header');
    if (method !== 'GET' && csrfHeader) headers[csrfHeader] = meta('_csrf');
    const res = await fetch(url, {
      method,
      headers,
      body: body ? JSON.stringify(body) : undefined,
    });
    if (res.status === 401) {
      if (!loggingOut) window.location.reload();
      throw Object.assign(new Error('로그인이 필요합니다.'), { status: 401 });
    }
    if (res.status === 403 && method !== 'GET' && !retried && csrfHeader) {
      if (await refreshCsrf()) return request(method, url, body, true);
      if (!loggingOut) window.location.reload();
      throw Object.assign(new Error('로그인이 필요합니다.'), { status: 401 });
    }
    let json = null;
    try {
      json = await res.json();
    } catch (e) {
      json = null;
    }
    if (!res.ok || (json && json.statusName === 'fail')) {
      const err = new Error((json && json.message) || `요청 실패 (${res.status})`);
      err.status = res.status;
      err.response = json;
      throw err;
    }
    return json;
  }
  DH.get = (url, params) => {
    const entries = Object.entries(params || {}).filter(([, v]) => v !== '' && v !== null && v !== undefined);
    return request('GET', url + (entries.length ? '?' + new URLSearchParams(entries) : ''));
  };
  DH.post = (url, body) => request('POST', url, body);

  DH.loadCodes = () => {
    if (!codesReady) {
      codesReady = DH.get('/api/sysCode/list').then((r) => {
        r.data.forEach((c) => (codes[c.cdGroupId] = codes[c.cdGroupId] || []).push(c));
        return codes;
      });
    }
    return codesReady;
  };
  DH.codes = (group) => codes[group] || [];
  DH.codeText = (group, cd) => {
    const found = (codes[group] || []).find((c) => c.cd === cd);
    return found ? found.cdNm : cd || '-';
  };
  DH.code = (group, cd) => DH.esc(DH.codeText(group, cd));
  DH.options = (group, { all = '전체', selected = '', exclude = [] } = {}) =>
    (all ? `<option value="">${all}</option>` : '') +
    DH.codes(group)
      .filter((c) => !exclude.includes(c.cd))
      .map((c) => `<option value="${DH.esc(c.cd)}" ${c.cd === selected ? 'selected' : ''}>${DH.esc(c.cdNm)}</option>`)
      .join('');

  DH.shortLot = (name) => (name || '').replace(/\s*공영주차장$/, '');
  DH.shortZone = (name) => (name || '').replace(/^.*공영주차장\s*/, '') || '-';
  DH.SENSORS = { VIDEO: '영상분석', SOUND: '음원분석', CO2: 'CO2감지' };
  DH.SENSOR_SHORT = { VIDEO: '영상', SOUND: '음원', CO2: 'CO2', CHARGER: '충전기', DEVICE: '장비' };
  DH.GRADE_CD = { NORMAL: '00', WATCH: '01', CAUTION: '02', WARNING: '03', CRITICAL: '04' };
  DH.STTN_STTS = { OPEN: '신규', UPDATED: '갱신', ACKNOWLEDGED: '확인', RESOLVED: '해결', CLOSED: '종료' };

  DH.RISK_CLS = {
    '00': 'bg-emerald-50 text-emerald-700 border-emerald-200',
    '01': 'bg-blue-50 text-blue-600 border-blue-200',
    '02': 'bg-amber-50 text-amber-700 border-amber-200',
    '03': 'bg-orange-50 text-orange-700 border-orange-200',
    '04': 'bg-red-50 text-red-700 border-red-200',
  };
  DH.RISK_DOT = {
    '00': 'bg-emerald-500',
    '01': 'bg-blue-500',
    '02': 'bg-amber-500',
    '03': 'bg-orange-500',
    '04': 'bg-red-600',
  };
  DH.RISK_HEX = { '00': '#10B981', '01': '#3B82F6', '02': '#FACC15', '03': '#F97316', '04': '#EF4444' };
  DH.RISK_HEAD = { '01': 'bg-blue-500', '02': 'bg-amber-500', '03': 'bg-orange-500', '04': 'bg-red-500' };

  DH.risk = (cd, size = 'md') => {
    const c = DH.GRADE_CD[cd] || cd || '00';
    const base =
      size === 'sm'
        ? 'px-2 py-0.5 rounded-md border text-[10px] font-bold'
        : 'inline-flex items-center px-2.5 py-0.5 rounded-md border text-xs font-bold';
    return `<span class="${base} ${DH.RISK_CLS[c] || 'bg-gray-50 text-gray-600 border-gray-200'}">${DH.code('RISK_LVL_CD', c)}</span>`;
  };
  DH.status = (cd) => DH.code('PRCS_STTS_CD', cd);
  DH.statusText = (cd) => DH.codeText('PRCS_STTS_CD', cd);

  const TD_CLS = 'py-3.5 px-6 font-medium';

  const pad = (n) => String(n).padStart(2, '0');
  DH.dt = (v, part) => {
    if (!v) return '-';
    const d = new Date(v);
    if (isNaN(d)) return v;
    const date = `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`;
    const time = `${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`;
    return part === 'time' ? time : part === 'date' ? date : `${date} ${time}`;
  };
  DH.ymd = (d = new Date()) => `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`;
  DH.addDays = (n, d = new Date()) => {
    const x = new Date(d);
    x.setDate(x.getDate() + n);
    return x;
  };
  DH.num = (v) => (v === null || v === undefined ? '-' : Number(v).toLocaleString('ko-KR'));
  DH.snapshotOf = (raws) => {
    const r = raws.find((x) => x.sensorKind === 'VIDEO') || raws.find((x) => x.sensorKind === 'SOUND');
    return r ? { raw: r, src: `/api/event/snapshot?sensorKind=${r.sensorKind}&evtNo=${r.evtNo}` } : null;
  };
  DH.loadSnapshots = (root) => {
    root.querySelectorAll('img[data-snapshot]').forEach((img) => {
      const box = img.closest('[data-snapshot-box]');
      const msg = box.querySelector('[data-snapshot-msg]');
      const fail = () => {
        (img.closest('a') || img).remove();
        msg.textContent = '스냅샷 없음';
      };
      const done = () => {
        if (!img.naturalWidth) return fail();
        (img.closest('a') || img).classList.remove('invisible');
        msg.remove();
      };
      if (img.complete) done();
      else {
        img.addEventListener('load', done);
        img.addEventListener('error', fail);
      }
    });
  };
  DH.hms = (sec) => {
    if (sec === null || sec === undefined || isNaN(sec)) return '-';
    sec = Math.max(0, Math.round(sec));
    return `${pad(Math.floor(sec / 3600))}:${pad(Math.floor((sec % 3600) / 60))}:${pad(sec % 60)}`;
  };
  DH.elapsed = (from, to) => (from ? ((to ? new Date(to) : new Date()) - new Date(from)) / 1000 : null);
  DH.min = (sec) => (sec === null || sec === undefined ? null : Math.round((Number(sec) / 60) * 10) / 10);
  DH.cycle = (min) => {
    if (min === null || min === undefined) return '-';
    if (min === 0) return '실시간';
    if (min < 60) return `${min}분`;
    if (min < 1440) return `${min / 60}시간`;
    if (min < 43200) return `${Math.round(min / 1440)}일`;
    return `${Math.round(min / 43200)}개월`;
  };

  DH.icons = () => {
    if (window.lucide) window.lucide.createIcons();
  };

  DH.rows = (tbody, rows, cols, opts = {}) => {
    const { emptyRows = 8, onRow, rowClass, selectedKey, rowKey, empty = '조회된 데이터가 없습니다.' } = opts;
    const html = rows
      .map((row, i) => {
        const selected = rowKey && selectedKey !== undefined && row[rowKey] === selectedKey;
        const cls = [
          'transition-colors',
          selected ? 'bg-slate-200' : 'hover:bg-slate-50/50',
          onRow ? 'cursor-pointer focus-visible:outline-2 focus-visible:outline-blue-500 focus-visible:-outline-offset-2' : '',
          rowClass ? rowClass(row) : '',
        ].join(' ');
        const tds = cols
          .map((c) => `<td class="${c.cls || TD_CLS}">${c.render ? c.render(row) : DH.esc(row[c.key] ?? '-')}</td>`)
          .join('');
        return `<tr data-i="${i}" class="${cls}"${onRow ? ` tabindex="0" data-kbd` : ''}>${tds}</tr>`;
      })
      .join('');
    const fillers = Math.max(0, emptyRows - rows.length);
    let fill = '';
    for (let i = 0; i < fillers; i++) {
      fill +=
        i === 0 && rows.length === 0
          ? `<tr class="h-10"><td colspan="${cols.length}" class="text-center text-gray-500 py-6">${empty}</td></tr>`
          : `<tr class="h-10"><td colspan="${cols.length}"></td></tr>`;
    }
    tbody.innerHTML = html + fill;
    if (onRow) {
      tbody.querySelectorAll('tr[data-i]').forEach((tr) =>
        tr.addEventListener('click', (e) => {
          if (e.target.closest('button')) return;
          onRow(rows[Number(tr.dataset.i)], tr);
        }),
      );
    }
    DH.icons();
  };

  DH.pager = (el, { pageNo, pageSize, total }, onPage) => {
    const pages = Math.max(1, Math.ceil(total / pageSize));
    el.innerHTML = `<div class="flex items-center justify-between px-6 py-3 border-t border-gray-100 text-xs text-gray-500">
      <span>총 <b class="text-gray-800">${DH.num(total)}</b>건</span>
      <div class="flex items-center gap-2">
        <button data-p="${pageNo - 1}" class="px-3 py-1.5 border border-gray-200 rounded-lg bg-white hover:bg-gray-50 disabled:opacity-40 cursor-pointer" ${pageNo <= 1 ? 'disabled' : ''}>이전</button>
        <span class="font-mono">${pageNo} / ${pages}</span>
        <button data-p="${pageNo + 1}" class="px-3 py-1.5 border border-gray-200 rounded-lg bg-white hover:bg-gray-50 disabled:opacity-40 cursor-pointer" ${pageNo >= pages ? 'disabled' : ''}>다음</button>
      </div></div>`;
    el.querySelectorAll('button[data-p]').forEach((b) =>
      b.addEventListener('click', () => onPage(Number(b.dataset.p))),
    );
  };

  const stack = [];
  DH.modal = {
    open(html, { onClose, overlay } = {}) {
      const root = document.getElementById('modal-root');
      const wrap = document.createElement('div');
      wrap.className =
        overlay ||
        'fixed inset-0 flex items-center justify-center bg-slate-950/60 backdrop-blur-xs p-4 font-sans text-xs';
      wrap.style.zIndex = String(9000 + stack.length * 10);
      wrap.setAttribute('role', 'dialog');
      wrap.setAttribute('aria-modal', 'true');
      wrap.tabIndex = -1;
      wrap.innerHTML = html;
      root.appendChild(wrap);
      const entry = { el: wrap, onClose, returnFocus: document.activeElement };
      labelDialog(wrap);
      stack.push(entry);
      wrap.addEventListener('mousedown', (e) => {
        if (e.target === wrap) DH.modal.close(entry);
      });
      wrap.querySelectorAll('[data-close]').forEach((b) => b.addEventListener('click', () => DH.modal.close(entry)));
      DH.icons();
      focusFirst(wrap);
      return entry;
    },
    replace(entry, html) {
      entry.el.innerHTML = html;
      entry.el
        .querySelectorAll('[data-close]')
        .forEach((b) => b.addEventListener('click', () => DH.modal.close(entry)));
      DH.icons();
      labelDialog(entry.el);
      if (!entry.el.contains(document.activeElement)) focusFirst(entry.el);
      return entry;
    },
    close(entry) {
      const target = entry || stack[stack.length - 1];
      const idx = stack.indexOf(target);
      if (idx < 0) return;
      stack.splice(idx, 1);
      target.el.remove();
      if (target.returnFocus && document.contains(target.returnFocus)) target.returnFocus.focus();
      if (target.onClose) target.onClose();
    },
    isOpen: () => stack.length > 0,
  };
  const FOCUSABLE = 'button:not([disabled]), [href], input:not([disabled]), select:not([disabled]), textarea:not([disabled]), [tabindex]:not([tabindex="-1"])';
  function focusFirst(el) {
    const first = el.querySelector(FOCUSABLE);
    (first || el).focus();
  }
  function labelDialog(el) {
    const heading = el.querySelector('h1, h2, h3');
    if (!heading) return;
    if (!heading.id) heading.id = `dlg-title-${Date.now()}`;
    el.setAttribute('aria-labelledby', heading.id);
  }
  document.addEventListener('keydown', (e) => {
    if (e.key === 'Escape' && stack.length) DH.modal.close();
    if (e.key === 'Tab' && stack.length) {
      const top = stack[stack.length - 1].el;
      const items = [...top.querySelectorAll(FOCUSABLE)].filter((n) => n.getClientRects().length);
      if (!items.length) return;
      const first = items[0];
      const last = items[items.length - 1];
      if (e.shiftKey && (document.activeElement === first || !top.contains(document.activeElement))) {
        e.preventDefault();
        last.focus();
      } else if (!e.shiftKey && (document.activeElement === last || !top.contains(document.activeElement))) {
        e.preventDefault();
        first.focus();
      }
    }
    if ((e.key === 'Enter' || e.key === ' ') && e.target instanceof Element && e.target.matches('[data-kbd]')) {
      e.preventDefault();
      e.target.click();
    }
  });

  DH.confirm = ({ title = '확인', message, desc = '', okText = '확인 처리', tone = 'red', icon = 'check' }) =>
    new Promise((resolve) => {
      const t = {
        red: [
          'bg-red-500/10 border-red-100 text-red-700',
          'bg-red-50 text-red-700',
          'bg-red-600 hover:bg-red-700 shadow-red-200',
        ],
        amber: [
          'bg-amber-500/10 border-amber-100 text-amber-700',
          'bg-amber-50 text-amber-700',
          'bg-amber-700 hover:bg-amber-800 shadow-amber-200',
        ],
        blue: [
          'bg-blue-500/10 border-blue-100 text-blue-600',
          'bg-blue-50 text-blue-500',
          'bg-blue-600 hover:bg-blue-700 shadow-blue-200',
        ],
      }[tone];
      let done = false;
      const entry = DH.modal.open(
        `<div class="w-[340px] bg-white rounded-2xl shadow-2xl border border-gray-100 overflow-hidden text-xs font-sans">
          <div class="${t[0]} border-b px-4 py-3 flex items-center justify-between">
            <div class="flex items-center gap-2"><i data-lucide="alert-circle" class="w-4 h-4 animate-pulse"></i><span class="font-bold text-xs">${DH.esc(title)}</span></div>
            <button data-close aria-label="닫기" class="text-gray-500 hover:text-gray-600 p-0.5 rounded-lg hover:bg-gray-100 transition-colors cursor-pointer"><i data-lucide="x" class="w-[15px] h-[15px]"></i></button>
          </div>
          <div class="p-5 text-center space-y-3">
            <div class="w-10 h-10 ${t[1]} rounded-full flex items-center justify-center mx-auto"><i data-lucide="${icon}" class="w-5 h-5"></i></div>
            <div class="space-y-1">
              <p class="font-bold text-gray-900 text-sm">${DH.esc(message)}</p>
              ${desc ? `<p class="text-gray-500 text-[11px] leading-relaxed">${desc}</p>` : ''}
            </div>
          </div>
          <div class="bg-gray-50/80 px-4 py-3 border-t border-gray-100 flex items-center justify-end gap-2 text-[11px]">
            <button data-close class="px-3 py-1.5 rounded-lg font-medium text-gray-600 bg-white border border-gray-200 hover:bg-gray-50 hover:text-gray-900 transition-all shadow-sm cursor-pointer">취소</button>
            <button data-ok class="px-3.5 py-1.5 rounded-lg font-bold text-white ${t[2]} transition-all shadow-sm flex items-center gap-1 cursor-pointer"><i data-lucide="check" class="w-3 h-3"></i>${DH.esc(okText)}</button>
          </div>
        </div>`,
        {
          overlay: 'fixed inset-0 bg-black/60 flex items-center justify-center',
          onClose: () => {
            if (!done) resolve(false);
          },
        },
      );
      entry.el.querySelector('[data-ok]').addEventListener('click', () => {
        done = true;
        DH.modal.close(entry);
        resolve(true);
      });
    });

  DH.toast = (msg, type = '') => {
    const wrap = document.getElementById('toasts');
    if (!wrap) return;
    const t = document.createElement('div');
    t.className = `px-4 py-2.5 rounded-lg text-xs font-semibold shadow-lg text-white max-w-sm ${type === 'error' ? 'bg-red-600' : 'bg-slate-800'}`;
    t.setAttribute('role', type === 'error' ? 'alert' : 'status');
    t.textContent = msg;
    wrap.appendChild(t);
    setTimeout(() => t.remove(), 3500);
  };
  DH.fail = (e) => DH.toast(e.message || String(e), 'error');

  DH.rangeError = (from, to, today = DH.ymd()) => {
    if (!from || !to) return { field: from ? 'to' : 'from', msg: '조회 시작일과 종료일을 모두 입력하십시오.' };
    if (from > to) return { field: 'from', msg: '조회 시작일이 종료일보다 늦습니다. 시작일을 종료일 이전으로 지정하십시오.' };
    if (to > today) return { field: 'to', msg: '조회 종료일은 오늘 이후로 지정할 수 없습니다. 종료일을 오늘 이전으로 지정하십시오.' };
    if (from < `${Number(to.slice(0, 4)) - 1}${to.slice(4)}`)
      return { field: 'from', msg: '조회 기간은 최대 1년입니다. 기간을 줄여 다시 조회하십시오.' };
    return null;
  };
  DH.checkRange = (fromEl, toEl) => {
    [fromEl, toEl].forEach((el) => {
      el.removeAttribute('aria-invalid');
      el.classList.remove('border-red-500');
    });
    const err = DH.rangeError(fromEl.value, toEl.value);
    if (!err) return true;
    const el = err.field === 'from' ? fromEl : toEl;
    el.setAttribute('aria-invalid', 'true');
    el.classList.add('border-red-500');
    DH.toast(err.msg, 'error');
    el.focus();
    return false;
  };

  DH.onChange = (fn) => listeners.push(fn);
  DH.changed = () => {
    listeners.forEach((fn) => {
      try {
        fn();
      } catch (e) {
        DH.toast('화면 일부를 새로 고치지 못했습니다. 페이지를 새로 고쳐 주세요.', 'error');
      }
    });
    DH.alerts.refresh();
  };

  DH.alerts = (() => {
    let pending = [];
    let open = false;
    let queueIdx = 0;
    let timer = null;
    const popupOffset = { x: 0, y: 0 };
    const SNOOZE_KEY = 'dh.snoozedUntil';

    let snoozedUntil = JSON.parse(
        sessionStorage.getItem(SNOOZE_KEY) || '{}'
    );

    const btn = () => document.getElementById('noti-btn');
    const panel = () => document.getElementById('noti-panel');

    function renderPanel() {
      const p = panel();
      if (!p) return;
      const unread = pending.filter((e) => e.prcsSttsCd === '01');
      document.getElementById('noti-dot').classList.toggle('hidden', unread.length === 0);
      const sorted = [...pending].sort((a, b) =>
        a.prcsSttsCd === b.prcsSttsCd ? new Date(b.ocrnDt) - new Date(a.ocrnDt) : a.prcsSttsCd === '01' ? -1 : 1,
      );
      p.innerHTML = `
        <div class="px-4 pt-3.5 pb-2.5 flex items-center justify-between border-b border-gray-200">
          <div class="flex items-center gap-1 font-bold text-sm"><span class="text-gray-900">알림</span><span class="text-red-700 font-extrabold text-xs">(미확인 ${unread.length})</span></div>
          <button data-all class="text-blue-600 hover:text-blue-800 text-[11px] font-semibold transition-colors cursor-pointer">모두 확인</button>
        </div>
        <div class="divide-y divide-gray-100 max-h-80 overflow-y-auto">
          ${
            sorted.length
              ? sorted
                  .slice(0, 20)
                  .map(
                    (e) => `
            <div class="px-4 py-3 flex items-center justify-between hover:bg-gray-50/80 transition-colors cursor-pointer focus-visible:outline-2 focus-visible:outline-blue-500 focus-visible:-outline-offset-2" data-open="${e.fnlevtNo}" tabindex="0" role="button" data-kbd>
              <div class="flex items-start gap-2.5 pr-2">
                <span class="w-3 h-3 rounded-full mt-0.5 shrink-0 ${DH.RISK_DOT[e.riskLvlCd]}"></span>
                <div class="space-y-0.5">
                  <p class="font-bold text-gray-900 text-xs tracking-tight">[${DH.code('RISK_LVL_CD', e.riskLvlCd)}] ${DH.esc(DH.shortLot(e.pkltNm))} ${DH.esc(DH.shortZone(e.zoneNm))} · ${DH.esc(e.sttnNm)}</p>
                  <p class="text-[10px] text-gray-500 font-mono tracking-tight">${DH.dt(e.ocrnDt)}</p>
                </div>
              </div>
              <div class="shrink-0">${
                e.prcsSttsCd === '01'
                  ? `<button data-read="${e.fnlevtNo}" class="px-3 py-0.5 border border-red-500 text-red-700 hover:bg-red-50 rounded-full text-[10px] font-bold transition-colors cursor-pointer">미확인</button>`
                  : '<span class="inline-block px-3 py-0.5 border border-gray-200 bg-gray-50 text-gray-500 rounded-full text-[10px] font-medium select-none">확인</span>'
              }</div>
            </div>`,
                  )
                  .join('')
              : '<div class="px-4 py-8 text-center text-gray-500">조치 대기 알림이 없습니다.</div>'
          }
        </div>
        <div class="px-4 py-2.5 bg-white border-t border-gray-100 text-right">
          <a href="/events/final" class="text-blue-600 hover:text-blue-800 font-bold text-[11px] inline-flex items-center gap-0.5 transition-colors">전체 알림 보기 <i data-lucide="chevron-right" class="w-3 h-3 mt-0.5"></i></a>
        </div>`;
      p.querySelector('[data-all]').addEventListener('click', async (ev) => {
        ev.stopPropagation();
        if (!unread.length) return;
        if (
          !(await DH.confirm({
            title: '이벤트 확인 처리',
            message: `미확인 이벤트 ${unread.length}건을 확인 처리하시겠습니까?`,
            desc: "확인 처리 시 처리상태가 <span class='font-semibold text-gray-700'>'처리중'</span>으로 전환됩니다.",
          }))
        )
          return;
        for (const e of unread)
          await DH.post('/api/incident/statusUpdate', {
            fnlevtNo: e.fnlevtNo,
            prcsSttsCd: '02',
            prcsMemo: '관제 알림 확인',
          }).catch(DH.fail);
        DH.changed();
      });
      p.querySelectorAll('[data-read]').forEach((b) =>
        b.addEventListener('click', (ev) => {
          ev.stopPropagation();
          acknowledge(Number(b.dataset.read));
        }),
      );
      p.querySelectorAll('[data-open]').forEach((row) =>
        row.addEventListener('click', () => {
          toggle(false);
          DH.eventDetail && DH.eventDetail.open(Number(row.dataset.open));
        }),
      );
      DH.icons();
    }

    async function acknowledge(fnlevtNo) {
      const ok = await DH.confirm({
        title: '이벤트 확인 처리',
        message: '해당 이벤트를 확인 처리하시겠습니까?',
        desc: "확인 처리 시 알림 상태가 <span class='font-semibold text-gray-700'>'확인'</span>으로 전환되며 처리상태가 '처리중'으로 변경됩니다.",
      });
      if (!ok) return;
      try {
        await DH.post('/api/incident/statusUpdate', { fnlevtNo, prcsSttsCd: '02', prcsMemo: '관제 알림 확인' });
        DH.toast('이벤트를 확인 처리했습니다.');
        DH.changed();
      } catch (e) {
        DH.fail(e);
      }
    }

    function toggle(force) {
      open = force === undefined ? !open : force;
      panel().classList.toggle('hidden', !open);
      btn().setAttribute('aria-expanded', String(open));
      if (open) renderPanel();
    }

    function slot() {
      return document.getElementById('new-event-slot') || document.getElementById('new-event-float');
    }

    function popupQueue() {
      const now = Date.now();
      return pending.filter((e) => {
        const isUnread = e.prcsSttsCd === '01';
        const isHighRisk = e.riskLvlCd >= '03';
        const snoozeUntil = snoozedUntil[e.fnlevtNo] || 0;
        return isUnread && isHighRisk && now >= snoozeUntil;
      });
    }

    async function renderPopup() {
      const el = slot();
      if (!el) return;
      const queue = popupQueue();
      if (!queue.length) {
        el.innerHTML = '';
        clearInterval(timer);
        return;
      }
      queueIdx = Math.min(queueIdx, queue.length - 1);
      const e = queue[queueIdx];
      let detail = null;
      try {
        detail = (await DH.get('/api/incident/view', { fnlevtNo: e.fnlevtNo })).data;
      } catch (err) {
        return;
      }
      const shot = DH.snapshotOf(detail.rawEvents);
      const raw = shot ? shot.raw : detail.rawEvents[0] || {};
      const level = DH.code('RISK_LVL_CD', e.riskLvlCd);
      el.innerHTML = `
        <div class="w-[380px] bg-white rounded-2xl shadow-2xl border border-gray-200 overflow-hidden text-xs font-sans relative z-50">
          <div data-drag-handle class="${DH.RISK_HEAD[e.riskLvlCd] || 'bg-red-500'} text-white px-3.5 py-2.5 flex items-center justify-between cursor-move select-none">
            <div class="flex items-center gap-1.5"><i data-lucide="alert-triangle" class="w-[15px] h-[15px] text-white animate-pulse"></i><span class="font-bold text-xs">[${level}] 신규 이벤트 발생</span></div>
            <button data-x aria-label="닫기" class="p-0.5 rounded hover:bg-white/20 text-white/80 hover:text-white transition-colors cursor-pointer"><i data-lucide="x" class="w-[15px] h-[15px]"></i></button>
          </div>
          <div class="p-3 space-y-3">
            <div class="grid grid-cols-12 gap-2.5">
              <div data-snapshot-box class="col-span-6 bg-gray-900 rounded-lg overflow-hidden relative border border-gray-800 flex items-end p-1.5 h-28">
                ${shot ? `<img data-snapshot src="${shot.src}" alt="이벤트 스냅샷" class="invisible absolute inset-0 w-full h-full object-cover">` : ''}
                <span data-snapshot-msg class="absolute inset-0 flex items-center justify-center text-[10px] text-gray-400">${shot ? '스냅샷 불러오는 중' : '스냅샷 없음'}</span>
                <div class="relative flex items-center justify-between gap-1 w-full">
                  <span class="text-[9px] text-gray-100 font-mono bg-black/60 px-1 rounded truncate">${DH.esc(raw.dvcNm || '-')}</span>
                  <span class="text-[9px] bg-red-600 text-white px-1 rounded font-bold shrink-0">${DH.esc(raw.evtTypeNm || e.sttnNm)}</span>
                </div>
              </div>
              <div class="col-span-6 space-y-1 flex flex-col justify-center">
                <div class="flex items-center justify-between px-2 py-1 bg-gray-50 rounded border border-gray-100"><span class="text-gray-500 text-[10px]">주차장</span><span class="font-bold text-gray-900 text-[11px]">${DH.esc(DH.shortLot(e.pkltNm))} ${DH.esc(DH.shortZone(e.zoneNm))}</span></div>
                <div class="flex items-center justify-between px-2 py-1 bg-gray-50 rounded border border-gray-100"><span class="text-gray-500 text-[10px]">상황유형</span><span class="font-semibold text-gray-800 text-[10px]">${DH.esc(e.sttnNm)}</span></div>
                <div class="flex items-center justify-between px-2 py-1 bg-red-50/80 rounded border border-red-100"><span class="text-gray-500 text-[10px]">위험단계</span><span class="font-bold text-red-700 text-[10px]">${level}${e.riskScr != null ? ` · ${e.riskScr}점` : ''}</span></div>
                <div class="flex items-center justify-between px-2 py-1 bg-gray-50 rounded border border-gray-100"><span class="text-gray-500 text-[10px]">발생일시</span><span class="font-mono text-gray-600 text-[9px]">${DH.dt(e.ocrnDt)}</span></div>
              </div>
            </div>
            <div class="space-y-1">
              <p class="font-bold text-gray-900 text-[10px] flex items-center gap-1"><span class="w-1.5 h-1.5 rounded-full bg-blue-600"></span>다중분석 결과 요약</p>
              <div class="p-2 bg-blue-50/50 rounded-lg border border-blue-100 text-gray-700 leading-snug text-[10px] whitespace-normal break-keep">${DH.esc(detail.analysis.summary)}</div>
            </div>
            <div class="flex items-center justify-between text-[10px] px-0.5">
              <div class="flex items-center gap-1">
                <span class="font-bold text-red-700">확인 대기</span>
                <span class="font-mono font-bold text-red-700" data-elapsed="${e.ocrnDt}">${DH.hms(DH.elapsed(e.ocrnDt))} 경과</span>
              </div>
            </div>
          </div>
          <div class="bg-gray-50 px-3 py-2 border-t border-gray-100 flex items-center justify-between text-[10px]">
            <div class="flex items-center gap-1.5">
              <button data-detail class="bg-blue-600 hover:bg-blue-700 text-white font-medium px-2.5 py-1 rounded flex items-center gap-0.5 transition-colors cursor-pointer">이벤트 상세보기 <i data-lucide="chevron-right" class="w-[11px] h-[11px]"></i></button>
              <button data-ack class="bg-gray-200 hover:bg-gray-300 text-gray-700 font-medium px-2.5 py-1 rounded flex items-center gap-0.5 transition-colors cursor-pointer"><i data-lucide="check" class="w-[11px] h-[11px]"></i> 확인</button>
            </div>
            <div class="flex items-center gap-1.5">
              ${queue.length > 1 ? `<button data-prev class="px-1 text-gray-500 hover:text-gray-700 cursor-pointer">‹</button>` : ''}
              <span class="font-mono font-bold text-gray-600">${queueIdx + 1} / ${queue.length}</span>
              ${queue.length > 1 ? `<button data-next class="px-1 text-gray-500 hover:text-gray-700 cursor-pointer">›</button>` : ''}
            </div>
          </div>
        </div>`;
      const popup = el.firstElementChild;
      DH.loadSnapshots(popup);
      const handle = popup.querySelector('[data-drag-handle]');
      const area = () => {
        const main = el.closest('#main-content');
        return main ? main.getBoundingClientRect() : { left: 0, top: 0, right: innerWidth, bottom: innerHeight };
      };
      const place = (x, y) => {
        popup.style.transform = '';
        const base = popup.getBoundingClientRect();
        const a = area();
        const p = {
          x: Math.min(Math.max(x, a.left - base.left), Math.max(a.left - base.left, a.right - base.right)),
          y: Math.min(Math.max(y, a.top - base.top), Math.max(a.top - base.top, a.bottom - base.bottom)),
        };
        popup.style.transform = `translate(${p.x}px, ${p.y}px)`;
        return p;
      };
      let shown = place(popupOffset.x, popupOffset.y);
      let startX = 0;
      let startY = 0;
      let dragging = false;
      handle.addEventListener('pointerdown', (ev) => {
        if (ev.target.closest('button')) return;
        dragging = true;
        startX = ev.clientX - shown.x;
        startY = ev.clientY - shown.y;
        handle.setPointerCapture(ev.pointerId);
      });
      handle.addEventListener('pointermove', (ev) => {
        if (!dragging) return;
        shown = place(ev.clientX - startX, ev.clientY - startY);
        Object.assign(popupOffset, shown);
      });
      handle.addEventListener('pointerup', () => {
        dragging = false;
      });
      handle.addEventListener('pointercancel', () => {
        dragging = false;
      });

      el.querySelector('[data-x]').addEventListener('click', () => {
        snoozedUntil[e.fnlevtNo] = Date.now() + 30_000;
        sessionStorage.setItem(SNOOZE_KEY, JSON.stringify(snoozedUntil));
        renderPopup();
      });
      el.querySelector('[data-detail]').addEventListener('click', () => DH.eventDetail.open(e.fnlevtNo));
      el.querySelector('[data-ack]').addEventListener('click', () => acknowledge(e.fnlevtNo));
      const prev = el.querySelector('[data-prev]');
      const next = el.querySelector('[data-next]');
      if (prev)
        prev.addEventListener('click', () => {
          queueIdx = (queueIdx - 1 + queue.length) % queue.length;
          renderPopup();
        });
      if (next)
        next.addEventListener('click', () => {
          queueIdx = (queueIdx + 1) % queue.length;
          renderPopup();
        });
      clearInterval(timer);
      timer = setInterval(() => {
        el.querySelectorAll('[data-elapsed]').forEach(
          (s) => (s.textContent = `${DH.hms(DH.elapsed(s.dataset.elapsed))} 경과`),
        );
      }, 1000);
      DH.icons();
    }

    let lastSignature = '';
    async function refresh() {
      try {
        pending = (await DH.get('/api/incident/pending', { limit: 30 })).data;
      } catch (e) {
        return;
      }
      if (open) renderPanel();
      else {
        const unread = pending.filter((e) => e.prcsSttsCd === '01').length;
        const dot = document.getElementById('noti-dot');
        if (dot) dot.classList.toggle('hidden', unread === 0);
      }
      const signature = popupQueue()
        .map((e) => `${e.fnlevtNo}:${e.riskLvlCd}:${e.riskScr}`)
        .join(',');
      if (signature !== lastSignature) {
        lastSignature = signature;
        renderPopup();
      }
    }

    function start() {
      const b = btn();
      if (b) {
        b.addEventListener('click', (e) => {
          e.stopPropagation();
          toggle();
        });
        document.addEventListener('mousedown', (e) => {
          if (open && !document.getElementById('noti').contains(e.target)) toggle(false);
        });
      }
      refresh();
      setInterval(refresh, 5000);
    }

    return { start, refresh, acknowledge };
  })();

  function menus() {
    document
      .querySelectorAll('[data-menu-toggle]')
      .forEach((b) =>
        b.addEventListener('click', () => {
          const hidden = b.nextElementSibling.classList.toggle('hidden');
          b.setAttribute('aria-expanded', String(!hidden));
        }),
      );
  }

  DH.ready = (fn) =>
    document.addEventListener('DOMContentLoaded', () => {
      menus();
      DH.icons();
      DH.loadCodes()
        .then(() => {
          DH.alerts.start();
          return fn && fn();
        })
        .then(DH.icons)
        .catch(DH.fail);
    });
})();
