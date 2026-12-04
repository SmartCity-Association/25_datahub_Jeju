package net.jwsi.datahub.master.service;

import java.util.List;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import net.jwsi.datahub.master.mapper.SysCodeMapper;
import net.jwsi.datahub.master.vo.SysCode;

@Service
@RequiredArgsConstructor
public class SysCodeService {
    private final SysCodeMapper sysCodeMapper;

    public List<SysCode> list(String cdGroupId) {
        return sysCodeMapper.selectSysCodes(cdGroupId);
    }

    public boolean exists(String cdGroupId, String cd) {
        return sysCodeMapper.countSysCode(cdGroupId, cd) > 0;
    }
}
