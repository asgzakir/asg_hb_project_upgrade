package com.asg.hb.sales.service;

import com.asg.hb.sales.dto.SetupMarketsDTO;
import com.asg.hb.sales.model.SetupMarkets;
import com.asg.hb.sales.model.SetupDivisions;
import com.asg.hb.sales.model.SetupAreas;
import com.asg.hb.sales.repository.SetupMarketsRepository;
import com.asg.hb.sales.repository.SetupDivisionsRepository;
import com.asg.hb.sales.repository.SetupAreasRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SetupMarketsServiceImpl implements SetupMarketsService {

    private final SetupMarketsRepository marketRepository;
    private final SetupDivisionsRepository divisionRepository;
    private final SetupAreasRepository areaRepository;

    @Override
    public List<SetupMarkets> getAllSetupMarkets() {
        return marketRepository.findAll();
    }

    @Override
    public SetupMarkets getSetupMarketsById(Long id) {
        return marketRepository.findById(id).orElse(null);
    }

    @Override
    public SetupMarkets saveSetupMarkets(SetupMarkets market) {
        return marketRepository.save(market);
    }

    @Override
    public void deleteSetupMarkets(Long id) {
        marketRepository.deleteById(id);
    }

    @Override
    public List<SetupMarketsDTO> getAllSetupMarketsDTO() {
        return marketRepository.findAll(Sort.by(Sort.Direction.ASC, "name"))
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<SetupMarketsDTO> getAllSetupMarketsDTOPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "name"));
        Page<SetupMarkets> marketPage = marketRepository.findAll(pageable);
        return marketPage.map(this::convertToDTO);
    }

    @Override
    public SetupMarketsDTO getSetupMarketsDTOById(Long id) {
        SetupMarkets market = marketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Market not found with id: " + id));
        return convertToDTO(market);
    }

    @Override
    public SetupMarketsDTO createSetupMarkets(SetupMarketsDTO marketDTO) {
        SetupMarkets market = convertToEntity(marketDTO);
        SetupMarkets savedMarket = marketRepository.save(market);
        return convertToDTO(savedMarket);
    }

    @Override
    public SetupMarketsDTO updateSetupMarkets(Long id, SetupMarketsDTO marketDTO) {
        SetupMarkets existingMarket = marketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Market not found with id: " + id));

        SetupDivisions division = divisionRepository.findById(marketDTO.getDivisionId())
                .orElseThrow(() -> new RuntimeException("Division not found with id: " + marketDTO.getDivisionId()));

        SetupAreas area = areaRepository.findById(marketDTO.getAreaId())
                .orElseThrow(() -> new RuntimeException("Area not found with id: " + marketDTO.getAreaId()));

        existingMarket.setCode(marketDTO.getCode());
        existingMarket.setDivision(division);
        existingMarket.setArea(area);
        existingMarket.setName(marketDTO.getName());
        existingMarket.setNameBangla(marketDTO.getNameBangla());
        existingMarket.setStatus(marketDTO.getStatus());

        SetupMarkets updatedMarket = marketRepository.save(existingMarket);
        return convertToDTO(updatedMarket);
    }

    @Override
    public List<SetupMarketsDTO> getSetupMarketsByDivisionId(Long divisionId) {
        return marketRepository.findByDivisionId(divisionId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<SetupMarketsDTO> getSetupMarketsByAreaId(Long areaId) {
        return marketRepository.findByAreaId(areaId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Utility methods for conversion
    private SetupMarketsDTO convertToDTO(SetupMarkets market) {
        if (market == null) {
            return null;
        }
        return new SetupMarketsDTO(
                market.getId(),
                market.getCode(),
                market.getDivision() != null ? market.getDivision().getId() : null,
                market.getDivision() != null ? market.getDivision().getName() : null,
                market.getArea() != null ? market.getArea().getId() : null,
                market.getArea() != null ? market.getArea().getName() : null,
                market.getName(),
                market.getNameBangla(),
                market.getStatus()
        );
    }

    private SetupMarkets convertToEntity(SetupMarketsDTO marketDTO) {
        if (marketDTO == null) {
            return null;
        }

        SetupDivisions division = divisionRepository.findById(marketDTO.getDivisionId())
                .orElseThrow(() -> new RuntimeException("Division not found with id: " + marketDTO.getDivisionId()));

        SetupAreas area = areaRepository.findById(marketDTO.getAreaId())
                .orElseThrow(() -> new RuntimeException("Area not found with id: " + marketDTO.getAreaId()));

        SetupMarkets market = new SetupMarkets();
        market.setId(marketDTO.getId());
        market.setCode(marketDTO.getCode());
        market.setDivision(division);
        market.setArea(area);
        market.setName(marketDTO.getName());
        market.setNameBangla(marketDTO.getNameBangla());
        market.setStatus(marketDTO.getStatus() != null ? marketDTO.getStatus() : true);
        return market;
    }
}