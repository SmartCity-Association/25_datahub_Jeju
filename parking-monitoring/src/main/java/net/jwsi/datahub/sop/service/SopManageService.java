package net.jwsi.datahub.sop.service;

import java.util.List;
import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import net.jwsi.datahub.auth.service.CurrentUser;
import net.jwsi.datahub.common.api.ApiException;
import net.jwsi.datahub.sop.dto.SopSaveRequest;
import net.jwsi.datahub.sop.mapper.SopChecklistMapper;
import net.jwsi.datahub.sop.mapper.SopMapper;
import net.jwsi.datahub.sop.vo.Sop;
import net.jwsi.datahub.sop.vo.SopMapping;

@Service
@RequiredArgsConstructor
public class SopManageService {
    private final SopMapper sopMapper;
    private final SopChecklistMapper checklistMapper;
    private final CurrentUser currentUser;

    public List<Sop> list(String sttnCd, String minRiskLvlCd, String useYn) {
        return sopMapper.selectSopList(sttnCd, minRiskLvlCd, useYn);
    }

    public List<SopMapping> mappings() {
        return sopMapper.selectMappings();
    }

    public Sop getWithItems(Long sopMngNo) {
        Sop sop = sopMapper.selectSop(sopMngNo);
        if (sop == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "SOP 정보가 없습니다: " + sopMngNo);
        }
        sop.setItems(checklistMapper.selectChecklist(sopMngNo));
        return sop;
    }

    @Transactional
    public Sop save(SopSaveRequest request) {
        String userId = currentUser.id();
        request.setUserId(userId);
        boolean created = request.getSopMngNo() == null;
        if (created) {
            sopMapper.insertSop(request);
        } else {
            update(request, userId);
        }
        if (sopMapper.countMapping(request.getSttnCd(), request.getMinRiskLvlCd()) == 0) {
            sopMapper.insertMapping(request.getSttnCd(), request.getMinRiskLvlCd(), request.getSopMngNo(), userId);
        }
        if (!created) {
            List<Long> keep = request.getItems().stream().map(SopSaveRequest.Item::getChklstNo)
                    .filter(Objects::nonNull).toList();
            checklistMapper.disableChecklistExcept(request.getSopMngNo(), keep, userId);
        }
        saveItems(request, userId);
        return getWithItems(request.getSopMngNo());
    }

    private void update(SopSaveRequest request, String userId) {
        Sop before = sopMapper.selectSop(request.getSopMngNo());
        if (before == null || sopMapper.updateSop(request) == 0) {
            throw new ApiException(HttpStatus.NOT_FOUND, "SOP 정보가 없습니다: " + request.getSopMngNo());
        }
        if (!before.getSttnCd().equals(request.getSttnCd())
                || !before.getMinRiskLvlCd().equals(request.getMinRiskLvlCd())) {
            sopMapper.moveMapping(request.getSopMngNo(), before.getSttnCd(), before.getMinRiskLvlCd(),
                    request.getSttnCd(), request.getMinRiskLvlCd(), userId);
        }
    }

    private void saveItems(SopSaveRequest request, String userId) {
        int step = 1;
        for (SopSaveRequest.Item item : request.getItems()) {
            int stepSn = item.getStepSn() == null ? step : item.getStepSn();
            boolean updated = item.getChklstNo() != null && checklistMapper.updateChecklist(item.getChklstNo(),
                    request.getSopMngNo(), stepSn, item.getArtclCn(), item.getEsntlYn(), userId) > 0;
            if (!updated) {
                checklistMapper.insertChecklist(request.getSopMngNo(), stepSn, item.getArtclCn(), item.getEsntlYn(),
                        userId);
            }
            step++;
        }
    }
}
