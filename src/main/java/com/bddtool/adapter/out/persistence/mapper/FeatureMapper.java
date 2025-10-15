package com.bddtool.adapter.out.persistence.mapper;

import com.bddtool.adapter.out.persistence.entity.*;
import com.bddtool.domain.model.*;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * FeatureMapper
 * 
 * Feature 的雙向轉換器，負責 Entity ↔ Domain Model 之間的轉換。
 * 這是 Adapter Layer 的一部分，處理資料格式轉換。
 * 
 * 遵循六角形架構原則：
 * - 負責技術層面的資料轉換
 * - 不包含業務邏輯
 * - 處理 null 值和集合轉換
 * - 維護關聯關係的一致性
 */
@Component
public class FeatureMapper {

    private final ScenarioMapper scenarioMapper;

    /**
     * 建構子注入
     * 
     * @param scenarioMapper Scenario Mapper
     */
    public FeatureMapper(ScenarioMapper scenarioMapper) {
        this.scenarioMapper = scenarioMapper;
    }

    /**
     * Domain Model → Entity
     * 
     * 將 GherkinFeature 轉換為 FeatureEntity
     * 
     * @param feature GherkinFeature
     * @return FeatureEntity
     */
    public FeatureEntity toEntity(GherkinFeature feature) {
        if (feature == null) {
            return null;
        }

        FeatureEntity entity = new FeatureEntity(
            feature.getTitle(),
            feature.getDescription()
        );

        // 設定 ID（如果存在）
        if (feature.getId() != null) {
            entity.setId(feature.getId());
        }

        // 設定時間戳
        entity.setCreatedAt(feature.getCreatedAt());
        entity.setUpdatedAt(feature.getUpdatedAt());

        // 轉換 Background
        if (feature.getBackground() != null) {
            BackgroundEntity backgroundEntity = toBackgroundEntity(feature.getBackground(), entity);
            entity.setBackground(backgroundEntity);
        }

        // 轉換 Scenarios
        for (Scenario scenario : feature.getScenarios()) {
            ScenarioEntity scenarioEntity = scenarioMapper.toEntity(scenario);
            entity.addScenario(scenarioEntity);
        }

        return entity;
    }

    /**
     * Entity → Domain Model
     * 
     * 將 FeatureEntity 轉換為 GherkinFeature
     * 
     * @param entity FeatureEntity
     * @return GherkinFeature
     */
    public GherkinFeature toDomain(FeatureEntity entity) {
        if (entity == null) {
            return null;
        }

        GherkinFeature.Builder builder = GherkinFeature.builder()
            .id(entity.getId())
            .title(entity.getTitle())
            .description(entity.getDescription())
            .createdAt(entity.getCreatedAt())
            .updatedAt(entity.getUpdatedAt());

        // 轉換 Background
        if (entity.getBackground() != null) {
            Background background = toBackgroundDomain(entity.getBackground());
            builder.background(background);
        }

        // 轉換 Scenarios
        List<Scenario> scenarios = entity.getScenarios().stream()
            .map(scenarioMapper::toDomain)
            .collect(Collectors.toList());
        builder.scenarios(scenarios);

        return builder.build();
    }

    /**
     * Background Domain → Entity
     * 
     * @param background Background
     * @param featureEntity 關聯的 FeatureEntity
     * @return BackgroundEntity
     */
    private BackgroundEntity toBackgroundEntity(Background background, FeatureEntity featureEntity) {
        if (background == null) {
            return null;
        }

        BackgroundEntity entity = new BackgroundEntity(featureEntity);

        // 轉換 Steps
        List<Step> steps = background.getGivenSteps();
        for (int i = 0; i < steps.size(); i++) {
            Step step = steps.get(i);
            StepEntity stepEntity = toStepEntity(step, i);
            entity.addStep(stepEntity);
        }

        return entity;
    }

