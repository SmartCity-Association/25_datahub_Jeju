package net.jwsi.datahub.sop.mapper;

import java.time.LocalDateTime;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import net.jwsi.datahub.sop.vo.SopChecklistItem;

@Mapper
public interface SopChecklistMapper {
    List<SopChecklistItem> selectChecklist(@Param("sopMngNo") Long sopMngNo);

    List<SopChecklistItem> selectChecklistForEvent(@Param("sopMngNo") Long sopMngNo, @Param("fnlevtNo") Long fnlevtNo);

    SopChecklistItem selectChecklistItem(@Param("chklstNo") Long chklstNo);

    int insertFulfill(@Param("fnlevtNo") Long fnlevtNo, @Param("chklstNo") Long chklstNo,
            @Param("flfmtYn") String flfmtYn, @Param("flfmtMemo") String flfmtMemo,
            @Param("flfmtDt") LocalDateTime flfmtDt, @Param("prfmrId") String prfmrId);

    int insertChecklist(@Param("sopMngNo") Long sopMngNo, @Param("stepSn") Integer stepSn,
            @Param("artclCn") String artclCn, @Param("esntlYn") String esntlYn, @Param("userId") String userId);

    int updateChecklist(@Param("chklstNo") Long chklstNo, @Param("sopMngNo") Long sopMngNo,
            @Param("stepSn") Integer stepSn, @Param("artclCn") String artclCn, @Param("esntlYn") String esntlYn,
            @Param("userId") String userId);

    int disableChecklistExcept(@Param("sopMngNo") Long sopMngNo, @Param("keep") List<Long> keep,
            @Param("userId") String userId);
}
