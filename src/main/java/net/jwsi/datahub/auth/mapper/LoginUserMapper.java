package net.jwsi.datahub.auth.mapper;

import java.time.LocalDateTime;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import net.jwsi.datahub.auth.vo.LoginHistory;
import net.jwsi.datahub.auth.vo.LoginUser;

@Mapper
public interface LoginUserMapper {
    LoginUser selectByUserId(@Param("userId") String userId);

    int selectMaxUserSeq();

    int insertUser(LoginUser user);

    int updateLogin(LoginUser user);

    int insertLoginHistory(LoginHistory history);

    int updateLogout(@Param("lgnHstryNo") Long lgnHstryNo, @Param("lgtDt") LocalDateTime lgtDt);
}
