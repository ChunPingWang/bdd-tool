package com.bddtool.adapter.out.persistence;

import com.bddtool.adapter.out.persistence.entity.FeatureEntity;
import com.bddtool.adapter.out.persistence.mapper.FeatureMapper;
import com.bddtool.adapter.out.persistence.repository.JpaFeatureRepository;
import com.bddtool.domain.model.GherkinFeature;
import com.bddtool.domain.port.GherkinRepositoryPort;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * GherkinRepositoryAdapter
 * 
 * 實作 GherkinRepositoryPort 介面，提供 Gherkin Feature 的資料持久化功能。
 * 這是 Adapter Layer 的一部分，使用 Spring Data JPA 進行資料庫操作。
 * 
 * 遵循六角形架構原則：
 * - 實作 Domain Layer 定義的 GherkinRepositoryPort 介面
 * - 使用 JPA Repository 進行資料庫操作
 * - 使用 Mapper 進行 Entity ↔ Domain Model 轉換
 * - 包含所有技術實現細節（JPA、Transaction 等）
 * 
 * 職責：
 * 1. 儲存和查詢 GherkinFeature
 * 2. 管理資料庫事務
 * 3. 處理資料轉換
 * 4. 提供額外的查詢功能
 */
@Component
@Transactional
public class GherkinRepositoryAdapter implements GherkinRepositoryPort {

    private final JpaFeatureRepository jpaRepository;
    private final FeatureMapper mapper;

    /**
     * 建構子注入
     * 
     * @param jpaRepository JPA Repository
     * @param mapper Feature Mapper
     */
    public GherkinRepositoryAdapter(
        JpaFeatureRepository jpaRepository,
        FeatureMapper mapper
    ) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public GherkinFeature save(GherkinFeature feature) {
        if (feature == null) {
            throw new IllegalArgumentException("Feature cannot be null");
        }

        // 驗證 Feature
        if (!feature.isValid()) {
            throw new IllegalArgumentException(
                "Feature is invalid: must have title and at least one scenario"
            );
        }

        // 轉換為 Entity
        FeatureEntity entity;
        
        if (feature.getId() != null) {
            // 更新現有 Feature
            Optional<FeatureEntity> existingOpt = jpaRepository.findById(feature.getId());
            
            if (existingOpt.isPresent()) {
                entity = existingOpt.get();
                mapper.updateEntity(entity, feature);
            } else {
                // ID 存在但資料庫中找不到，創建新的
                entity = mapper.toEntity(feature);
            }
        } else {
            // 創建新 Feature
            entity = mapper.toEntity(feature);
        }

        // 儲存
        FeatureEntity savedEntity = jpaRepository.save(entity);

        // 轉換回 Domain Model
        return mapper.toDomain(savedEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<GherkinFeature> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }

        return jpaRepository.findById(id)
            .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GherkinFeature> findAll() {
        List<FeatureEntity> entities = jpaRepository.findAll();
        return mapper.toDomainList(entities);
    }

    @Override
    @Transactional
    public boolean deleteById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Feature ID cannot be null");
        }

        if (!jpaRepository.existsById(id)) {
            return false;
        }

