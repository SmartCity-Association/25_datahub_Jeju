package net.jwsi.datahub.situation.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import net.jwsi.datahub.situation.vo.CalcHistory;

@Mapper
public interface RiskCalcMapper {
    int insertCalc(CalcHistory calc);

    List<CalcHistory> selectCalcHistory(@Param("sttnId") String sttnId);
}
