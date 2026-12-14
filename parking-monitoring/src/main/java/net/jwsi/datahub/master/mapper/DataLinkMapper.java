package net.jwsi.datahub.master.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import net.jwsi.datahub.master.vo.DataLink;

@Mapper
public interface DataLinkMapper {
    List<DataLink> selectDataLinkList(@Param("linkDataTypeCd") String linkDataTypeCd,
            @Param("linkSttsCd") String linkSttsCd, @Param("linkInfoNm") String linkInfoNm,
            @Param("realtimePolling") boolean realtimePolling);

    int updateEventLinkDt(@Param("prkMngId") String prkMngId, @Param("userId") String userId);

    int updateLinkStatus(@Param("linkDataTypeCd") String linkDataTypeCd, @Param("linkSttsCd") String linkSttsCd,
            @Param("errCn") String errCn, @Param("userId") String userId);
}
