package net.jwsi.datahub.situation.mapper;

import java.time.LocalDateTime;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import net.jwsi.datahub.situation.vo.RuleVersion;

@Mapper
public interface RuleVersionMapper {
    RuleVersion selectRuleVersion(@Param("prkMngId") String prkMngId, @Param("at") LocalDateTime at);

    String selectRuleJson(@Param("prkMngId") String prkMngId, @Param("rulVerId") String rulVerId);

    List<RuleVersion> selectRuleVersions(@Param("prkMngId") String prkMngId);
}
