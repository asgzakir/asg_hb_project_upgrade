package com.asg.hb.sales.service;

import com.asg.hb.sales.dto.SetupMarketsDTO;
import com.asg.hb.sales.model.SetupMarkets;
import org.springframework.data.domain.Page;

import java.util.List;

public interface SetupMarketsService {
    List<SetupMarkets> getAllSetupMarkets();
    SetupMarkets getSetupMarketsById(Long id);
    SetupMarkets saveSetupMarkets(SetupMarkets market);
    void deleteSetupMarkets(Long id);

    // DTO methods
    List<SetupMarketsDTO> getAllSetupMarketsDTO();
    SetupMarketsDTO getSetupMarketsDTOById(Long id);
    SetupMarketsDTO createSetupMarkets(SetupMarketsDTO marketDTO);
    SetupMarketsDTO updateSetupMarkets(Long id, SetupMarketsDTO marketDTO);
    List<SetupMarketsDTO> getSetupMarketsByDivisionId(Long divisionId);
    List<SetupMarketsDTO> getSetupMarketsByAreaId(Long areaId);

    // Pagination method
    Page<SetupMarketsDTO> getAllSetupMarketsDTOPaginated(int page, int size);
}