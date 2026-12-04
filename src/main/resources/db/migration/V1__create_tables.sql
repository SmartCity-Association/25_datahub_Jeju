CREATE TABLE `TB_JJ_USER_BSC` (
  `USER_MNG_NO` VARCHAR(50) NOT NULL COMMENT '사용자관리번호 - 사용자 식별 번호',
  `USER_ID` VARCHAR(100) NOT NULL COMMENT '사용자아이디 - 사용자 로그인 ID',
  `USER_NM` VARCHAR(100) NOT NULL COMMENT '사용자명 - 사용자 실명',
  `EML_ADDR` VARCHAR(200) NULL COMMENT '이메일주소 - 사용자 이메일 주소',
  `CNTACT_NO` VARCHAR(20) NULL COMMENT '연락처 - 사용자 연락처',
  `AUTHRT_CD` CHAR(10) NOT NULL COMMENT '권한코드 - 사용자 역할 구분 코드 (ADMIN/OPERATOR)',
  `USE_YN` CHAR(1) NOT NULL COMMENT '사용여부 - 계정 활성화 여부 (Y/N)',
  `LAST_LGN_DT` DATETIME NULL COMMENT '최종로그인일시 - 최종 로그인 일시',
  `RGTR_ID` VARCHAR(20) NOT NULL COMMENT '등록자아이디 - 등록자아이디',
  `REG_DT` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '등록일시 - 등록일시',
  `MDFR_ID` VARCHAR(20) NULL COMMENT '수정자아이디 - 수정자아이디',
  `MDFCN_DT` DATETIME NULL COMMENT '수정일시 - 수정일시',
  PRIMARY KEY (`USER_MNG_NO`),
  UNIQUE KEY `UK_USER_BSC_USER_ID` (`USER_ID`),
  CONSTRAINT `CK_USER_BSC_USE_YN` CHECK (`USE_YN` IN ('Y','N'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='JJ_사용자기본 - SSO 연동 사용자 정보를 플랫폼 내부에 저장하는 테이블 (권한·메뉴 매핑용)';

CREATE TABLE `TB_JJ_USER_AUTHRT_CD` (
  `AUTHRT_CD` CHAR(10) NOT NULL COMMENT '권한코드 - 사용자 역할 구분 코드 (ADMIN: 관리자, OPERATOR: 운영자)',
  `AUTHRT_NM` VARCHAR(50) NOT NULL COMMENT '권한명 - 권한 한글 명칭',
  `AUTHRT_EXPLN` VARCHAR(500) NULL COMMENT '권한설명 - 권한에 대한 부가 설명',
  `USE_YN` CHAR(1) NOT NULL COMMENT '사용여부 - 사용 여부 (Y/N)',
  `RGTR_ID` VARCHAR(20) NOT NULL COMMENT '등록자아이디 - 등록자아이디',
  `REG_DT` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '등록일시 - 등록일시',
  `MDFR_ID` VARCHAR(20) NULL COMMENT '수정자아이디 - 수정자아이디',
  `MDFCN_DT` DATETIME NULL COMMENT '수정일시 - 수정일시',
  PRIMARY KEY (`AUTHRT_CD`),
  CONSTRAINT `CK_USER_AUTHRT_CD_USE_YN` CHECK (`USE_YN` IN ('Y','N'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='JJ_사용자권한코드 - 사용자 역할(관리자/운영자) 코드를 관리하는 테이블';

CREATE TABLE `TB_JJ_MENU_BSC` (
  `MENU_ID` BIGINT NOT NULL AUTO_INCREMENT COMMENT '메뉴ID - 메뉴 고유 번호 (AUTO_INCREMENT)',
  `MENU_NM` VARCHAR(100) NOT NULL COMMENT '메뉴명 - 메뉴 한글 명칭',
  `MENU_URL` VARCHAR(200) NULL COMMENT '메뉴URL - 메뉴 연결 URL',
  `UPPER_MENU_ID` BIGINT NULL COMMENT '상위메뉴ID - 상위 메뉴 ID (최상위 메뉴의 경우 NULL)',
  `MENU_ORDR` INT NULL COMMENT '메뉴순서 - 동일 레벨에서의 메뉴 표출 순서',
  `USE_YN` CHAR(1) NOT NULL COMMENT '사용여부 - 메뉴 사용 여부 (Y/N)',
  `CREAT_DT` DATETIME NULL COMMENT '최초등록시점 - 메뉴 생성 일시',
  PRIMARY KEY (`MENU_ID`),
  CONSTRAINT `CK_MENU_BSC_USE_YN` CHECK (`USE_YN` IN ('Y','N'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='JJ_메뉴정보 - 시스템 메뉴 정보(메뉴ID, 명칭, URL, 계층, 권한)를 관리하는 테이블';

CREATE TABLE `TB_JJ_MENU_AUTHRT_MPNG` (
  `MPNG_MNG_NO` BIGINT NOT NULL AUTO_INCREMENT COMMENT '매핑관리번호 - 매핑 레코드 고유 번호 (AUTO_INCREMENT)',
  `AUTHRT_CD` CHAR(10) NOT NULL COMMENT '권한코드 - 사용자 역할 구분 코드',
  `MENU_ID` BIGINT NOT NULL COMMENT '메뉴ID - 메뉴 고유 번호',
  `READ_AUTHRT_YN` CHAR(1) NOT NULL COMMENT '읽기권한여부 - 읽기(조회) 권한 여부 (Y/N)',
  `WRITE_AUTHRT_YN` CHAR(1) NOT NULL COMMENT '쓰기권한여부 - 등록·수정·삭제 권한 여부 (Y/N)',
  `USE_YN` CHAR(1) NOT NULL COMMENT '사용여부 - 매핑 사용 여부 (Y/N)',
  `RGTR_ID` VARCHAR(20) NOT NULL COMMENT '등록자아이디 - 등록자아이디',
  `REG_DT` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '등록일시 - 등록일시',
  `MDFR_ID` VARCHAR(20) NULL COMMENT '수정자아이디 - 수정자아이디',
  `MDFCN_DT` DATETIME NULL COMMENT '수정일시 - 수정일시',
  PRIMARY KEY (`MPNG_MNG_NO`),
  CONSTRAINT `CK_MENU_AUTHRT_MPNG_READ_AUTHRT_YN` CHECK (`READ_AUTHRT_YN` IN ('Y','N')),
  CONSTRAINT `CK_MENU_AUTHRT_MPNG_WRITE_AUTHRT_YN` CHECK (`WRITE_AUTHRT_YN` IN ('Y','N')),
  CONSTRAINT `CK_MENU_AUTHRT_MPNG_USE_YN` CHECK (`USE_YN` IN ('Y','N'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='JJ_메뉴권한매핑 - 권한별 접근 가능한 메뉴를 매핑하는 테이블';

CREATE TABLE `TB_JJ_LGN_HSTRY` (
  `LGN_HSTRY_NO` BIGINT NOT NULL AUTO_INCREMENT COMMENT '로그인이력번호 - 로그인 이력 고유 번호 (AUTO_INCREMENT)',
  `USER_MNG_NO` VARCHAR(50) NOT NULL COMMENT '사용자관리번호 - 로그인한 사용자 관리번호',
  `LGN_DT` DATETIME NOT NULL COMMENT '로그인일시 - 플랫폼 로그인 일시',
  `LGT_DT` DATETIME NULL COMMENT '로그아웃일시 - 로그아웃 일시',
  `CNTN_IP_ADDR` VARCHAR(50) NULL COMMENT '접속IP주소 - 접속 클라이언트 IP 주소',
  `ACSS_RSLT_CD` CHAR(2) NOT NULL COMMENT '접속결과코드 - 로그인 성공/실패 결과 코드',
  PRIMARY KEY (`LGN_HSTRY_NO`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='JJ_로그인이력 - SSO 로그인 후 플랫폼 접속 이력(일시, IP 등)을 저장하는 테이블';

CREATE TABLE `TB_JJ_PKLT_FACLT` (
  `PRK_MNG_ID` VARCHAR(30) NOT NULL COMMENT '주차장관리ID - 주차장 관리 아이디',
  `PRKPLCE_NM` VARCHAR(50) NOT NULL COMMENT '주차장명 - 주차장명',
  `RDNMADR_NM` VARCHAR(100) NULL COMMENT '주차장도로명주소 - 주차장도로명주소',
  `LAT` VARCHAR(20) NOT NULL COMMENT '위도 - 위도',
  `LOT` VARCHAR(20) NOT NULL COMMENT '경도 - 경도',
  `PRK_CMPRT_CO` INT NULL COMMENT '총주차구획수 - 총주차구획수',
  `CTPRVN_NM` VARCHAR(200) NULL COMMENT '주차장주소(시도) - 주차장주소(시도)',
  `SIGUNGU_NM` VARCHAR(200) NULL COMMENT '주차장주소(시군구) - 주차장주소(시군구)',
  `PRK_CHRG_SE_CD` VARCHAR(1) NULL COMMENT '주차요금구분 - 주차요금구분',
  `PRK_CHRG_SE_NM` VARCHAR(20) NULL COMMENT '주차요금구분명 - 주차요금구분명',
  `MNG_MTH_SE_CD` VARCHAR(1) NULL COMMENT '관리주체 - 관리주체',
  `MNG_MTH_SE_NM` VARCHAR(20) NULL COMMENT '관리주체명 - 관리주체명',
  `SYNC_DT` DATETIME NOT NULL COMMENT '동기화일시 - 마지막 데이터 동기화 일시',
  PRIMARY KEY (`PRK_MNG_ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='JJ_주차장시설정보 - 데이터허브에서 동기화된 주차장 시설 정보를 저장하는 테이블';

CREATE TABLE `TB_JJ_PKLT_OPER` (
  `PRK_MNG_ID` VARCHAR(30) NOT NULL COMMENT '주차장관리ID - 주차장 관리 아이디',
  `BSC_RND_TM` INT NULL COMMENT '주차장기본회차시간 - 주차장 기본 회차시간',
  `SUN_OPER_BGNG_TM` VARCHAR(6) NULL COMMENT '일요일운영시작시간 - 일요일운영시작시간',
  `SUN_OPER_END_TM` VARCHAR(6) NULL COMMENT '일요일운영종료시간 - 일요일운영종료시간',
  `MON_OPER_BGNG_TM` VARCHAR(6) NULL COMMENT '월요일운영시작시간 - 월요일운영시작시간',
  `MON_OPER_END_TM` VARCHAR(6) NULL COMMENT '월요일운영종료시간 - 월요일운영종료시간',
  `TUE_OPER_BGNG_TM` VARCHAR(6) NULL COMMENT '화요일운영시작시간 - 화요일운영시작시간',
  `TUE_OPER_END_TM` VARCHAR(6) NULL COMMENT '화요일운영종료시간 - 화요일운영종료시간',
  `WED_OPER_BGNG_TM` VARCHAR(6) NULL COMMENT '수요일운영시작시간 - 수요일운영시작시간',
  `WED_OPER_END_TM` VARCHAR(6) NULL COMMENT '수요일운영종료시간 - 수요일운영종료시간',
  `THU_OPER_BGNG_TM` VARCHAR(6) NULL COMMENT '목요일운영시작시간 - 목요일운영시작시간',
  `THU_OPER_END_TM` VARCHAR(6) NULL COMMENT '목요일운영종료시간 - 목요일운영종료시간',
  `FRI_OPER_BGNG_TM` VARCHAR(6) NULL COMMENT '금요일운영시작시간 - 금요일운영시작시간',
  `FRI_OPER_END_TM` VARCHAR(6) NULL COMMENT '금요일운영종료시간 - 금요일운영종료시간',
  `SAT_OPER_BGNG_TM` VARCHAR(6) NULL COMMENT '토요일운영시작시간 - 토요일운영시작시간',
  `SAT_OPER_END_TM` VARCHAR(6) NULL COMMENT '토요일운영종료시간 - 토요일운영종료시간',
  `HLDAY_OPER_BGNG_TM` VARCHAR(6) NULL COMMENT '휴일운영시작시간 - 휴일운영시작시간',
  `HLDAY_OPER_END_TM` VARCHAR(6) NULL COMMENT '휴일운영종료시간 - 휴일운영종료시간',
  `BSC_TM` INT NULL COMMENT '기본시간 - 주차 기본 시간(분)',
  `BSC_CHRG` INT NULL COMMENT '기본요금 - 주차 기본 요금',
  `ADD_UNIT_TM` INT NULL COMMENT '추가단위시간 - 추가 단위 시간(분)',
  `ADD_UNIT_CHRG` INT NULL COMMENT '추가단위요금 - 추가 단위 요금',
  `DAY_CHRG` INT NULL COMMENT '1일요금(전일) - 1일요금(전일)',
  `MT_CHRG` INT NULL COMMENT '월정액 - 월정액',
  `SYNC_DT` DATETIME NOT NULL COMMENT '동기화일시 - 마지막 데이터 동기화 일시',
  PRIMARY KEY (`PRK_MNG_ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='JJ_주차장운영정보 - 데이터허브에서 동기화된 주차장 운영 정보를 저장하는 테이블';

CREATE TABLE `TB_JJ_PKLT_REALTM` (
  `PRK_MNG_ID` VARCHAR(30) NOT NULL COMMENT '주차장관리ID - 주차장 관리 아이디',
  `PRK_CMPRT_CO` INT NOT NULL COMMENT '총주차구획수 - 총주차구획수',
  `PRK_POSBL_CMPRT_CO` INT NOT NULL COMMENT '총주차가능구획수 - 총주차가능구획수',
  `SYNC_DT` DATETIME NOT NULL COMMENT '동기화일시 - 마지막 데이터 동기화 일시',
  PRIMARY KEY (`PRK_MNG_ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='JJ_주차장실시간정보 - 데이터허브에서 동기화된 주차장 실시간 정보를 저장하는 테이블';

CREATE TABLE `TB_JJ_PKLT_SYNC_HSTRY` (
  `SYNC_HSTRY_NO` BIGINT NOT NULL AUTO_INCREMENT COMMENT '동기화이력번호 - 동기화 이력 고유 번호 (AUTO_INCREMENT)',
  `SYNC_DT` DATETIME NOT NULL COMMENT '동기화일시 - 동기화 수행 일시',
  `SYNC_RSLT_CD` CHAR(2) NOT NULL COMMENT '동기화결과코드 - 성공/실패 결과 코드',
  `PRCS_NOCS` INT NULL COMMENT '처리건수 - 동기화 처리된 레코드 수',
  `ERR_CN` VARCHAR(2000) NULL COMMENT '오류내용 - 오류 발생 시 오류 내용',
  PRIMARY KEY (`SYNC_HSTRY_NO`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='JJ_공영주차장동기화이력 - 공영주차장 정보 동기화 이력을 관리하는 테이블';

CREATE TABLE `TB_JJ_EVCHGR_BSC` (
  `CHGR_MNG_NO` VARCHAR(50) NOT NULL COMMENT '충전기관리번호 - 충전기 관리번호',
  `ZONE_ID` VARCHAR(50) NOT NULL COMMENT '구역ID - 주차장 구역 ID(주차장관리ID + 층 + 구역)',
  `CHRSTN_NM` VARCHAR(100) NULL COMMENT '충전소명 - 환경공단 전기차 충전소명',
  `CHRSTN_ID` VARCHAR(20) NULL COMMENT '충전소ID - 환경공단 전기차 충전소 ID',
  `CHGR_ID` VARCHAR(20) NULL COMMENT '충전기ID - 환경공단 충전기 ID',
  `CHGR_TYPE_CD` CHAR(2) NOT NULL COMMENT '충전기유형코드 - 완속/급속 등 충전기 유형 코드',
  `ADDR` VARCHAR(150) NULL COMMENT '주소 - 충전기 설치 주소',
  `ADDR_DTL` VARCHAR(200) NULL COMMENT '주소상세 - 충전소 상세 주소',
  `DTL_LOC_EXPLN` VARCHAR(200) NULL COMMENT '상세위치설명 - 충전기 상세 위치 설명',
  `LAT` DECIMAL(15,10) NULL COMMENT '위도 - 충전기 위치 위도 좌표',
  `LOT` DECIMAL(15,10) NULL COMMENT '경도 - 충전기 위치 경도 좌표',
  `USE_AVLBL_TM` VARCHAR(50) NULL COMMENT '이용가능시간 - 충전기 이용 가능 시간',
  `INST_ID` VARCHAR(20) NULL COMMENT '기관아이디 - 환경공단 제공 기관 아이디',
  `INST_NM` VARCHAR(50) NULL COMMENT '기관명 - 환경공단 제공 기관명',
  `OPER_INST_NM` VARCHAR(50) NULL COMMENT '운영기관명 - 충전소 운영기관명',
  `OPER_INST_TELNO` VARCHAR(20) NULL COMMENT '운영기관연락처 - 충전소 운영기관 연락처',
  `CHGR_STTS_CD` CHAR(1) NULL COMMENT '충전기상태코드 - 충전기 상태 코드',
  `STTS_UPD_DT` DATETIME NULL COMMENT '상태갱신일시 - 충전기 상태 갱신 일시',
  `LAST_CHRG_BGNG_DT` DATETIME NULL COMMENT '마지막 충전시작일시 - 충전기 마지막 충전시작일시',
  `LAST_CHRG_END_DT` DATETIME NULL COMMENT '마지막 충전종료일시 - 충전기 마지막 충전종료일시',
  `NOW_CHRG_BGNG_DT` DATETIME NULL COMMENT '충전중 시작일시 - 충전기 충전중 시작일시',
  `CHRG_CAPA` VARCHAR(20) NULL COMMENT '충전용량 - 충전기 출력/충전용량',
  `CHRG_MTHD_CD` CHAR(10) NULL COMMENT '충전방식코드 - 충전 방식 코드',
  `RGN_CD` CHAR(2) NULL COMMENT '지역코드 - 지역 코드',
  `RGN_SE_DTL_CD` CHAR(5) NULL COMMENT '지역구분상세코드 - 지역 구분 상세 코드',
  `CHRSTN_SE_CD` CHAR(2) NULL COMMENT '충전소구분코드 - 충전소 구분 코드',
  `CHRSTN_SE_DTL_CD` CHAR(4) NULL COMMENT '충전소구분상세코드 - 충전소 구분 상세 코드',
  `PRK_FEE_FREE_YN` CHAR(1) NULL COMMENT '주차료무료여부 - 주차료 무료 여부',
  `CHRSTN_GUIDE_CN` VARCHAR(500) NULL COMMENT '충전소안내 - 충전소 안내 내용',
  `USER_LMT_YN` CHAR(1) NULL COMMENT '이용자제한여부 - 이용자 제한 여부',
  `USE_LMT_RSN` VARCHAR(100) NULL COMMENT '이용제한사유 - 이용 제한 사유',
  `DEL_YN` CHAR(1) NULL COMMENT '삭제여부 - 충전기 정보 삭제 여부',
  `DEL_RSN` VARCHAR(100) NULL COMMENT '삭제사유 - 충전기 정보 삭제 사유',
  `CNVNC_PRV_YN` CHAR(1) NULL COMMENT '편의제공여부 - 편의 제공 여부',
  `INSTL_YR` CHAR(4) NULL COMMENT '설치년도 - 충전기 설치년도',
  `FLR_CNT` VARCHAR(50) NULL COMMENT '층수 - 지상/지하 층수',
  `FLR_SE_CD` CHAR(2) NULL COMMENT '층구분코드 - 지상/지하 구분 코드',
  `SYNC_DT` DATETIME NULL COMMENT '동기화일시 - 마지막 동기화 일시',
  `RGTR_ID` VARCHAR(20) NOT NULL COMMENT '등록자아이디 - 등록자아이디',
  `REG_DT` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '등록일시 - 등록일시',
  `MDFR_ID` VARCHAR(20) NULL COMMENT '수정자아이디 - 수정자아이디',
  `MDFCN_DT` DATETIME NULL COMMENT '수정일시 - 수정일시',
  PRIMARY KEY (`CHGR_MNG_NO`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='JJ_EV충전기기본 - 데이터허브에서 동기화된 EV충전기 기본 정보를 저장하는 테이블';

CREATE TABLE `TB_JJ_EVCHGR_STTS` (
  `CHGR_STTS_NO` BIGINT NOT NULL AUTO_INCREMENT COMMENT '충전기상태번호 - 상태 레코드 고유 번호 (AUTO_INCREMENT)',
  `CHGR_MNG_NO` VARCHAR(50) NOT NULL COMMENT '충전기관리번호 - 충전기 관리번호',
  `INST_ID` VARCHAR(20) NULL COMMENT '기관아이디 - 환경공단 제공 기관 아이디',
  `CHRSTN_ID` VARCHAR(20) NULL COMMENT '충전소ID - 상태 수집 대상 충전소 ID',
  `CHGR_ID` VARCHAR(20) NULL COMMENT '충전기ID - 상태 수집 대상 충전기 ID',
  `CHGR_STTS_CD` CHAR(1) NULL COMMENT '충전기상태코드 - 충전기 상태 코드',
  `STTS_UPD_DT` DATETIME NULL COMMENT '상태갱신일시 - 환경공단 충전기 상태 갱신 일시',
  `LAST_CHRG_BGNG_DT` DATETIME NULL COMMENT '마지막충전시작일시 - 마지막 충전 시작 일시',
  `LAST_CHRG_END_DT` DATETIME NULL COMMENT '마지막충전종료일시 - 마지막 충전 종료 일시',
  `NOW_CHRG_BGNG_DT` DATETIME NULL COMMENT '충전중시작일시 - 현재 충전 중 시작 일시',
  `SYNC_DT` DATETIME NOT NULL COMMENT '동기화일시 - 상태 정보 동기화 일시',
  PRIMARY KEY (`CHGR_STTS_NO`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='JJ_EV충전기상태 - 데이터허브에서 동기화된 EV충전기 운영 상태 정보를 저장하는 테이블';

CREATE TABLE `TB_JJ_VIDEO_ANLYS_EVT` (
  `VIDEO_EVT_NO` BIGINT NOT NULL AUTO_INCREMENT COMMENT '영상이벤트번호 - 영상분석 이벤트 고유 번호 (AUTO_INCREMENT)',
  `ZONE_ID` VARCHAR(50) NOT NULL COMMENT '구역ID - 주차장 구역 ID(주차장관리ID + 층 + 구역)',
  `VIDEO_EVT_TYPE_CD` VARCHAR(3) NOT NULL COMMENT '영상분석이벤트코드 - 이상행동/화재/연기/차량사고 등 영상 분석 유형 코드',
  `OCRN_DT` DATETIME NOT NULL COMMENT '발생일시 - 이벤트 발생 일시',
  `RCPTN_DT` DATETIME NOT NULL COMMENT '수신일시 - 플랫폼 수신 일시',
  PRIMARY KEY (`VIDEO_EVT_NO`),
  KEY `IX_VIDEO_EVT_OCRN` (`OCRN_DT`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='JJ_영상분석이벤트 - 이상행동·화재·연기·차량사고 등 영상분석 모델에서 수신한 원천 이벤트를 저장하는 테이블';

CREATE TABLE `TB_JJ_SND_ANLYS_EVT` (
  `SND_EVT_NO` BIGINT NOT NULL AUTO_INCREMENT COMMENT '음원이벤트번호 - 음원분석 이벤트 고유 번호 (AUTO_INCREMENT)',
  `ZONE_ID` VARCHAR(50) NOT NULL COMMENT '구역ID - 주차장 구역 ID(주차장관리ID + 층 + 구역)',
  `SND_EVT_TYPE_CD` CHAR(2) NOT NULL COMMENT '음원센서이벤트코드 - 비명/충돌음/폭발음 등 이상음원 유형 코드',
  `DRCT_CD` CHAR(3) NULL COMMENT '음원방향코드 - 이상음원 발생 방향 코드 (미수신 시 NULL)',
  `SMLRT_RT` DECIMAL(5,2) NULL COMMENT '유사도 - 이상음원 발생시 학습되어있는 음원과의 유사도(%) (미수신 시 NULL)',
  `OCRN_DT` DATETIME NOT NULL COMMENT '발생일시 - 이벤트 발생 일시',
  `RCPTN_DT` DATETIME NOT NULL COMMENT '수신일시 - 플랫폼 수신 일시',
  PRIMARY KEY (`SND_EVT_NO`),
  KEY `IX_SND_EVT_OCRN` (`OCRN_DT`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='JJ_음원분석이벤트 - 비명·충돌음·폭발음 등 이상음원 분석 결과 원천 이벤트를 저장하는 테이블';

CREATE TABLE `TB_JJ_CO_DTCT_EVT` (
  `CO_EVT_NO` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'CO이벤트번호 - CO 감지 이벤트 고유 번호 (AUTO_INCREMENT)',
  `ZONE_ID` VARCHAR(50) NOT NULL COMMENT '구역ID - 주차장 구역 ID(주차장관리ID + 층 + 구역)',
  `CO_CNCN` DECIMAL(8,2) NOT NULL COMMENT 'CO2농도 - 측정된 CO2 농도 (ppm)',
  `OCRN_DT` DATETIME NOT NULL COMMENT '발생일시 - 이벤트 발생 일시',
  `RCPTN_DT` DATETIME NOT NULL COMMENT '수신일시 - 플랫폼 수신 일시',
  PRIMARY KEY (`CO_EVT_NO`),
  KEY `IX_CO_EVT_OCRN` (`OCRN_DT`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='JJ_CO감지이벤트 - CO 농도 이상 감지 원천 이벤트를 저장하는 테이블';

CREATE TABLE `TB_JJ_FNLEVT_BSC` (
  `FNLEVT_NO` BIGINT NOT NULL AUTO_INCREMENT COMMENT '최종이벤트번호 - 다중분석을 통해 생성된 최종 이벤트 고유 번호 (AUTO_INCREMENT)',
  `ZONE_ID` VARCHAR(50) NOT NULL COMMENT '구역ID - 주차장 구역 ID(주차장관리ID + 층 + 구역)',
  `STTN_ID` VARCHAR(50) NOT NULL COMMENT '상황ID - 상황 아이디',
  `STTN_CD` VARCHAR(30) NOT NULL COMMENT '상황코드 - EV_FIRE_RUNAWAY 등 정의서 코드',
  `RISK_LVL_CD` CHAR(2) NOT NULL COMMENT '위험단계코드 - 정상/관심/주의/경계/위험 단계 코드',
  `PRCS_STTS_CD` CHAR(2) NOT NULL COMMENT '처리상태코드 - 접수/처리중/완료/오탐 처리 상태 코드',
  `OCRN_DT` DATETIME NOT NULL COMMENT '발생일시 - 최종 이벤트 발생 일시',
  `VIDEO_EVT_NO` BIGINT NULL COMMENT '영상이벤트번호 - 연계된 영상분석 원천 이벤트 번호',
  `SND_EVT_NO` BIGINT NULL COMMENT '음원이벤트번호 - 연계된 음원분석 원천 이벤트 번호',
  `CO_EVT_NO` BIGINT NULL COMMENT 'CO이벤트번호 - 연계된 CO감지 원천 이벤트 번호',
  `SMS_SNDNG_YN` CHAR(1) NOT NULL COMMENT 'SMS발송여부 - 최종 이벤트에 대한 SMS 자동 발송 여부',
  `CMPTN_DT` DATETIME NULL COMMENT '완료일시 - 이벤트 처리 완료 일시',
  `RGTR_ID` VARCHAR(20) NOT NULL COMMENT '등록자아이디 - 등록자아이디',
  `REG_DT` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '등록일시 - 등록일시',
  `MDFR_ID` VARCHAR(20) NULL COMMENT '수정자아이디 - 수정자아이디',
  `MDFCN_DT` DATETIME NULL COMMENT '수정일시 - 수정일시',
  PRIMARY KEY (`FNLEVT_NO`),
  UNIQUE KEY `UK_FNLEVT_BSC_STTN_ID` (`STTN_ID`),
  KEY `IX_FNLEVT_OCRN` (`OCRN_DT`),
  KEY `IX_FNLEVT_ZONE_OCRN` (`ZONE_ID`, `OCRN_DT`),
  CONSTRAINT `CK_FNLEVT_BSC_SMS_SNDNG_YN` CHECK (`SMS_SNDNG_YN` IN ('Y','N'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='JJ_최종이벤트 - AI 다중분석을 통해 생성된 최종 이벤트 및 위험 단계를 저장하는 테이블';

CREATE TABLE `TB_JJ_EVT_PRCS_HSTRY` (
  `PRCS_HSTRY_NO` BIGINT NOT NULL AUTO_INCREMENT COMMENT '처리이력번호 - 처리 이력 고유 번호 (AUTO_INCREMENT)',
  `FNLEVT_NO` BIGINT NOT NULL COMMENT '최종이벤트번호 - 대상 최종 이벤트 번호',
  `BFR_PRCS_STTS_CD` CHAR(2) NOT NULL COMMENT '이전처리상태코드 - 변경 전 처리 상태 코드',
  `CHG_PRCS_STTS_CD` CHAR(2) NOT NULL COMMENT '변경처리상태코드 - 변경 후 처리 상태 코드',
  `PRCR_ID` VARCHAR(100) NOT NULL COMMENT '처리자아이디 - 상태를 변경한 사용자 ID',
  `PRCS_DT` DATETIME NOT NULL COMMENT '처리일시 - 상태 변경 일시',
  `PRCS_MEMO` VARCHAR(2000) NULL COMMENT '처리메모 - 처리 담당자 메모',
  PRIMARY KEY (`PRCS_HSTRY_NO`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='JJ_이벤트처리이력 - 최종 이벤트의 처리 상태 변경 이력(접수→처리중→완료/오탐)을 저장하는 테이블';

CREATE TABLE `TB_JJ_ACTN_RSLT` (
  `ACTN_RSLT_NO` BIGINT NOT NULL AUTO_INCREMENT COMMENT '조치결과번호 - 조치 결과 고유 번호 (AUTO_INCREMENT)',
  `FNLEVT_NO` BIGINT NOT NULL COMMENT '최종이벤트번호 - 대상 최종 이벤트 번호',
  `ONST_CNFM_CN` VARCHAR(4000) NULL COMMENT '현장확인내용 - 현장 확인 내용',
  `CHRGR_MEMO` VARCHAR(4000) NULL COMMENT '담당자메모 - 담당자 처리 메모',
  `ACTN_CMPTN_YN` CHAR(1) NOT NULL COMMENT '조치완료여부 - 조치 완료 여부 (Y/N)',
  `RGTR_ID` VARCHAR(20) NOT NULL COMMENT '등록자아이디 - 등록자아이디',
  `REG_DT` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '등록일시 - 등록일시',
  `MDFR_ID` VARCHAR(20) NULL COMMENT '수정자아이디 - 수정자아이디',
  `MDFCN_DT` DATETIME NULL COMMENT '수정일시 - 수정일시',
  PRIMARY KEY (`ACTN_RSLT_NO`),
  CONSTRAINT `CK_ACTN_RSLT_ACTN_CMPTN_YN` CHECK (`ACTN_CMPTN_YN` IN ('Y','N'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='JJ_조치결과 - SOP 수행 결과, 현장 확인 내용, 담당자 메모를 저장하는 테이블';

CREATE TABLE `TB_JJ_SOP_BSC` (
  `SOP_MNG_NO` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'SOP관리번호 - SOP 고유 관리번호 (AUTO_INCREMENT)',
  `SOP_NM` VARCHAR(200) NOT NULL COMMENT 'SOP명 - 표준 대응 절차 명칭',
  `STTN_CD` VARCHAR(30) NOT NULL COMMENT '상황코드 - SOP가 적용되는 현장상황 코드 (STTN_CD 01~10)',
  `MIN_RISK_LVL_CD` CHAR(2) NOT NULL COMMENT '최소위험단계코드 - 이 위험단계 이상일 때 SOP 적용 (RISK_LVL_CD 01~04, 상위 등급 매핑이 있으면 상위 우선)',
  `SOP_EXPLN` VARCHAR(2000) NULL COMMENT 'SOP설명 - SOP 상세 설명',
  `PRRTY_RNKY_RNK` INT NULL COMMENT '우선순위 - 동일 조건의 SOP가 여러 개일 때 우선순위 (숫자 낮을수록 우선)',
  `USE_YN` CHAR(1) NOT NULL COMMENT '사용여부 - SOP 사용 여부 (Y/N)',
  `APLCN_BGNG_YMD` CHAR(8) NULL COMMENT '적용시작일자 - SOP 적용 시작 일자',
  `APLCN_END_YMD` CHAR(8) NULL COMMENT '적용종료일자 - SOP 적용 종료 일자',
  `RGTR_ID` VARCHAR(20) NOT NULL COMMENT '등록자아이디 - 등록자아이디',
  `REG_DT` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '등록일시 - 등록일시',
  `MDFR_ID` VARCHAR(20) NULL COMMENT '수정자아이디 - 수정자아이디',
  `MDFCN_DT` DATETIME NULL COMMENT '수정일시 - 수정일시',
  PRIMARY KEY (`SOP_MNG_NO`),
  CONSTRAINT `CK_SOP_BSC_USE_YN` CHECK (`USE_YN` IN ('Y','N'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='JJ_SOP기본 - 현장상황 코드 및 최소 위험단계별 표준 대응 절차(SOP)를 저장하는 테이블';

CREATE TABLE `TB_JJ_SOP_CHKLST` (
  `CHKLST_NO` BIGINT NOT NULL AUTO_INCREMENT COMMENT '체크리스트번호 - 체크리스트 항목 고유 번호 (AUTO_INCREMENT)',
  `SOP_MNG_NO` BIGINT NOT NULL COMMENT 'SOP관리번호 - 소속 SOP 관리번호',
  `STEP_SN` INT NOT NULL COMMENT '단계순번 - 체크리스트 단계 순번',
  `ARTCL_CN` VARCHAR(2000) NOT NULL COMMENT '항목내용 - 체크리스트 항목 내용',
  `ESNTL_YN` CHAR(1) NOT NULL COMMENT '필수여부 - 필수 수행 항목 여부 (Y/N)',
  `USE_YN` CHAR(1) NOT NULL COMMENT '사용여부 - 항목 사용 여부 (Y/N)',
  `RGTR_ID` VARCHAR(20) NOT NULL COMMENT '등록자아이디 - 등록자아이디',
  `REG_DT` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '등록일시 - 등록일시',
  `MDFR_ID` VARCHAR(20) NULL COMMENT '수정자아이디 - 수정자아이디',
  `MDFCN_DT` DATETIME NULL COMMENT '수정일시 - 수정일시',
  PRIMARY KEY (`CHKLST_NO`),
  CONSTRAINT `CK_SOP_CHKLST_ESNTL_YN` CHECK (`ESNTL_YN` IN ('Y','N')),
  CONSTRAINT `CK_SOP_CHKLST_USE_YN` CHECK (`USE_YN` IN ('Y','N'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='JJ_SOP체크리스트 - SOP에 포함된 단계별 체크 항목을 저장하는 테이블';

CREATE TABLE `TB_JJ_SOP_FLFMT_HSTRY` (
  `FLFMT_HSTRY_NO` BIGINT NOT NULL AUTO_INCREMENT COMMENT '수행이력번호 - SOP 수행 이력 고유 번호 (AUTO_INCREMENT)',
  `FNLEVT_NO` BIGINT NOT NULL COMMENT '최종이벤트번호 - 대상 최종 이벤트 번호',
  `CHKLST_NO` BIGINT NOT NULL COMMENT '체크리스트번호 - 수행한 체크리스트 항목 번호',
  `FLFMT_YN` CHAR(1) NOT NULL COMMENT '수행여부 - 해당 항목 수행 여부 (Y/N)',
  `FLFMT_MEMO` VARCHAR(2000) NULL COMMENT '수행메모 - 항목 수행 시 담당자 메모',
  `FLFMT_DT` DATETIME NOT NULL COMMENT '수행일시 - 항목 수행 일시',
  `PRFMR_ID` VARCHAR(100) NOT NULL COMMENT '수행자아이디 - 수행한 사용자 ID',
  PRIMARY KEY (`FLFMT_HSTRY_NO`),
  CONSTRAINT `CK_SOP_FLFMT_HSTRY_FLFMT_YN` CHECK (`FLFMT_YN` IN ('Y','N'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='JJ_SOP수행이력 - 이벤트 처리 시 수행한 SOP 항목 체크 여부 및 메모를 저장하는 테이블';

CREATE TABLE `TB_JJ_EVT_SOP_MPNG` (
  `MPNG_NO` BIGINT NOT NULL AUTO_INCREMENT COMMENT '매핑번호 - 이벤트-SOP 매핑 고유 번호 (AUTO_INCREMENT)',
  `STTN_CD` VARCHAR(30) NOT NULL COMMENT '상황코드 - SOP가 적용되는 현장상황 코드 (STTN_CD 01~10)',
  `MIN_RISK_LVL_CD` CHAR(2) NOT NULL COMMENT '최소위험단계코드 - 이 위험단계 이상일 때 SOP 적용 (RISK_LVL_CD 01~04, 상위 등급 매핑이 있으면 상위 우선)',
  `SOP_MNG_NO` BIGINT NOT NULL COMMENT 'SOP관리번호 - 매핑된 SOP 관리번호',
  `USE_YN` CHAR(1) NOT NULL COMMENT '사용여부 - 매핑 사용 여부 (Y/N)',
  `RGTR_ID` VARCHAR(20) NOT NULL COMMENT '등록자아이디 - 등록자아이디',
  `REG_DT` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '등록일시 - 등록일시',
  `MDFR_ID` VARCHAR(20) NULL COMMENT '수정자아이디 - 수정자아이디',
  `MDFCN_DT` DATETIME NULL COMMENT '수정일시 - 수정일시',
  PRIMARY KEY (`MPNG_NO`),
  CONSTRAINT `CK_EVT_SOP_MPNG_USE_YN` CHECK (`USE_YN` IN ('Y','N'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='JJ_상황SOP매핑 - 현장상황 코드·최소 위험단계와 SOP를 연결하는 매핑 테이블';

CREATE TABLE `TB_JJ_SMS_RCVR` (
  `RCVR_MNG_NO` BIGINT NOT NULL AUTO_INCREMENT COMMENT '수신자관리번호 - SMS 수신자 고유 관리번호 (AUTO_INCREMENT)',
  `RCVR_GROUP_NO` BIGINT NOT NULL COMMENT '수신자그룹번호 - 소속 수신자 그룹 번호',
  `RCVR_NM` VARCHAR(100) NOT NULL COMMENT '수신자명 - 담당자 이름',
  `MBL_TELNO` VARCHAR(20) NOT NULL COMMENT '휴대전화번호 - SMS 수신 휴대전화번호',
  `RCPT_RISK_LVL_CD` CHAR(2) NULL COMMENT '수신위험단계코드 - SMS 수신 대상 최소 위험 단계 코드',
  `PRK_MNG_ID` VARCHAR(30) NULL COMMENT '주차장관리ID - 주차장 관리 아이디',
  `INTG_ADMN_YN` CHAR(1) NOT NULL COMMENT '통합관리자여부 - 전체 주차장 통합 관리자 여부 (Y/N)',
  `ACTVTN_YN` CHAR(1) NOT NULL COMMENT '활성여부 - 수신자 활성 여부 (Y/N)',
  `RGTR_ID` VARCHAR(20) NOT NULL COMMENT '등록자아이디 - 등록자아이디',
  `REG_DT` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '등록일시 - 등록일시',
  `MDFR_ID` VARCHAR(20) NULL COMMENT '수정자아이디 - 수정자아이디',
  `MDFCN_DT` DATETIME NULL COMMENT '수정일시 - 수정일시',
  PRIMARY KEY (`RCVR_MNG_NO`),
  CONSTRAINT `CK_SMS_RCVR_INTG_ADMN_YN` CHECK (`INTG_ADMN_YN` IN ('Y','N')),
  CONSTRAINT `CK_SMS_RCVR_ACTVTN_YN` CHECK (`ACTVTN_YN` IN ('Y','N'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='JJ_SMS수신자 - 주차장별 SMS 수신 담당자 및 통합 관리자 수신자 정보를 관리하는 테이블';

CREATE TABLE `TB_JJ_SMS_RCVR_GROUP` (
  `RCVR_GROUP_NO` BIGINT NOT NULL AUTO_INCREMENT COMMENT '수신자그룹번호 - 수신자 그룹 고유 번호 (AUTO_INCREMENT)',
  `GROUP_NM` VARCHAR(200) NOT NULL COMMENT '그룹명 - 수신자 그룹 명칭',
  `GROUP_TYPE_CD` CHAR(2) NOT NULL COMMENT '그룹유형코드 - 그룹 유형 코드 (주차장별/통합관리자)',
  `GROUP_EXPLN` VARCHAR(500) NULL COMMENT '그룹설명 - 그룹 설명',
  `USE_YN` CHAR(1) NOT NULL COMMENT '사용여부 - 그룹 사용 여부 (Y/N)',
  `RGTR_ID` VARCHAR(20) NOT NULL COMMENT '등록자아이디 - 등록자아이디',
  `REG_DT` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '등록일시 - 등록일시',
  `MDFR_ID` VARCHAR(20) NULL COMMENT '수정자아이디 - 수정자아이디',
  `MDFCN_DT` DATETIME NULL COMMENT '수정일시 - 수정일시',
  PRIMARY KEY (`RCVR_GROUP_NO`),
  CONSTRAINT `CK_SMS_RCVR_GROUP_USE_YN` CHECK (`USE_YN` IN ('Y','N'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='JJ_SMS수신자그룹 - SMS 수신자 그룹 정보를 관리하는 테이블 (주차장별 그룹, 통합 관리자 그룹)';

CREATE TABLE `TB_JJ_SMS_SND_REQ` (
  `SMS_DMND_NO` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'SMS요청번호 - SMS 발송 요청 고유 번호 (AUTO_INCREMENT)',
  `FNLEVT_NO` BIGINT NULL COMMENT '최종이벤트번호 - 발송 대상 최종 이벤트 번호',
  `RCVR_GROUP_NO` BIGINT NULL COMMENT '수신자그룹번호 - 그룹 발송 시 대상 SMS 수신자 그룹 번호',
  `RCVR_MBL_TELNO` VARCHAR(20) NOT NULL COMMENT '수신자휴대전화번호 - SMS 수신 휴대전화번호',
  `SNDNG_MSG_CN` VARCHAR(2000) NOT NULL COMMENT '발송메시지내용 - 발송할 SMS 메시지 내용',
  `SNDNG_TYPE_CD` CHAR(4) NOT NULL COMMENT '발송유형코드 - 자동/수동 발송 유형 코드',
  `DMND_DT` DATETIME NOT NULL COMMENT '요청일시 - SMS 발송 요청 INSERT 일시',
  `SNDNG_RSLT_CD` CHAR(2) NULL COMMENT '발송결과코드 - SMS 발송 결과 코드 (성공/실패) — SMS가 UPDATE',
  `SNDNG_CMPTN_DT` DATETIME NULL COMMENT '발송완료일시 - SMS 발송 완료 일시 — SMS가 UPDATE',
  `FAIL_RSN` VARCHAR(500) NULL COMMENT '실패사유 - 발송 실패 시 SMS가 기록하는 실패 사유',
  PRIMARY KEY (`SMS_DMND_NO`),
  KEY `IX_SMS_REQ_RSLT` (`SNDNG_RSLT_CD`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='JJ_SMS발송요청 - SMS 프로그램 연동을 위한 SMS 발송 요청 정보를 저장하는 테이블 (INSERT → 자동발송)';

CREATE TABLE `TB_JJ_SMS_SND_HSTRY` (
  `SMS_SNDNG_HSTRY_NO` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'SMS발송이력번호 - SMS 발송 이력 고유 번호 (AUTO_INCREMENT)',
  `SMS_DMND_NO` BIGINT NOT NULL COMMENT 'SMS요청번호 - SMS 발송 요청 번호',
  `RCVR_MNG_NO` BIGINT NULL COMMENT '수신자관리번호 - 수신 담당자 관리번호',
  `SNDNG_DT` DATETIME NOT NULL COMMENT '발송일시 - 최종 SMS 발송 일시',
  `SNDNG_RSLT_CD` CHAR(2) NOT NULL COMMENT '발송결과코드 - 발송 결과 코드 (성공/실패)',
  `FAIL_RSN` VARCHAR(500) NULL COMMENT '실패사유 - 발송 실패 시 실패 사유',
  PRIMARY KEY (`SMS_SNDNG_HSTRY_NO`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='JJ_SMS발송이력 - SMS 발송 결과가 업데이트된 SMS 발송 이력 테이블';

CREATE TABLE `TB_JJ_DVC_BSC` (
  `DVC_MNG_NO` VARCHAR(50) NOT NULL COMMENT '장치관리번호 - 현장 장치 고유 관리번호',
  `ZONE_ID` VARCHAR(50) NOT NULL COMMENT '구역ID - 주차장 구역 ID(주차장관리ID + 층 + 구역)',
  `DVC_TYPE_CD` CHAR(2) NOT NULL COMMENT '장치유형코드 - 카메라/음원센서/열화상/CO센서 유형 코드',
  `DVC_NM` VARCHAR(200) NOT NULL COMMENT '장치명 - 장치 명칭',
  `MKR_NM` VARCHAR(100) NULL COMMENT '제조사명 - 장치 제조사 명칭',
  `MDL_NM` VARCHAR(100) NULL COMMENT '모델명 - 장치 모델명',
  `SRLNO` VARCHAR(100) NULL COMMENT '시리얼번호 - 장치 시리얼 번호',
  `INSTL_LOC_EXPLN` VARCHAR(500) NULL COMMENT '설치위치설명 - 장치 설치 위치 상세 설명',
  `INSTL_YMD` CHAR(8) NULL COMMENT '설치일자 - 장치 설치 일자',
  `IP_ADDR` VARCHAR(50) NULL COMMENT 'IP주소 - 장치 IP 주소',
  `OPER_YN` CHAR(1) NOT NULL COMMENT '운영여부 - 장치 운영 여부 (Y/N)',
  `LAST_RCPTN_DT` DATETIME NULL COMMENT '최종수신일시 - 장치에서 이벤트·측정값·keep-alive를 마지막으로 수신한 일시 (장비 무응답 판정 기준)',
  `RGTR_ID` VARCHAR(20) NOT NULL COMMENT '등록자아이디 - 등록자아이디',
  `REG_DT` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '등록일시 - 등록일시',
  `MDFR_ID` VARCHAR(20) NULL COMMENT '수정자아이디 - 수정자아이디',
  `MDFCN_DT` DATETIME NULL COMMENT '수정일시 - 수정일시',
  PRIMARY KEY (`DVC_MNG_NO`),
  CONSTRAINT `CK_DVC_BSC_OPER_YN` CHECK (`OPER_YN` IN ('Y','N'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='JJ_장치기본 - 카메라·음원센서 등 현장 장치의 스펙 및 설치 정보를 관리하는 테이블';

CREATE TABLE `TB_JJ_DATA_LINK_STTS` (
  `LINK_STTS_MNG_NO` BIGINT NOT NULL AUTO_INCREMENT COMMENT '연계현황관리번호 - 데이터 연계 현황 고유 관리번호 (AUTO_INCREMENT)',
  `LINK_DATA_TYPE_CD` CHAR(2) NOT NULL COMMENT '연계데이터유형코드 - 연계 데이터 유형 코드 (공영주차장/EV충전기/기상/이벤트)',
  `PRK_MNG_ID` VARCHAR(30) NULL COMMENT '주차장관리ID - 주차장 관리 아이디',
  `LINK_INFO_NM` VARCHAR(200) NOT NULL COMMENT '연계정보명 - 연계 정보에 대한 정의',
  `LINK_INFO_SE_CD` CHAR(2) NULL COMMENT '연계정보구분코드 - 제공/활용 등 연계정보 구분 코드',
  `LINK_MTHD_CD` CHAR(10) NULL COMMENT '연계방식코드 - API 등 연계 방식 코드',
  `PVSN_INST_NM` VARCHAR(100) NULL COMMENT '제공기관명 - 연계 데이터 제공기관 명칭',
  `USE_INST_NM` VARCHAR(100) NULL COMMENT '활용기관명 - 연계 데이터 활용기관 명칭',
  `COLL_CYC_MIN` INT NULL COMMENT '수집주기분 - 데이터 수집 주기 (분 단위)',
  `LINK_STTS_CD` CHAR(2) NOT NULL COMMENT '연계상태코드 - 정상/오류/중단 등 현재 연계 상태 코드',
  `ERR_CN` VARCHAR(2000) NULL COMMENT '오류내용 - 연계 오류 발생 시 오류 내용',
  `RGTR_ID` VARCHAR(20) NOT NULL COMMENT '등록자아이디 - 등록자아이디',
  `REG_DT` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '등록일시 - 등록일시',
  `MDFR_ID` VARCHAR(20) NULL COMMENT '수정자아이디 - 수정자아이디',
  `MDFCN_DT` DATETIME NULL COMMENT '수정일시 - 수정일시',
  PRIMARY KEY (`LINK_STTS_MNG_NO`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='JJ_데이터연계현황 - 외부 데이터 연계 수집 주기 및 마지막 동기화 현황을 관리하는 테이블';

CREATE TABLE `TB_JJ_SYS_CD` (
  `CD_GROUP_ID` VARCHAR(50) NOT NULL COMMENT '코드그룹ID - 코드 그룹 아이디',
  `CD_GROUP_NM` VARCHAR(200) NULL COMMENT '코드그룹명 - 코드 그룹 한글 명칭',
  `CD_GROUP_EXPLN` VARCHAR(500) NULL COMMENT '코드그룹설명 - 코드 그룹 설명',
  `USE_YN` CHAR(1) NOT NULL COMMENT '사용여부 - 코드 사용 여부 (Y/N)',
  `RGTR_ID` VARCHAR(20) NOT NULL COMMENT '등록자아이디 - 등록자아이디',
  `REG_DT` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '등록일시 - 등록일시',
  `MDFR_ID` VARCHAR(20) NULL COMMENT '수정자아이디 - 수정자아이디',
  `MDFCN_DT` DATETIME NULL COMMENT '수정일시 - 수정일시',
  PRIMARY KEY (`CD_GROUP_ID`),
  CONSTRAINT `CK_SYS_CD_USE_YN` CHECK (`USE_YN` IN ('Y','N'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='JJ_시스템코드 - 이벤트유형·처리상태·장치상태·위험단계 등 시스템 공통 코드를 관리하는 테이블';

CREATE TABLE `TB_JJ_SYS_CD_DTL` (
  `CD_ID` VARCHAR(50) NOT NULL COMMENT '코드ID - 코드 아이디',
  `CD_GROUP_ID` VARCHAR(50) NOT NULL COMMENT '코드그룹ID - 코드 그룹 아이디',
  `CD` VARCHAR(20) NOT NULL COMMENT '코드 - 코드 값',
  `CD_NM` VARCHAR(200) NOT NULL COMMENT '코드명 - 코드 한글 명칭',
  `CD_ENG_NM` VARCHAR(200) NULL COMMENT '코드영문명 - 코드 영문 명칭',
  `CD_EXPLN` VARCHAR(500) NULL COMMENT '코드설명 - 코드 설명',
  `SORT_SN` INT NULL COMMENT '정렬순번 - 화면 표출 정렬 순번',
  `USE_YN` CHAR(1) NOT NULL COMMENT '사용여부 - 코드 사용 여부 (Y/N)',
  `RGTR_ID` VARCHAR(20) NOT NULL COMMENT '등록자아이디 - 등록자아이디',
  `REG_DT` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '등록일시 - 등록일시',
  `MDFR_ID` VARCHAR(20) NULL COMMENT '수정자아이디 - 수정자아이디',
  `MDFCN_DT` DATETIME NULL COMMENT '수정일시 - 수정일시',
  PRIMARY KEY (`CD_ID`),
  UNIQUE KEY `UK_SYS_CD_DTL` (`CD_GROUP_ID`, `CD`),
  CONSTRAINT `CK_SYS_CD_DTL_USE_YN` CHECK (`USE_YN` IN ('Y','N'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='JJ_시스템상세코드 - 그룹화된 코드 안에 상세 코드를 관리하는 테이블';

CREATE TABLE `TB_JJ_API_CALL_HSTRY` (
  `API_CALL_HSTRY_NO` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'API호출이력번호 - API 호출 이력 고유 번호 (AUTO_INCREMENT)',
  `API_ID` VARCHAR(50) NOT NULL COMMENT 'API아이디 - 호출 대상 API 아이디 (예: IF-AP-B23)',
  `USER_MNG_NO` VARCHAR(50) NULL COMMENT '사용자관리번호 - API 호출 사용자 관리번호 (시스템 호출 시 NULL)',
  `CALL_DT` DATETIME NOT NULL COMMENT '호출일시 - API 호출을 수신한 일시',
  `HTTP_MTHD_CD` CHAR(10) NOT NULL COMMENT 'HTTP메서드코드 - HTTP 요청 메서드 코드 (GET/POST/PUT/DELETE 등)',
  `DMND_URI` VARCHAR(1000) NOT NULL COMMENT '요청URI - 개인정보성 질의값을 제외한 API 요청 경로',
  `RSPNS_STTS_CD` CHAR(3) NOT NULL COMMENT '응답상태코드 - HTTP 응답 상태 코드',
  `PRCS_TIME_MS` BIGINT NOT NULL COMMENT '처리시간밀리초 - API 요청 수신부터 응답 완료까지의 처리시간(밀리초)',
  `CALL_RSLT_CD` CHAR(2) NOT NULL COMMENT '호출결과코드 - API 호출 결과 코드 (성공/실패/시간초과)',
  `ERR_CN` VARCHAR(2000) NULL COMMENT '오류내용 - 실패 시 개인정보와 내부 경로를 제거한 오류 요약 내용',
  `CNTN_IP_ADDR` VARCHAR(50) NULL COMMENT '접속IP주소 - API 호출 클라이언트 IP 주소',
  `REG_DT` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '등록일시 - API 호출 이력 등록일시',
  PRIMARY KEY (`API_CALL_HSTRY_NO`),
  CONSTRAINT `CK_API_CALL_HSTRY_PRCS_TIME_MS` CHECK (`PRCS_TIME_MS` >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='JJ_API호출이력 - 관제 웹사이트 및 외부 연계 API의 호출 요청·응답 상태와 처리시간을 저장하는 테이블';

CREATE TABLE `TB_JJ_PKLT_ZONE` (
  `ZONE_ID` VARCHAR(50) NOT NULL COMMENT '구역ID - 주차장 구역 ID(주차장관리ID + 층 + 구역)',
  `PRK_MNG_ID` VARCHAR(30) NOT NULL COMMENT '주차장관리ID - 주차장 관리 아이디',
  `ZONE_NM` VARCHAR(50) NOT NULL COMMENT '구역명 - 구역명',
  `FLR_CNT` VARCHAR(50) NOT NULL COMMENT '층수 - 지상/지하 층수',
  `FLR_SE_CD` CHAR(2) NOT NULL COMMENT '층구분코드 - 지상/지하 구분 코드',
  `ZONE_SE_CD` CHAR(1) NOT NULL COMMENT '구역 유형 - 구역 구분(1:일반주차, 2:충전구역, 9:기타)',
  `USE_YN` CHAR(1) NOT NULL COMMENT '사용여부 - 사용 여부 (Y/N)',
  `RMRK_CN` VARCHAR(1000) NULL COMMENT '비고내용 - 설명 또는 특이사항',
  `RGTR_ID` VARCHAR(20) NOT NULL COMMENT '등록자아이디 - 등록자아이디',
  `REG_DT` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '등록일시 - 등록일시',
  `MDFR_ID` VARCHAR(20) NULL COMMENT '수정자아이디 - 수정자아이디',
  `MDFCN_DT` DATETIME NULL COMMENT '수정일시 - 수정일시',
  PRIMARY KEY (`ZONE_ID`),
  CONSTRAINT `CK_PKLT_ZONE_USE_YN` CHECK (`USE_YN` IN ('Y','N'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='JJ_주차장구역정보 - 주차장별 층·구역(전기차 충전구역/일반구역) 정보를 관리하는 테이블';

CREATE TABLE `TB_JJ_EVT` (
  `EVT_ID` BIGINT NOT NULL AUTO_INCREMENT COMMENT '이벤트ID - 이벤트 고유 번호(AUTO_INCREMENT)',
  `SOU_EVT_ID` BIGINT NOT NULL COMMENT '원천이벤트ID - 영상, 음원, CO 이벤트번호',
  `SOU_EVT_TYPE_CD` VARCHAR(20) NOT NULL COMMENT '원천유형코드 - 원천 유형 코드((VURIX, SOUND, CO2, EV_CHARGER)',
  `EVT_TYPE_CD` VARCHAR(40) NOT NULL COMMENT '이벤트유형코드 - 이벤트 유형 코드',
  `DVC_MNG_NO` VARCHAR(50) NULL COMMENT '장치관리번호 - 현장 장치 고유 관리번호',
  `CHGR_MNG_NO` VARCHAR(50) NULL COMMENT '충전기관리번호 - 충전기 관리번호',
  `CHGR_STTS_NO` BIGINT NULL COMMENT '충전기상태번호 - 상태 레코드 고유 번호',
  `ZONE_ID` VARCHAR(50) NULL COMMENT '구역ID - 주차장 구역 ID(주차장관리ID + 층 + 구역)',
  `EVT_STTS_CD` VARCHAR(20) NULL COMMENT '이벤트상태코드 - ACTIVE, CLEARED, INVALID 등',
  `EVT_VAL` DECIMAL(12,3) NULL COMMENT '이벤트값 - CO₂ 농도, 음원 Z값 등 원천 측정값',
  `EVT_UNIT_CD` VARCHAR(20) NULL COMMENT '이벤트단위코드 - PPM, RATIO 등',
  `BFR_DNST_VAL` DECIMAL(12,3) NULL COMMENT '직전농도값 - CO₂ 상승률 계산용 직전 유효 측정값(ppm)',
  `MSRMT_ELPS_VAL` DECIMAL(12,3) NULL COMMENT '측정경과값 - 현재 측정과 직전 측정 사이 실제 경과 초',
  `DNST_IFLRT` DECIMAL(12,3) NULL COMMENT '농도상승률 - CO₂ 상승률 ppm/분. (현재-직전 농도)/(측정 경과 초/60), 음수는 0 보정',
  `REPT_NMTM` INT NULL COMMENT '반복횟수 - 중복 제거 후 동일 이벤트 반복 횟수. 단일은 1',
  `SIMLRTY_VAL` DECIMAL(5,4) NULL COMMENT '유사도값 - SOUND 모델의 Z값(0~1). SIMLRTY는 기관 등록 검토어',
  `QLTY_STTS_CD` VARCHAR(20) NULL COMMENT '품질상태코드 - GOOD, DEGRADED, UNKNOWN, INVALID',
  `GNRL_QLTY_CFC` DECIMAL(5,4) NULL COMMENT '일반품질계수 - 기본 1.0, 지연 0.8, 품질미상 0.6. 무효 이벤트는 제외',
  `SIMLRTY_CFC` DECIMAL(5,4) NULL COMMENT '유사도계수 - 음원 Z구간별 1.0/0.9/0.8/0.6/0.4',
  `QLTY_CFC` DECIMAL(5,4) NULL COMMENT '최종품질계수 - SOUND는 일반 품질 계수와 Z 계수의 곱',
  `BSC_SCR` INT NULL COMMENT '기본점수 - 이벤트 코드·CO₂ 구간별 BaseScore',
  `IFLRT_CRCT_SCR` INT NULL COMMENT '상승률보정점수 - CO₂ 상승률 TrendBonus, 기타 0',
  `REPT_CRCT_SCR` INT NULL COMMENT '반복보정점수 - 중복 제외 반복횟수에 대한 RepeatBonus',
  `EVT_SCR` INT NULL COMMENT '이벤트점수 - round(BaseScore×QualityFactor)+추세+반복, 0~100',
  `EVT_OCRN_DT` DATETIME NULL COMMENT '이벤트발생일시 - 결합·상황 시작 기준. 저장은 UTC 권장',
  `RCPTN_DT` DATETIME NULL COMMENT '수신일시 - 데이터허브 수신 시각',
  `DPCN_ID` VARCHAR(50) NULL COMMENT '중복ID - 원천·장치·코드·위치·페이로드 해시 조합',
  `PRCS_STTS_CD` VARCHAR(20) NULL COMMENT '처리상태코드 - RECEIVED, SCORED, JOINED, EXCLUDED 등',
  `ORGNL_EVT_JSON` JSON NULL COMMENT '원문이벤트 - 원천 메시지',
  PRIMARY KEY (`EVT_ID`),
  KEY `IX_EVT_ZONE_OCRN` (`ZONE_ID`, `EVT_OCRN_DT`),
  KEY `IX_EVT_DPCN` (`DPCN_ID`, `EVT_OCRN_DT`),
  KEY `IX_EVT_SOU` (`SOU_EVT_TYPE_CD`, `SOU_EVT_ID`),
  KEY `IX_EVT_DVC_TYPE` (`DVC_MNG_NO`, `EVT_TYPE_CD`, `EVT_OCRN_DT`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='JJ_공통정규화이벤트 - 원천 이벤트(영상·음원·CO2·충전기·장비상태)를 공통 형식으로 정규화하고 이벤트 점수를 저장하는 테이블';

CREATE TABLE `TB_JJ_STTN` (
  `STTN_ID` VARCHAR(50) NOT NULL COMMENT '상황ID - 상황 아이디',
  `ZONE_ID` VARCHAR(50) NOT NULL COMMENT '구역ID - 주차장 구역 ID(주차장관리ID + 층 + 구역)',
  `CHGR_MNG_NO` VARCHAR(50) NULL COMMENT '충전기관리번호 - 충전기 관리번호',
  `STTN_CD` VARCHAR(30) NOT NULL COMMENT '상황코드 - EV_FIRE_RUNAWAY 등 정의서 코드',
  `RPRS_EVT_ID` BIGINT NOT NULL COMMENT '대표이벤트ID - 대표 이벤트 아이디(FK: TB_JJ_EVT/EVT_ID)',
  `STTN_STTS_CD` VARCHAR(20) NOT NULL COMMENT '상황상태코드 - OPEN, UPDATED, ACKNOWLEDGED, RESOLVED, CLOSED',
  `FRST_OCRN_DT` DATETIME NOT NULL COMMENT '최초발생일시 - 관련 이벤트 중 최초 EventTime',
  `LAST_MDFCN_DT` DATETIME NOT NULL COMMENT '최종수정일시 - 최근 재평가 시각',
  `END_DT` DATETIME NULL COMMENT '종료일시 - 종료 조건 만족 시각',
  `NOW_RISK_SCR` INT NULL COMMENT '현재위험점수 - 0~100. 점수 규칙 미정이면 NULL 허용',
  `NOW_RISK_GRD_CD` VARCHAR(20) NULL COMMENT '현재위험등급코드 - NORMAL~CRITICAL. 점수 산정 대기 시 NULL',
  `RUL_VER_ID` VARCHAR(30) NOT NULL COMMENT '규칙버전ID - 상황 생성 시점에 고정한 규칙 버전',
  `CALC_STTS_CD` VARCHAR(20) NOT NULL COMMENT '산출상태코드 - COMPLETE, PENDING_SCORE_RULE',
  PRIMARY KEY (`STTN_ID`),
  KEY `IX_STTN_ZONE_STTS` (`ZONE_ID`, `STTN_STTS_CD`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='JJ_현장상황 - 같은 구역·시간대 이벤트를 결합한 현장상황과 현재 위험도를 관리하는 테이블';

CREATE TABLE `TB_JJ_STTN_EVT` (
  `STTN_EVT_ID` VARCHAR(50) NOT NULL COMMENT '상황이벤트ID - 상황 이벤트 아이디(상황-이벤트 연결)',
  `STTN_ID` VARCHAR(50) NOT NULL COMMENT '상황ID - 상황 아이디',
  `EVT_ID` BIGINT NOT NULL COMMENT '이벤트ID - 이벤트 아이디',
  `BSS_ROLE_CD` VARCHAR(15) NULL COMMENT '근거역할코드 - PRIMARY 또는 SUPPORT',
  `LNKG_YN` CHAR(1) NULL COMMENT '결합여부 - Y면 산출 근거로 사용, N이면 제외 이력',
  `TM_DIFF_VL` DECIMAL(9,3) NULL COMMENT '시간차이값 - 대표 이벤트와 근거 이벤트의 EventTime 차이 초',
  `EXCL_RSN` VARCHAR(300) NULL COMMENT '제외사유 - 결합에서 제외한 이유',
  `CRT_DT` DATETIME NULL COMMENT '생성일시 - DB 저장 UTC 기준',
  PRIMARY KEY (`STTN_EVT_ID`),
  UNIQUE KEY `UK_STTN_EVT` (`STTN_ID`, `EVT_ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='JJ_상황근거이벤트 - 현장상황과 정규화 이벤트의 연결(대표·보조, 반영 여부)을 저장하는 테이블';

CREATE TABLE `TB_JJ_RISK_CALC_HSTRY` (
  `RISK_CALC_ID` VARCHAR(50) NOT NULL COMMENT '위험도산출ID - 위험도 산출 아이디',
  `STTN_ID` VARCHAR(50) NOT NULL COMMENT '상황ID - 상황 아이디',
  `ZONE_ID` VARCHAR(50) NOT NULL COMMENT '구역ID - 주차장 구역 ID(주차장관리ID + 층 + 구역)',
  `RUL_VER_ID` VARCHAR(30) NOT NULL COMMENT '규칙버전ID - 산출에 사용한 버전',
  `RPRS_EVT_ID` BIGINT NOT NULL COMMENT '대표이벤트ID - 산출을 대표하는 이벤트 외래키',
  `B_BSC_RISK_SCR` INT NULL COMMENT '기본위험점수B - 관련 이벤트 EventScore 최댓값',
  `X_CRS_SOU_SCR` INT NULL COMMENT '교차원천점수X - 독립 원천 1/2/3종에 따른 0/10/20',
  `C_CHGR_SCR` INT NULL COMMENT '충전상황점수C - 동일 충전면의 유효 충전중 관련성에 따른 0/5',
  `SUM_RISK_SCR` INT NULL COMMENT '위험점수합계 - B+X+C, 제한 전 합계. 예: 102',
  `LMT_RISK_SCR` INT NULL COMMENT '제한위험점수 - 정의서 산식에 따른 0~100 제한 후 점수',
  `UPLMT_RISK_SCR` INT NULL COMMENT '상한위험점수 - 적용 상황 상한. 미적용이면 NULL',
  `LLMT_RISK_SCR` INT NULL COMMENT '하한위험점수 - 적용 안전 하한. 미적용이면 NULL',
  `RSLT_RISK_SCR` INT NULL COMMENT '최종위험점수 - 상·하한 반영 결과. 미산정이면 NULL',
  `RISK_GRD_CD` VARCHAR(20) NULL COMMENT '위험등급코드 - NORMAL, WATCH, CAUTION, WARNING, CRITICAL',
  `CALC_STTS_CD` VARCHAR(25) NULL COMMENT '산출상태코드 - COMPLETE 또는 PENDING_SCORE_RULE',
  `CALC_RSN` VARCHAR(500) NULL COMMENT '산출사유 - 적용 상한·하한 또는 미산정 사유',
  `CALC_EXPLN_JSON` JSON NULL COMMENT '산출설명JSON - 사용 이벤트와 수치 계산식의 구조화 근거',
  `CALC_DT` DATETIME NULL COMMENT '산출일시 - DB 저장 UTC 기준',
  PRIMARY KEY (`RISK_CALC_ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='JJ_위험도산출이력 - 현장상황별 위험도 산정(B+X+C, 상·하한, 등급) 이력을 저장하는 테이블';

CREATE TABLE `TB_JJ_RUL_VER` (
  `PKLT_ID` VARCHAR(30) NOT NULL COMMENT '주차장 ID - 규칙을 적용하는 주차장 범위',
  `RUL_VER_ID` VARCHAR(30) NOT NULL COMMENT '규칙 버전 ID - 버전 식별자',
  `RUL_VER_NM` VARCHAR(100) NULL COMMENT '규칙 버전 명칭 - 예: 현장센서 위험도 규칙 v1.1',
  `APLCN_BGNG_DT` DATETIME NULL COMMENT '적용 시작 일시 - 적용 시작시각',
  `APLCN_END_DT` DATETIME NULL COMMENT '적용 종료 일시 - 종료 전이면 NULL',
  `APRV_STTS_CD` VARCHAR(20) NULL COMMENT '승인 상태 코드 - DRAFT, APPROVED, RETIRED, SAMPLE',
  `CHG_RSN` VARCHAR(500) NULL COMMENT '변경 사유 - 규칙 버전 변경 사유',
  `RUL_STNG_JSON` JSON NULL COMMENT '규칙 설정 JSON - 전체 규칙 묶음과 파라미터 스냅샷',
  `EXM_YN` CHAR(1) NULL COMMENT '예시 여부 - Y인 레코드는 예시 데이터이며 운영 미적용',
  PRIMARY KEY (`PKLT_ID`, `RUL_VER_ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='JJ_위험도규칙버전 - 주차장별 위험도 산정 규칙 버전과 규칙 전체(JSON)를 관리하는 테이블';

CREATE TABLE `TB_JJ_CRSP_ACTN_HSTRY` (
  `CRSP_ACTN_ID` VARCHAR(40) NOT NULL COMMENT '대응 조치 ID - 관제 알림·ACK·출동·종료 이력 키',
  `STTN_ID` VARCHAR(50) NOT NULL COMMENT '상황 ID - 대상 상황',
  `ACTN_TYPE_CD` VARCHAR(25) NULL COMMENT '조치 유형 코드 - REVIEW(관심), POPUP(주의), NOTIFY(경계), ALARM(심각) - 등급 상승 시 대응 요청 유형',
  `ACTN_STTS_CD` VARCHAR(20) NULL COMMENT '조치 상태 코드 - REQUESTED(요청) → ACKNOWLEDGED(확인) → DONE(완료) / CANCELLED(오탐) / EXPIRED(자동종료). 한 행을 갱신',
  `ACTN_TRGT` VARCHAR(100) NULL COMMENT '조치 대상 - 관제 역할 또는 담당팀. 개인 연락처 대신 역할명 권장',
  `DMND_DT` DATETIME NULL COMMENT '요청 일시 - 요청 또는 알림 시각',
  `IDNTY_DT` DATETIME NULL COMMENT '확인 일시 - 담당자가 대응을 확인한 시각 (ACKNOWLEDGED 시 기록)',
  `END_DT` DATETIME NULL COMMENT '조치 종료 일시 - 조치 완료·오탐·자동종료 시각 (DONE/CANCELLED/EXPIRED 시 기록)',
  `ACTN_OPNN` TEXT NULL COMMENT '조치 의견 - 관제자의 처리 내용',
  `OPRTR_ID` VARCHAR(40) NULL COMMENT '처리자ID - 관제 사용자 식별자. 접근통제 필요',
  PRIMARY KEY (`CRSP_ACTN_ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='JJ_관제 대응 이력 - 현장상황별 관제 대응 요청·확인·종료 이력을 저장하는 테이블';

ALTER TABLE `TB_JJ_USER_BSC` ADD CONSTRAINT `FK_USER_BSC_AUTHRT_CD` FOREIGN KEY (`AUTHRT_CD`) REFERENCES `TB_JJ_USER_AUTHRT_CD` (`AUTHRT_CD`);
ALTER TABLE `TB_JJ_MENU_BSC` ADD CONSTRAINT `FK_MENU_BSC_UPPER_MENU_ID` FOREIGN KEY (`UPPER_MENU_ID`) REFERENCES `TB_JJ_MENU_BSC` (`MENU_ID`);
ALTER TABLE `TB_JJ_MENU_AUTHRT_MPNG` ADD CONSTRAINT `FK_MENU_AUTHRT_MPNG_AUTHRT_CD` FOREIGN KEY (`AUTHRT_CD`) REFERENCES `TB_JJ_USER_AUTHRT_CD` (`AUTHRT_CD`);
ALTER TABLE `TB_JJ_LGN_HSTRY` ADD CONSTRAINT `FK_LGN_HSTRY_USER_MNG_NO` FOREIGN KEY (`USER_MNG_NO`) REFERENCES `TB_JJ_USER_BSC` (`USER_MNG_NO`);
ALTER TABLE `TB_JJ_EVCHGR_BSC` ADD CONSTRAINT `FK_EVCHGR_BSC_ZONE_ID` FOREIGN KEY (`ZONE_ID`) REFERENCES `TB_JJ_PKLT_ZONE` (`ZONE_ID`);
ALTER TABLE `TB_JJ_EVCHGR_STTS` ADD CONSTRAINT `FK_EVCHGR_STTS_CHGR_MNG_NO` FOREIGN KEY (`CHGR_MNG_NO`) REFERENCES `TB_JJ_EVCHGR_BSC` (`CHGR_MNG_NO`);
ALTER TABLE `TB_JJ_VIDEO_ANLYS_EVT` ADD CONSTRAINT `FK_VIDEO_ANLYS_EVT_ZONE_ID` FOREIGN KEY (`ZONE_ID`) REFERENCES `TB_JJ_PKLT_ZONE` (`ZONE_ID`);
ALTER TABLE `TB_JJ_SND_ANLYS_EVT` ADD CONSTRAINT `FK_SND_ANLYS_EVT_ZONE_ID` FOREIGN KEY (`ZONE_ID`) REFERENCES `TB_JJ_PKLT_ZONE` (`ZONE_ID`);
ALTER TABLE `TB_JJ_CO_DTCT_EVT` ADD CONSTRAINT `FK_CO_DTCT_EVT_ZONE_ID` FOREIGN KEY (`ZONE_ID`) REFERENCES `TB_JJ_PKLT_ZONE` (`ZONE_ID`);
ALTER TABLE `TB_JJ_FNLEVT_BSC` ADD CONSTRAINT `FK_FNLEVT_BSC_ZONE_ID` FOREIGN KEY (`ZONE_ID`) REFERENCES `TB_JJ_PKLT_ZONE` (`ZONE_ID`);
ALTER TABLE `TB_JJ_FNLEVT_BSC` ADD CONSTRAINT `FK_FNLEVT_BSC_VIDEO_EVT_NO` FOREIGN KEY (`VIDEO_EVT_NO`) REFERENCES `TB_JJ_VIDEO_ANLYS_EVT` (`VIDEO_EVT_NO`);
ALTER TABLE `TB_JJ_FNLEVT_BSC` ADD CONSTRAINT `FK_FNLEVT_BSC_SND_EVT_NO` FOREIGN KEY (`SND_EVT_NO`) REFERENCES `TB_JJ_SND_ANLYS_EVT` (`SND_EVT_NO`);
ALTER TABLE `TB_JJ_FNLEVT_BSC` ADD CONSTRAINT `FK_FNLEVT_BSC_CO_EVT_NO` FOREIGN KEY (`CO_EVT_NO`) REFERENCES `TB_JJ_CO_DTCT_EVT` (`CO_EVT_NO`);
ALTER TABLE `TB_JJ_EVT_PRCS_HSTRY` ADD CONSTRAINT `FK_EVT_PRCS_HSTRY_FNLEVT_NO` FOREIGN KEY (`FNLEVT_NO`) REFERENCES `TB_JJ_FNLEVT_BSC` (`FNLEVT_NO`);
ALTER TABLE `TB_JJ_ACTN_RSLT` ADD CONSTRAINT `FK_ACTN_RSLT_FNLEVT_NO` FOREIGN KEY (`FNLEVT_NO`) REFERENCES `TB_JJ_FNLEVT_BSC` (`FNLEVT_NO`);
ALTER TABLE `TB_JJ_SOP_CHKLST` ADD CONSTRAINT `FK_SOP_CHKLST_SOP_MNG_NO` FOREIGN KEY (`SOP_MNG_NO`) REFERENCES `TB_JJ_SOP_BSC` (`SOP_MNG_NO`);
ALTER TABLE `TB_JJ_SOP_FLFMT_HSTRY` ADD CONSTRAINT `FK_SOP_FLFMT_HSTRY_FNLEVT_NO` FOREIGN KEY (`FNLEVT_NO`) REFERENCES `TB_JJ_FNLEVT_BSC` (`FNLEVT_NO`);
ALTER TABLE `TB_JJ_SOP_FLFMT_HSTRY` ADD CONSTRAINT `FK_SOP_FLFMT_HSTRY_CHKLST_NO` FOREIGN KEY (`CHKLST_NO`) REFERENCES `TB_JJ_SOP_CHKLST` (`CHKLST_NO`);
ALTER TABLE `TB_JJ_EVT_SOP_MPNG` ADD CONSTRAINT `FK_EVT_SOP_MPNG_SOP_MNG_NO` FOREIGN KEY (`SOP_MNG_NO`) REFERENCES `TB_JJ_SOP_BSC` (`SOP_MNG_NO`);
ALTER TABLE `TB_JJ_SMS_RCVR` ADD CONSTRAINT `FK_SMS_RCVR_RCVR_GROUP_NO` FOREIGN KEY (`RCVR_GROUP_NO`) REFERENCES `TB_JJ_SMS_RCVR_GROUP` (`RCVR_GROUP_NO`);
ALTER TABLE `TB_JJ_SMS_RCVR` ADD CONSTRAINT `FK_SMS_RCVR_PRK_MNG_ID` FOREIGN KEY (`PRK_MNG_ID`) REFERENCES `TB_JJ_PKLT_FACLT` (`PRK_MNG_ID`);
ALTER TABLE `TB_JJ_SMS_SND_REQ` ADD CONSTRAINT `FK_SMS_SND_REQ_FNLEVT_NO` FOREIGN KEY (`FNLEVT_NO`) REFERENCES `TB_JJ_FNLEVT_BSC` (`FNLEVT_NO`);
ALTER TABLE `TB_JJ_SMS_SND_REQ` ADD CONSTRAINT `FK_SMS_SND_REQ_RCVR_GROUP_NO` FOREIGN KEY (`RCVR_GROUP_NO`) REFERENCES `TB_JJ_SMS_RCVR_GROUP` (`RCVR_GROUP_NO`);
ALTER TABLE `TB_JJ_SMS_SND_HSTRY` ADD CONSTRAINT `FK_SMS_SND_HSTRY_SMS_DMND_NO` FOREIGN KEY (`SMS_DMND_NO`) REFERENCES `TB_JJ_SMS_SND_REQ` (`SMS_DMND_NO`);
ALTER TABLE `TB_JJ_SMS_SND_HSTRY` ADD CONSTRAINT `FK_SMS_SND_HSTRY_RCVR_MNG_NO` FOREIGN KEY (`RCVR_MNG_NO`) REFERENCES `TB_JJ_SMS_RCVR` (`RCVR_MNG_NO`);
ALTER TABLE `TB_JJ_DVC_BSC` ADD CONSTRAINT `FK_DVC_BSC_ZONE_ID` FOREIGN KEY (`ZONE_ID`) REFERENCES `TB_JJ_PKLT_ZONE` (`ZONE_ID`);
ALTER TABLE `TB_JJ_DATA_LINK_STTS` ADD CONSTRAINT `FK_DATA_LINK_STTS_PRK_MNG_ID` FOREIGN KEY (`PRK_MNG_ID`) REFERENCES `TB_JJ_PKLT_FACLT` (`PRK_MNG_ID`);
ALTER TABLE `TB_JJ_API_CALL_HSTRY` ADD CONSTRAINT `FK_API_CALL_HSTRY_USER_MNG_NO` FOREIGN KEY (`USER_MNG_NO`) REFERENCES `TB_JJ_USER_BSC` (`USER_MNG_NO`);
ALTER TABLE `TB_JJ_PKLT_ZONE` ADD CONSTRAINT `FK_PKLT_ZONE_PRK_MNG_ID` FOREIGN KEY (`PRK_MNG_ID`) REFERENCES `TB_JJ_PKLT_FACLT` (`PRK_MNG_ID`);
ALTER TABLE `TB_JJ_EVT` ADD CONSTRAINT `FK_EVT_DVC_MNG_NO` FOREIGN KEY (`DVC_MNG_NO`) REFERENCES `TB_JJ_DVC_BSC` (`DVC_MNG_NO`);
ALTER TABLE `TB_JJ_EVT` ADD CONSTRAINT `FK_EVT_CHGR_MNG_NO` FOREIGN KEY (`CHGR_MNG_NO`) REFERENCES `TB_JJ_EVCHGR_BSC` (`CHGR_MNG_NO`);
ALTER TABLE `TB_JJ_EVT` ADD CONSTRAINT `FK_EVT_CHGR_STTS_NO` FOREIGN KEY (`CHGR_STTS_NO`) REFERENCES `TB_JJ_EVCHGR_STTS` (`CHGR_STTS_NO`);
ALTER TABLE `TB_JJ_EVT` ADD CONSTRAINT `FK_EVT_ZONE_ID` FOREIGN KEY (`ZONE_ID`) REFERENCES `TB_JJ_PKLT_ZONE` (`ZONE_ID`);
ALTER TABLE `TB_JJ_STTN` ADD CONSTRAINT `FK_STTN_ZONE_ID` FOREIGN KEY (`ZONE_ID`) REFERENCES `TB_JJ_PKLT_ZONE` (`ZONE_ID`);
ALTER TABLE `TB_JJ_STTN` ADD CONSTRAINT `FK_STTN_CHGR_MNG_NO` FOREIGN KEY (`CHGR_MNG_NO`) REFERENCES `TB_JJ_EVCHGR_BSC` (`CHGR_MNG_NO`);
ALTER TABLE `TB_JJ_RISK_CALC_HSTRY` ADD CONSTRAINT `FK_RISK_CALC_HSTRY_STTN_ID` FOREIGN KEY (`STTN_ID`) REFERENCES `TB_JJ_STTN` (`STTN_ID`);
ALTER TABLE `TB_JJ_RISK_CALC_HSTRY` ADD CONSTRAINT `FK_RISK_CALC_HSTRY_ZONE_ID` FOREIGN KEY (`ZONE_ID`) REFERENCES `TB_JJ_PKLT_ZONE` (`ZONE_ID`);
ALTER TABLE `TB_JJ_SYS_CD_DTL` ADD CONSTRAINT `FK_SYS_CD_DTL_CD_GROUP_ID` FOREIGN KEY (`CD_GROUP_ID`) REFERENCES `TB_JJ_SYS_CD` (`CD_GROUP_ID`);
ALTER TABLE `TB_JJ_STTN` ADD CONSTRAINT `FK_STTN_RPRS_EVT_ID` FOREIGN KEY (`RPRS_EVT_ID`) REFERENCES `TB_JJ_EVT` (`EVT_ID`);
ALTER TABLE `TB_JJ_FNLEVT_BSC` ADD CONSTRAINT `FK_FNLEVT_BSC_STTN_ID` FOREIGN KEY (`STTN_ID`) REFERENCES `TB_JJ_STTN` (`STTN_ID`);
ALTER TABLE `TB_JJ_STTN_EVT` ADD CONSTRAINT `FK_STTN_EVT_STTN_ID` FOREIGN KEY (`STTN_ID`) REFERENCES `TB_JJ_STTN` (`STTN_ID`);
ALTER TABLE `TB_JJ_STTN_EVT` ADD CONSTRAINT `FK_STTN_EVT_EVT_ID` FOREIGN KEY (`EVT_ID`) REFERENCES `TB_JJ_EVT` (`EVT_ID`);
ALTER TABLE `TB_JJ_CRSP_ACTN_HSTRY` ADD CONSTRAINT `FK_CRSP_ACTN_HSTRY_STTN_ID` FOREIGN KEY (`STTN_ID`) REFERENCES `TB_JJ_STTN` (`STTN_ID`);
