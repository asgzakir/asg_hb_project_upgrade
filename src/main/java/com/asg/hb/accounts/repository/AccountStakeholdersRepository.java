package com.asg.hb.accounts.repository;

import com.asg.hb.common.util.ApprovalStatus;
import com.asg.hb.accounts.model.AccountStakeholders;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountStakeholdersRepository extends JpaRepository<AccountStakeholders, Long> {
    Optional<AccountStakeholders> findByCode(String code);
    Optional<AccountStakeholders> findByBusinessName(String businessName);
    Optional<AccountStakeholders> findByContactNo1(String contactNo1);
    Page<AccountStakeholders> findByBusinessPartyTypeIn(List<String> types, Pageable pageable);
    List<AccountStakeholders> findByDivisionId(Long divisionId);
    List<AccountStakeholders> findByAreaId(Long areaId);
    List<AccountStakeholders> findByMarketId(Long marketId);
    List<AccountStakeholders> findByDistrictId(Long districtId);
    List<AccountStakeholders> findByUpazilaId(Long upazilaId);
    List<AccountStakeholders> findByThanaId(Long thanaId);
    List<AccountStakeholders> findByApprovedStatus(ApprovalStatus approvedStatus);
    List<AccountStakeholders> findByBusinessPartyTypeOrderByCodeDesc(String partyType);
}