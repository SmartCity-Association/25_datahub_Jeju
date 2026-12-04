package net.jwsi.datahub.menu.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import net.jwsi.datahub.menu.vo.Menu;

@Mapper
public interface MenuMapper {
    List<Menu> selectMenusByAuthority(@Param("authrtCd") String authrtCd);

    String selectUserName(@Param("userId") String userId);

    int countWritable(@Param("authrtCd") String authrtCd, @Param("menuUrl") String menuUrl);
}
