package com.bddtool.adapter.out.persistence.repository;

import com.bddtool.adapter.out.persistence.entity.FeatureEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * JpaFeatureRepository
 * 
 * Spring Data JPA Repository 介面，用於 FeatureEntity 的資料庫操作。
 * 
 * Spring Data JPA 會自動實作這個介面的方法。
 * 
 * 遵循六角形架構原則：
 * - 這是 Adapter Layer 的 JPA Repository
 * - 只負責資料庫操作
 * - 不包含業務邏輯
 */
@Repository
public interface JpaFeatureRepository extends JpaRepository<FeatureEntity, Long> {

    /**
     * 根據標題查詢 Feature
     * 
     * @param title Feature 標題
     * @return Optional<FeatureEntity>
     */
    Optional<FeatureEntity> findByTitle(String title);

    /**
     * 根據標題模糊查詢 Feature
     * 
     * @param title Feature 標題（支援部分匹配）
     * @return Feature 列表
     */
    List<FeatureEntity> findByTitleContainingIgnoreCase(String title);

    /**
     * 查詢指定時間之後創建的 Features
     * 
     * @param createdAt 創建時間
     * @return Feature 列表
     */
    List<FeatureEntity> findByCreatedAtAfter(LocalDateTime createdAt);

    /**
     * 查詢指定時間範圍內創建的 Features
     * 
     * @param startDate 開始時間
     * @param endDate 結束時間
     * @return Feature 列表
     */
    List<FeatureEntity> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * 查詢包含選中 Scenarios 的 Features
     * 
     * @return Feature 列表
     */
    @Query("SELECT DISTINCT f FROM FeatureEntity f " +
           "JOIN f.scenarios s " +
           "WHERE s.selected = true")
    List<FeatureEntity> findFeaturesWithSelectedScenarios();

    /**
     * 統計 Feature 總數
     * 
     * @return Feature 數量
     */
    @Query("SELECT COUNT(f) FROM FeatureEntity f")
    long countFeatures();

    /**
     * 查詢包含特定 Scenario 類型的 Features
     * 
     * @param scenarioType Scenario 類型
     * @return Feature 列表
     */
    @Query("SELECT DISTINCT f FROM FeatureEntity f " +
           "JOIN f.scenarios s " +
           "WHERE s.type = :scenarioType")
    List<FeatureEntity> findByScenarioType(@Param("scenarioType") String scenarioType);

    /**
     * 檢查標題是否已存在
     * 
     * @param title Feature 標題
     * @return true 如果標題已存在
     */
    boolean existsByTitle(String title);

    /**
     * 刪除指定時間之前的 Features
     * 
     * @param createdAt 創建時間
     */
    void deleteByCreatedAtBefore(LocalDateTime createdAt);
}