        jpaRepository.deleteById(id);
        return true;
    }

    @Override
    @Transactional
    public boolean delete(GherkinFeature feature) {
        if (feature == null) {
            throw new IllegalArgumentException("Feature cannot be null");
        }
        
        if (feature.getId() == null) {
            throw new IllegalArgumentException("Feature ID cannot be null");
        }

        return deleteById(feature.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(Long id) {
        if (id == null) {
            return false;
        }

        return jpaRepository.existsById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public long count() {
        return jpaRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public List<GherkinFeature> findByTitleContaining(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return List.of();
        }

        List<FeatureEntity> entities = jpaRepository.findByTitleContainingIgnoreCase(keyword);
        return mapper.toDomainList(entities);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GherkinFeature> findByCreatedAtBetween(
        java.time.LocalDateTime startDate,
        java.time.LocalDateTime endDate
    ) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Date parameters cannot be null");
        }
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }

        List<FeatureEntity> entities = jpaRepository.findByCreatedAtBetween(startDate, endDate);
        return mapper.toDomainList(entities);
    }

    /**
     * 根據標題查詢 Feature（精確匹配）
     * 
     * @param title Feature 標題
     * @return Optional<GherkinFeature>
     */
    @Override
    @Transactional(readOnly = true)
    public List<GherkinFeature> findByTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            return List.of();
        }

        return jpaRepository.findByTitle(title)
            .map(mapper::toDomain)
            .map(List::of)
            .orElse(List.of());
    }

    /**
     * 查詢包含選中 Scenarios 的 Features
     * 
     * @return GherkinFeature 列表
     */
    @Transactional(readOnly = true)
    public List<GherkinFeature> findFeaturesWithSelectedScenarios() {
        List<FeatureEntity> entities = jpaRepository.findFeaturesWithSelectedScenarios();
        return mapper.toDomainList(entities);
    }

    /**
     * 檢查標題是否已存在
     * 
     * @param title Feature 標題
     * @return true 如果標題已存在
     */
    @Transactional(readOnly = true)
    public boolean existsByTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            return false;
        }

        return jpaRepository.existsByTitle(title);
    }

    /**
     * 批量儲存 Features
     * 
     * @param features GherkinFeature 列表
     * @return 儲存後的 GherkinFeature 列表
     */
    public List<GherkinFeature> saveAll(List<GherkinFeature> features) {
        if (features == null || features.isEmpty()) {
            return List.of();
        }

        // 驗證所有 Features
        for (GherkinFeature feature : features) {
            if (!feature.isValid()) {
                throw new IllegalArgumentException(
                    "Invalid feature: " + feature.getTitle()
                );
            }
        }

        // 轉換為 Entities
        List<FeatureEntity> entities = mapper.toEntityList(features);

        // 批量儲存
        List<FeatureEntity> savedEntities = jpaRepository.saveAll(entities);

        // 轉換回 Domain Models
        return mapper.toDomainList(savedEntities);
    }

    /**
     * 根據 ID 列表查詢 Features
     * 
     * @param ids Feature ID 列表
     * @return Feature 列表，不存在的 ID 會被忽略
     */
    @Override
    @Transactional(readOnly = true)
    public List<GherkinFeature> findAllById(List<Long> ids) {
        if (ids == null) {
            throw new IllegalArgumentException("Feature IDs cannot be null");
        }
        if (ids.isEmpty()) {
            return List.of();
        }

        List<FeatureEntity> entities = jpaRepository.findAllById(ids);
        return mapper.toDomainList(entities);
    }

    /**
     * 刪除所有 Features
     * 
     * 謹慎使用！會刪除所有資料
     */
    public void deleteAll() {
        jpaRepository.deleteAll();
    }

    /**
     * 統計 Feature 總數
     * 
     * @return Feature 數量
     */
    @Transactional(readOnly = true)
    public long countFeatures() {
        return jpaRepository.countFeatures();
    }

    /**
     * 分頁查詢 Features
     * 
     * @param page 頁碼（從 0 開始）
     * @param size 每頁大小
     * @return Feature 列表
     */
    @Override
    @Transactional(readOnly = true)
    public List<GherkinFeature> findAll(int page, int size) {
        if (page < 0) {
            throw new IllegalArgumentException("Page number cannot be negative");
        }
        if (size <= 0) {
            throw new IllegalArgumentException("Page size must be positive");
        }

        Pageable pageable = PageRequest.of(page, size);
        Page<FeatureEntity> pageResult = jpaRepository.findAll(pageable);
        return mapper.toDomainList(pageResult.getContent());
    }

    /**
     * 分頁查詢 Features（返回分頁結果）
     * 
     * @param page 頁碼（從 0 開始）
     * @param size 每頁大小
     * @return 分頁結果包含內容和分頁資訊
     */
    @Override
    @Transactional(readOnly = true)
    public PageResult findAllPaged(int page, int size) {
        if (page < 0) {
            throw new IllegalArgumentException("Page number cannot be negative");
        }
        if (size <= 0) {
            throw new IllegalArgumentException("Page size must be positive");
        }

        Pageable pageable = PageRequest.of(page, size);
        Page<FeatureEntity> pageResult = jpaRepository.findAll(pageable);
        List<GherkinFeature> features = mapper.toDomainList(pageResult.getContent());
        
        return new PageResult(
            features,
            pageResult.getNumber(),
            pageResult.getSize(),
            pageResult.getTotalElements(),
            pageResult.getTotalPages()
        );
    }

    /**
     * 刷新（Flush）Entity Manager
     * 
     * 強制將所有待執行的 SQL 語句立即執行
     */
    public void flush() {
        jpaRepository.flush();
    }
}
