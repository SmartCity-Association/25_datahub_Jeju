package net.jwsi.datahub.incident.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import net.jwsi.datahub.incident.vo.ProcessHistory;

@Mapper
public interface ProcessHistoryMapper {
    int insertHistory(ProcessHistory history);

    List<ProcessHistory> selectHistory(@Param("fnlevtNo") Long fnlevtNo);
}
