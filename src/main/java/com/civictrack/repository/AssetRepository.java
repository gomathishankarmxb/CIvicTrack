package com.civictrack.repository;

import com.civictrack.domain.Asset;
import com.civictrack.domain.AssetCategory;
import com.civictrack.domain.AssetCondition;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AssetRepository extends JpaRepository<Asset, Long> {
    Optional<Asset> findByAssetCodeIgnoreCaseAndArchivedFalse(String assetCode);
    boolean existsByAssetCode(String assetCode);
    long countByArchivedFalse();
    long countByConditionAndArchivedFalse(AssetCondition condition);
    List<Asset> findByArchivedFalseAndLatitudeIsNotNullAndLongitudeIsNotNull();
    List<Asset> findByArchivedFalseOrderByNameAsc();
    List<Asset> findByArchivedFalseAndConditionNotOrderByNameAsc(AssetCondition condition);
    @Query("select a.category, count(a) from Asset a where a.archived = false group by a.category")
    List<Object[]> countByCategory();
    @Query("select a.condition, count(a) from Asset a where a.archived = false group by a.condition")
    List<Object[]> countByCondition();

    @Query("select a from Asset a where a.archived = false and " +
           "(:q is null or lower(a.name) like lower(concat('%', :q, '%')) or lower(a.assetCode) like lower(concat('%', :q, '%'))) and " +
           "(:category is null or a.category = :category) and (:condition is null or a.condition = :condition) and " +
           "(:location is null or lower(a.location) like lower(concat('%', :location, '%')))" )
    Page<Asset> search(@Param("q") String q, @Param("category") AssetCategory category,
                       @Param("condition") AssetCondition condition, @Param("location") String location, Pageable pageable);

    @Query("select a from Asset a where a.archived = :archived and " +
           "(:q is null or lower(a.name) like lower(concat('%', :q, '%')) or lower(a.assetCode) like lower(concat('%', :q, '%'))) and " +
           "(:category is null or a.category = :category) and (:condition is null or a.condition = :condition) and " +
           "(:location is null or lower(a.location) like lower(concat('%', :location, '%')))" )
    Page<Asset> searchAdmin(@Param("archived") boolean archived, @Param("q") String q,
                            @Param("category") AssetCategory category, @Param("condition") AssetCondition condition,
                            @Param("location") String location, Pageable pageable);
}
