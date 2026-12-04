package net.jwsi.datahub.incident.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import net.jwsi.datahub.incident.vo.ActionResult;

@Mapper
public interface ActionResultMapper {
    int insertActionResult(ActionResult result);

    List<ActionResult> selectActionResults(@Param("fnlevtNo") Long fnlevtNo);
}
