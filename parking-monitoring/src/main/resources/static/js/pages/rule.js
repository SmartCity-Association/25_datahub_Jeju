DH.ready(async () => {
  const $ = (id) => document.getElementById(id);
  const CLS = {
    EVENT_BASE: '이벤트 기본점수',
    CO2_BASE: 'CO2 농도 기본점수',
    GENERAL_QUALITY: '일반 품질계수',
    SOUND_Z_FACTOR: '음원 유사도계수',
    CO2_TREND: 'CO2 상승 보정',
    REPEAT_BONUS: '반복 보정',
    CROSS_SOURCE: '교차원천 보정(X)',
    CHARGER_CONTEXT: '충전 맥락 보정(C)',
    SITUATION_CAP: '상황 상한',
    SAFETY_FLOOR: '안전 하한',
    RISK_GRADE: '위험등급 구간',
    SINGLE_SOURCE_CAP: '단일 원천 상한',
  };
  const STTN = {
    EV_FIRE_RUNAWAY: '01',
    FIRE_GENERAL: '02',
    EV_CHARGER_COLLISION: '03',
    HUMAN_EMERGENCY: '04',
    SECURITY_DAMAGE: '05',
    VENTILATION: '06',
    EV_CHARGER_FAULT: '07',
    MONITORING_GAP: '08',
    EV_OCCUPANCY: '09',
    OTHER: '10',
  };
  const SOU = { VURIX: '영상', SOUND: '음원', CO2: 'CO2 센서', EV_CHARGER: 'EV 충전기', DEVICE: '장비' };
  const EVT = {
    FIRE: '화재·연기',
    VIOLENCE: '폭력 행위',
    FALL: '쓰러짐·추락',
    VEHICLE_ACCIDENT: '차량 사고',
    INTRUSION: '침입',
    REVERSE_DRIVING: '역주행',
    MANHOLE_OPEN: '맨홀 열림',
    EMERGENCY_BELL: '비상벨·위협 신호',
    CAMERA_DAMAGE: '카메라 훼손',
    CONGESTION: '혼잡·밀집',
    LONG_STOP: '장기 정차',
    BLACKOUT: '영상 먹통',
    CAMERA_DISCONNECTED: '카메라 연결 끊김',
    MOTION: '객체 출현',
    PARKING: '주차',
    ENTRY_EXIT: '진출입',
    EXPLOSION: '폭발음',
    STRUCTURED_CALL: '구조 요청',
    VEHICLE_COLLISION: '차량 충돌음',
    SCREAM: '비명',
    GLASS_BREAK: '유리 깨짐',
    SUDDEN_BRAKE: '급정거',
    HORN: '경적',
    LOW_SIMILARITY_SINGLE: '저유사도 단독 음원',
    COMM_LOSS: '충전기 통신이상',
    STOPPED: '충전기 운영중지',
    INSPECTION: '충전기 점검중',
    NO_RESPONSE: '장비 무응답',
    CO2_CONCENTRATION: 'CO2 농도',
  };
  const APPROVAL = { APPROVED: '승인', PENDING: '승인 대기', DRAFT: '작성 중', REJECTED: '반려', RETIRED: '종료' };
  const named = (map, code) =>
    code
      ? map[code]
        ? `${DH.esc(map[code])} <span class="font-mono text-[10px] text-gray-500">${DH.esc(code)}</span>`
        : `<span class="font-mono">${DH.esc(code)}</span>`
      : '-';
  let rules = [];
  const lots = (await DH.get('/api/parking/list')).data;
  $('f-lot').innerHTML = lots
    .map((l) => `<option value="${DH.esc(l.prkMngId)}">${DH.esc(DH.shortLot(l.pkltNm))} (${DH.esc(l.prkMngId)})</option>`)
    .join('');
  $('f-cls').innerHTML =
    '<option value="">전체</option>' + Object.entries(CLS).map(([k, v]) => `<option value="${k}">${v}</option>`).join('');

  const range = (r) => {
    if (r.minVl == null && r.maxVl == null) return '-';
    return `${r.minVl == null ? '' : Number(r.minVl)} ~ ${r.maxVl == null ? '' : Number(r.maxVl)}`;
  };
  const score = (r) => {
    const parts = [];
    if (r.bscScr != null) parts.push(`기본 ${r.bscScr}`);
    if (r.crctScr != null) parts.push(`보정 ${r.crctScr > 0 ? '+' : ''}${r.crctScr}`);
    if (r.uplmtScr != null) parts.push(`상한 ${r.uplmtScr}`);
    if (r.llmtScr != null) parts.push(`하한 ${r.llmtScr}`);
    return parts.join(' · ') || '-';
  };
  const meaning = (r) => {
    try {
      const p = JSON.parse(r.rulParamJson || '{}');
      const situations = Array.isArray(p.situations)
        ? ` (${p.situations.map((s) => DH.codeText('STTN_CD', STTN[s] || s)).join(', ')})`
        : '';
      return (p.meaning || p.condition || p.grade || (p.factor != null ? `계수 ${p.factor}` : '') || '') + situations;
    } catch (e) {
      return '';
    }
  };

  function render() {
    const cls = $('f-cls').value;
    const list = rules.filter((r) => !cls || r.rulClsfCd === cls);
    DH.rows(
      $('rows'),
      list,
      [
        { cls: 'py-3 px-6 font-mono text-gray-500', render: (r) => DH.esc(r.riskRulId) },
        { cls: 'py-3 px-6 font-medium', render: (r) => DH.esc(CLS[r.rulClsfCd] || r.rulClsfCd) },
        { cls: 'py-3 px-6', render: (r) => named(SOU, r.souTypeCd) },
        {
          cls: 'py-3 px-6',
          render: (r) => (r.sttnCd ? DH.code('STTN_CD', r.sttnCd) : named(EVT, r.evtTypeCd)),
        },
        { cls: 'py-3 px-6 font-mono', render: range },
        { cls: 'py-3 px-6 font-bold', render: score },
        { cls: 'py-3 px-6 text-gray-500', render: (r) => DH.esc(meaning(r)) },
      ],
      { emptyRows: 10 },
    );
    const grades = rules.filter((r) => r.rulClsfCd === 'RISK_GRADE');
    $('grades').innerHTML = grades
      .map((g) => {
        let p = {};
        try {
          p = JSON.parse(g.rulParamJson || '{}');
        } catch (e) {
          p = {};
        }
        const cd = DH.GRADE_CD[p.grade];
        return `<div class="rounded-xl border px-4 py-3 ${DH.RISK_CLS[cd] || 'bg-white border-gray-100'}"><p class="text-[11px] opacity-80">${DH.code('RISK_LVL_CD', cd)}</p><p class="text-lg font-extrabold font-mono">${range(g)}</p></div>`;
      })
      .join('');
  }

  async function load() {
    try {
      const prkMngId = $('f-lot').value;
      const cur = (await DH.get('/api/rule/current', { prkMngId })).data;
      const v = cur.version;
      if (!v) {
        $('version').innerHTML =
          `<span class="px-2.5 py-1 rounded-full text-[11px] font-bold bg-amber-50 text-amber-800 border border-amber-200">기본 규칙 적용</span>` +
          `<span class="text-xs text-gray-700">승인된 규칙 버전이 없어 기본 규칙 파일(${DH.esc(cur.fallbackVersion)})을 적용 중입니다.</span>`;
        rules = (await DH.get('/api/rule/list', { prkMngId })).data;
        return render();
      }
      const item = (label, value) =>
        `<div><p class="text-[11px] text-gray-500">${label}</p><p class="text-sm font-bold text-gray-900 mt-0.5">${value}</p></div>`;
      const approved = v.aprvSttsCd === 'APPROVED';
      $('version').innerHTML =
        `<div class="flex items-center gap-3"><span class="p-2.5 rounded-xl ${approved ? 'bg-emerald-50 text-emerald-700' : 'bg-gray-100 text-gray-600'}"><i data-lucide="shield-check" class="w-5 h-5"></i></span>` +
        `<div><p class="text-[11px] text-gray-500">현재 적용 규칙</p><p class="text-lg font-extrabold font-mono text-gray-900">${DH.esc(v.rulVerId)}</p></div></div>` +
        item('규칙명', DH.esc(v.rulVerNm || '-')) +
        item(
          '승인 상태',
          `<span class="px-2 py-0.5 rounded-full text-[11px] border ${approved ? 'bg-emerald-50 text-emerald-800 border-emerald-200' : 'bg-gray-50 text-gray-700 border-gray-200'}">${DH.esc(APPROVAL[v.aprvSttsCd] || v.aprvSttsCd)} <span class="font-mono text-[10px]">${DH.esc(v.aprvSttsCd)}</span></span>`,
        ) +
        item('적용 기간', `${DH.dt(v.aplcnBgngDt, 'date')} ~ ${v.aplcnEndDt ? DH.dt(v.aplcnEndDt, 'date') : '현재'}`);
      DH.icons();
      rules = (await DH.get('/api/rule/list', { prkMngId })).data;
      render();
    } catch (e) {
      DH.fail(e);
    }
  }

  $('f-lot').addEventListener('change', load);
  $('f-cls').addEventListener('change', render);
  $('btn-reload').addEventListener('click', async () => {
    try {
      await DH.post('/api/rule/reload');
      DH.toast('규칙 캐시를 갱신했습니다. 다음 이벤트부터 DB 규칙이 다시 적용됩니다.');
    } catch (e) {
      DH.fail(e);
    }
  });
  load();
});
