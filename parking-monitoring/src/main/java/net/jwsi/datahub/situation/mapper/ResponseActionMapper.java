package net.jwsi.datahub.situation.mapper;

import java.time.LocalDateTime;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import net.jwsi.datahub.situation.vo.ResponseAction;

@Mapper
public interface ResponseActionMapper {
    int insertAction(ResponseAction action);

    int acknowledgeActions(@Param("sttnId") String sttnId, @Param("at") LocalDateTime at,
            @Param("oprtrId") String oprtrId, @Param("opinion") String opinion);

    int finishActions(@Param("sttnId") String sttnId, @Param("status") String status, @Param("at") LocalDateTime at,
            @Param("oprtrId") String oprtrId, @Param("opinion") String opinion);

    List<ResponseAction> selectActions(@Param("sttnId") String sttnId);
}
