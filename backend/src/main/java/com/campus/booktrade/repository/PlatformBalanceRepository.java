package com.campus.booktrade.repository;

import com.campus.booktrade.entity.PlatformBalance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public interface PlatformBalanceRepository extends JpaRepository<PlatformBalance, Long> {

    @Query("SELECT COALESCE(SUM(CASE WHEN pb.balanceType = 'PLATFORM_FEE' THEN pb.amount ELSE 0 END), 0) - " +
           "COALESCE(SUM(CASE WHEN pb.balanceType = 'DONATION_REWARD' THEN pb.amount ELSE 0 END), 0) FROM PlatformBalance pb")
    BigDecimal calculateTotalBalance();
}
