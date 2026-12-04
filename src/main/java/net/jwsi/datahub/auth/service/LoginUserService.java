package net.jwsi.datahub.auth.service;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import net.jwsi.datahub.auth.mapper.LoginUserMapper;
import net.jwsi.datahub.auth.vo.LoginHistory;
import net.jwsi.datahub.auth.vo.LoginUser;
import net.jwsi.datahub.common.util.Texts;
import net.jwsi.datahub.config.DatahubProperties;

@Service
@RequiredArgsConstructor
public class LoginUserService {
    public static final String AUTH_ADMIN = "ADMIN";
    public static final String AUTH_MANAGER = "MANAGER";
    public static final String AUTH_OPERATOR = "OPERATOR";
    public static final String RESULT_SUCCESS = "01";
    public static final String RESULT_DENIED = "02";

    public static final int MAX_USER_ID = 100;
    private static final int MAX_INSERT_TRY = 3;

    private final LoginUserMapper mapper;
    private final DatahubProperties properties;

    public boolean allowed(Collection<String> groups) {
        List<String> allowed = values(properties.getAuth().getAllowedGroups());
        return allowed.isEmpty() || !Collections.disjoint(allowed, groups);
    }

    public LoginUser find(String sub) {
        return mapper.selectByUserId(sub);
    }

    public static String authorityOf(String dhubType) {
        return switch (dhubType == null ? "" : dhubType.trim().toLowerCase()) {
            case "admin" -> AUTH_ADMIN;
            case "manager" -> AUTH_MANAGER;
            default -> AUTH_OPERATOR;
        };
    }

    public static String roleName(String authrtCd) {
        if (AUTH_ADMIN.equals(authrtCd)) {
            return "관리자";
        }
        return AUTH_MANAGER.equals(authrtCd) ? "매니저" : "운영자";
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public LoginUser login(String sub, String name, String email, Collection<String> groups) {
        return login(sub, name, email, groups, null);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public LoginUser login(String sub, String name, String email, Collection<String> groups, String dhubAuthority) {
        if (sub == null || sub.isBlank() || sub.length() > MAX_USER_ID) {
            throw new IllegalArgumentException("사용자 식별값 오류");
        }
        LocalDateTime now = LocalDateTime.now();
        String userId = sub;
        String userNm = Texts.truncate(Texts.isBlank(name) ? userId : name.trim(), 100);
        String emlAddr = Texts.truncate(Texts.trimToNull(email), 200);
        String mapped = dhubAuthority != null ? dhubAuthority : mappedAuthority(groups);
        for (int i = 0; i < MAX_INSERT_TRY; i++) {
            LoginUser user = mapper.selectByUserId(userId);
            if (user != null) {
                if (!"Y".equals(user.getUseYn())) {
                    return user;
                }
                user.setUserNm(userNm);
                user.setEmlAddr(emlAddr);
                if (mapped != null) {
                    user.setAuthrtCd(mapped);
                }
                user.setLastLgnDt(now);
                mapper.updateLogin(user);
                return user;
            }
            LoginUser created = new LoginUser();
            created.setUserMngNo(String.format("U%04d", mapper.selectMaxUserSeq() + 1));
            created.setUserId(userId);
            created.setUserNm(userNm);
            created.setEmlAddr(emlAddr);
            created.setAuthrtCd(mapped == null ? AUTH_OPERATOR : mapped);
            created.setUseYn("Y");
            created.setLastLgnDt(now);
            try {
                mapper.insertUser(created);
                return created;
            } catch (DuplicateKeyException e) {
                if (i == MAX_INSERT_TRY - 1) {
                    throw e;
                }
            }
        }
        throw new IllegalStateException("사용자 등록 실패");
    }

    public Long recordLogin(String userMngNo, String ip, String result) {
        LoginHistory history = new LoginHistory();
        history.setUserMngNo(userMngNo);
        history.setLgnDt(LocalDateTime.now());
        history.setCntnIpAddr(Texts.truncate(ip, 50));
        history.setAcssRsltCd(result);
        mapper.insertLoginHistory(history);
        return history.getLgnHstryNo();
    }

    public void recordLogout(Long lgnHstryNo) {
        if (lgnHstryNo != null) {
            mapper.updateLogout(lgnHstryNo, LocalDateTime.now());
        }
    }

    private static List<String> values(List<String> list) {
        return list == null ? List.of() : list.stream().filter(v -> !Texts.isBlank(v)).map(String::trim).toList();
    }

    private String mappedAuthority(Collection<String> groups) {
        List<String> admin = values(properties.getAuth().getAdminGroups());
        if (admin.isEmpty()) {
            return null;
        }
        return Collections.disjoint(admin, groups) ? AUTH_OPERATOR : AUTH_ADMIN;
    }
}