    /**
     * Background Entity → Domain
     * 
     * @param entity BackgroundEntity
     * @return Background
     */
    private Background toBackgroundDomain(BackgroundEntity entity) {
        if (entity == null) {
            return null;
        }

        // 按順序排序 Steps
        List<Step> steps = entity.getSteps().stream()
            .sorted((s1, s2) -> Integer.compare(s1.getStepOrder(), s2.getStepOrder()))
            .map(this::toStepDomain)
            .collect(Collectors.toList());

        return Background.of(steps);
    }

    /**
     * Step Domain → Entity
     * 
     * @param step Step
     * @param order 步驟順序
     * @return StepEntity
     */
    StepEntity toStepEntity(Step step, int order) {
        if (step == null) {
            return null;
        }

        StepEntity.StepType entityType = StepEntity.StepType.valueOf(step.getType().name());
        
        return new StepEntity(
            entityType,
            step.getDescription(),
            order
        );
    }

    /**
     * Step Entity → Domain
     * 
     * @param entity StepEntity
     * @return Step
     */
    Step toStepDomain(StepEntity entity) {
        if (entity == null) {
            return null;
        }

        Step.StepType domainType = Step.StepType.valueOf(entity.getType().name());
        
        return Step.of(domainType, entity.getDescription());
    }

    /**
     * 批量轉換：Domain → Entity
     * 
     * @param features GherkinFeature 列表
     * @return FeatureEntity 列表
     */
    public List<FeatureEntity> toEntityList(List<GherkinFeature> features) {
        if (features == null) {
            return new ArrayList<>();
        }

        return features.stream()
            .map(this::toEntity)
            .collect(Collectors.toList());
    }

    /**
     * 批量轉換：Entity → Domain
     * 
     * @param entities FeatureEntity 列表
     * @return GherkinFeature 列表
     */
    public List<GherkinFeature> toDomainList(List<FeatureEntity> entities) {
        if (entities == null) {
            return new ArrayList<>();
        }

        return entities.stream()
            .map(this::toDomain)
            .collect(Collectors.toList());
    }

    /**
     * 更新 Entity（保留 ID 和關聯關係）
     * 
     * 用於更新現有的 FeatureEntity
     * 
     * @param entity 現有的 FeatureEntity
     * @param feature 新的 GherkinFeature 資料
     */
    public void updateEntity(FeatureEntity entity, GherkinFeature feature) {
        if (entity == null || feature == null) {
            return;
        }

        // 更新基本欄位
        entity.setTitle(feature.getTitle());
        entity.setDescription(feature.getDescription());
        entity.setUpdatedAt(feature.getUpdatedAt());

        // 更新 Background
        if (feature.getBackground() != null) {
            if (entity.getBackground() == null) {
                BackgroundEntity backgroundEntity = toBackgroundEntity(feature.getBackground(), entity);
                entity.setBackground(backgroundEntity);
            } else {
                updateBackgroundEntity(entity.getBackground(), feature.getBackground());
            }
        } else {
            entity.setBackground(null);
        }

        // 更新 Scenarios
        // 簡化策略：清空後重新添加
        entity.getScenarios().clear();
        for (Scenario scenario : feature.getScenarios()) {
            ScenarioEntity scenarioEntity = scenarioMapper.toEntity(scenario);
            entity.addScenario(scenarioEntity);
        }
    }

    /**
     * 更新 BackgroundEntity
     * 
     * @param entity BackgroundEntity
     * @param background Background
     */
    private void updateBackgroundEntity(BackgroundEntity entity, Background background) {
        if (entity == null || background == null) {
            return;
        }

        // 清空舊 Steps，添加新 Steps
        entity.clearSteps();
        
        List<Step> steps = background.getGivenSteps();
        for (int i = 0; i < steps.size(); i++) {
            Step step = steps.get(i);
            StepEntity stepEntity = toStepEntity(step, i);
            entity.addStep(stepEntity);
        }
    }
}
