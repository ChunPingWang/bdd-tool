package com.bddtool.adapter.out.persistence.mapper;

import com.bddtool.adapter.out.persistence.entity.ScenarioEntity;
import com.bddtool.adapter.out.persistence.entity.StepEntity;
import com.bddtool.domain.model.Scenario;
import com.bddtool.domain.model.Step;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * ScenarioMapper
 * 
 * Scenario 的雙向轉換器，負責 Entity ↔ Domain Model 之間的轉換。
 * 這是 Adapter Layer 的一部分，處理資料格式轉換。
 * 
 * 遵循六角形架構原則：
 * - 負責技術層面的資料轉換
 * - 不包含業務邏輯
 * - 處理 null 值和集合轉換
 * - 正確映射步驟類型和順序
 */
@Component
public class ScenarioMapper {

    /**
     * Domain Model → Entity
     * 
     * 將 Scenario 轉換為 ScenarioEntity
     * 
     * @param scenario Scenario
     * @return ScenarioEntity
     */
    public ScenarioEntity toEntity(Scenario scenario) {
        if (scenario == null) {
            return null;
        }

        // 轉換類型
        ScenarioEntity.ScenarioType entityType = 
            ScenarioEntity.ScenarioType.valueOf(scenario.getType().name());

        ScenarioEntity entity = new ScenarioEntity(
            scenario.getTitle(),
            entityType
        );

        // 設定 ID（如果存在）
        if (scenario.getId() != null) {
            entity.setId(scenario.getId());
        }

        // 設定選中狀態
        entity.setSelected(scenario.isSelected());

        // 轉換 Steps
        int order = 0;
        
        // Given Steps
        for (Step step : scenario.getGivenSteps()) {
            StepEntity stepEntity = toStepEntity(step, order++);
            entity.addStep(stepEntity);
        }

        // When Steps
        for (Step step : scenario.getWhenSteps()) {
            StepEntity stepEntity = toStepEntity(step, order++);
            entity.addStep(stepEntity);
        }

        // Then Steps
        for (Step step : scenario.getThenSteps()) {
            StepEntity stepEntity = toStepEntity(step, order++);
            entity.addStep(stepEntity);
        }

        return entity;
    }

    /**
     * Entity → Domain Model
     * 
     * 將 ScenarioEntity 轉換為 Scenario
     * 
     * @param entity ScenarioEntity
     * @return Scenario
     */
    public Scenario toDomain(ScenarioEntity entity) {
        if (entity == null) {
            return null;
        }

        // 轉換類型
        Scenario.ScenarioType domainType = 
            Scenario.ScenarioType.valueOf(entity.getType().name());

        // 按順序排序 Steps，然後根據類型分組
        List<StepEntity> sortedSteps = entity.getSteps().stream()
            .sorted((s1, s2) -> Integer.compare(s1.getStepOrder(), s2.getStepOrder()))
            .collect(Collectors.toList());

        List<Step> givenSteps = new ArrayList<>();
        List<Step> whenSteps = new ArrayList<>();
        List<Step> thenSteps = new ArrayList<>();

        for (StepEntity stepEntity : sortedSteps) {
            Step step = toStepDomain(stepEntity);
            
            switch (stepEntity.getType()) {
                case GIVEN:
                case AND:  // AND/BUT 根據上下文歸類
                case BUT:
                    if (whenSteps.isEmpty() && thenSteps.isEmpty()) {
                        givenSteps.add(step);
                    } else if (thenSteps.isEmpty()) {
                        whenSteps.add(step);
                    } else {
                        thenSteps.add(step);
                    }
                    break;
                case WHEN:
                    whenSteps.add(step);
                    break;
                case THEN:
                    thenSteps.add(step);
                    break;
            }
        }

        return Scenario.builder()
            .id(entity.getId())
            .title(entity.getTitle())
            .type(domainType)
            .givenSteps(givenSteps)
            .whenSteps(whenSteps)
            .thenSteps(thenSteps)
            .selected(entity.isSelected())
            .build();
    }

    /**
     * Step Domain → Entity
     * 
     * @param step Step
     * @param order 步驟順序
     * @return StepEntity
     */
    private StepEntity toStepEntity(Step step, int order) {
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
    private Step toStepDomain(StepEntity entity) {
        if (entity == null) {
            return null;
        }

        Step.StepType domainType = Step.StepType.valueOf(entity.getType().name());
        
        return Step.of(domainType, entity.getDescription());
    }

    /**
     * 批量轉換：Domain → Entity
     * 
     * @param scenarios Scenario 列表
     * @return ScenarioEntity 列表
     */
    public List<ScenarioEntity> toEntityList(List<Scenario> scenarios) {
        if (scenarios == null) {
            return new ArrayList<>();
        }

        return scenarios.stream()
            .map(this::toEntity)
            .collect(Collectors.toList());
    }

    /**
     * 批量轉換：Entity → Domain
     * 
     * @param entities ScenarioEntity 列表
     * @return Scenario 列表
     */
    public List<Scenario> toDomainList(List<ScenarioEntity> entities) {
        if (entities == null) {
            return new ArrayList<>();
        }

        return entities.stream()
            .map(this::toDomain)
            .collect(Collectors.toList());
    }

    /**
     * 更新 Entity（保留 ID）
     * 
     * 用於更新現有的 ScenarioEntity
     * 
     * @param entity 現有的 ScenarioEntity
     * @param scenario 新的 Scenario 資料
     */
    public void updateEntity(ScenarioEntity entity, Scenario scenario) {
        if (entity == null || scenario == null) {
            return;
        }

        // 更新基本欄位
        entity.setTitle(scenario.getTitle());
        
        ScenarioEntity.ScenarioType entityType = 
            ScenarioEntity.ScenarioType.valueOf(scenario.getType().name());
        entity.setType(entityType);
        
        entity.setSelected(scenario.isSelected());

        // 更新 Steps
        // 簡化策略：清空後重新添加
        entity.clearSteps();

        int order = 0;
        
        // Given Steps
        for (Step step : scenario.getGivenSteps()) {
            StepEntity stepEntity = toStepEntity(step, order++);
            entity.addStep(stepEntity);
        }

        // When Steps
        for (Step step : scenario.getWhenSteps()) {
            StepEntity stepEntity = toStepEntity(step, order++);
            entity.addStep(stepEntity);
        }

        // Then Steps
        for (Step step : scenario.getThenSteps()) {
            StepEntity stepEntity = toStepEntity(step, order++);
            entity.addStep(stepEntity);
        }
    }
}
