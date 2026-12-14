package net.jwsi.datahub.sop.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import net.jwsi.datahub.sop.dto.SopSaveRequest;
import net.jwsi.datahub.sop.vo.Sop;
import net.jwsi.datahub.sop.vo.SopMapping;

@Mapper
public interface SopMapper {
    List<Sop> selectSopList(@Param("sttnCd") String sttnCd, @Param("minRiskLvlCd") String minRiskLvlCd,
            @Param("useYn") String useYn);

    Sop selectSop(@Param("sopMngNo") Long sopMngNo);

    Sop selectMappedSop(@Param("sttnCd") String sttnCd, @Param("riskLvlCd") String riskLvlCd,
            @Param("ymd") String ymd);

    Sop selectFallbackSop(@Param("sttnCd") String sttnCd, @Param("riskLvlCd") String riskLvlCd,
            @Param("ymd") String ymd);

    int insertSop(SopSaveRequest sop);

    int updateSop(SopSaveRequest sop);

    int countMapping(@Param("sttnCd") String sttnCd, @Param("minRiskLvlCd") String minRiskLvlCd);

    int insertMapping(@Param("sttnCd") String sttnCd, @Param("minRiskLvlCd") String minRiskLvlCd,
            @Param("sopMngNo") Long sopMngNo, @Param("userId") String userId);

    int moveMapping(@Param("sopMngNo") Long sopMngNo, @Param("fromSttnCd") String fromSttnCd,
            @Param("fromMinRiskLvlCd") String fromMinRiskLvlCd, @Param("toSttnCd") String toSttnCd,
            @Param("toMinRiskLvlCd") String toMinRiskLvlCd, @Param("userId") String userId);

    List<SopMapping> selectMappings();
}
