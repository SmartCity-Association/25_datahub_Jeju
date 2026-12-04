
-- 메뉴정보
ALTER TABLE TB_JJ_MENU_BSC
    RENAME COLUMN IF EXISTS MENU_ORDR TO MENU_SEQ; -- 영문컬럼 변경

-- 주차장시설정보
ALTER TABLE TB_JJ_PKLT_FACLT
    CHANGE COLUMN PRKPLCE_NM    PKLT_NM  varchar(300)   not null COMMENT '주차장명 - 주차장명', -- 영문컬럼, 데이터길이 변경
    CHANGE COLUMN MNG_MTH_SE_CD MNATH_CD varchar(1)     null     COMMENT '관리주체코드 - 관리주체코드', -- 영문컬럼, 주석 변경(한글컬럼)
    CHANGE COLUMN MNG_MTH_SE_NM MNATH_NM varchar(300)   null     COMMENT '관리주체명 - 관리주체명', -- 영문컬럼, 데이터길이 변경
    MODIFY COLUMN LAT decimal(15,10) not null COMMENT '위도 - 위도', -- 데이터타입 변경
    MODIFY COLUMN LOT decimal(15,10) not null COMMENT '경도 - 경도'; -- 데이터타입 변경

-- EV충전기기본(제약조건 추가)
ALTER TABLE TB_JJ_EVCHGR_BSC
    ADD CONSTRAINT CK_EVCHGR_BSC_PRK_FEE_FREE_YN CHECK (`PRK_FEE_FREE_YN` IN ('Y', 'N')),
    ADD CONSTRAINT CK_EVCHGR_BSC_USER_LMT_YN     CHECK (`USER_LMT_YN` IN ('Y', 'N')),
    ADD CONSTRAINT CK_EVCHGR_BSC_CNVNC_PRV_YN    CHECK (`CNVNC_PRV_YN` IN ('Y', 'N'));

-- 공통정규화이벤트
ALTER TABLE TB_JJ_EVT
    CHANGE COLUMN PRCS_STTS_CD EVT_PRCS_STTS_CD varchar(20) null COMMENT '이벤트처리상태코드 - RECEIVED, SCORED, JOINED, EXCLUDED 등'; -- 영문컬럼, 주석 변경(한글컬럼)

-- 현장상황
ALTER TABLE TB_JJ_STTN
    MODIFY COLUMN CALC_STTS_CD    varchar(25) not null comment '산출상태코드 - COMPLETE, PENDING_SCORE_RULE'; -- 데이터길이 변경

-- 위험도규칙버전
ALTER TABLE TB_JJ_RUL_VER
    MODIFY COLUMN RUL_VER_ID VARCHAR(30) NOT NULL COMMENT '규칙버전ID - 버전 식별자'; -- 주석만 변경(한글컬럼)

-- 관제 대응 이력
ALTER TABLE TB_JJ_CRSP_ACTN_HSTRY
    MODIFY COLUMN STTN_ID VARCHAR(50) NOT NULL COMMENT '상황ID - 대상 상황', -- 주석만 변경(한글컬럼)
    CHANGE COLUMN END_DT ACTN_END_DT DATETIME NULL COMMENT '조치 종료 일시 - 조치 완료·오탐·자동종료 시각 (DONE/CANCELLED/EXPIRED 시 기록)'; -- 영문 컬럼 변경









