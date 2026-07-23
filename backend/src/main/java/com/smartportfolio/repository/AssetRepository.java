package com.smartportfolio.repository;

import com.smartportfolio.model.Asset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AssetRepository extends JpaRepository<Asset, Long> {

    List<Asset> findByPortfolioId(Long portfolioId);

    Optional<Asset> findByIdAndPortfolioId(Long id, Long portfolioId);

    Optional<Asset> findBySymbolAndPortfolioId(String symbol, Long portfolioId);

    @Query("SELECT a FROM Asset a WHERE a.portfolio.id = :portfolioId AND a.portfolio.user.id = :userId")
    List<Asset> findByPortfolioIdAndUserId(@Param("portfolioId") Long portfolioId, @Param("userId") Long userId);

    @Query("SELECT DISTINCT a.type FROM Asset a WHERE a.portfolio.user.id = :userId")
    List<Asset.AssetType> findDistinctAssetTypesByUserId(@Param("userId") Long userId);
}
