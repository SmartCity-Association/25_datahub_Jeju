package net.jwsi.datahub.master.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import net.jwsi.datahub.master.vo.SysCode;

@Mapper
public interface SysCodeMapper {
    int countSysCode(@Param("cdGroupId") String cdGroupId, @Param("cd") String cd);

    List<SysCode> selectSysCodes(@Param("cdGroupId") String cdGroupId);
}
