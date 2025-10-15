package com.bddtool.adapter.out.persistence.entity;

import jakarta.persistence.*;

/**
 * StepEntity
 * 
 * Step 的 JPA Entity 類別。
 * 用於將 Step 值物件持久化到資料庫。
 * 
 * 遵循六角形架構原則：
 * - 這是 Adapter Layer 的 JPA Entity
 * - 與 Domain Model (Step) 分離
 * - 透過 Mapper 進行雙向轉換
 */
@Entity
@Table(name = "steps")
public class StepEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 10)
    private StepType type;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "step_order", nullable = false)
    private int stepOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "scenario_id")
    private ScenarioEntity scenario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "background_id")
    private BackgroundEntity background;

    /**
     * Step 類型枚舉
     */
    public enum StepType {
        GIVEN,
        WHEN,
        THEN,
        AND,
        BUT
    }

    /**
     * JPA 需要的無參數建構子
     */
    protected StepEntity() {
    }

    /**
     * 建構子
     * 
     * @param type Step 類型
     * @param description Step 描述
     * @param stepOrder 步驟順序
     */
    public StepEntity(StepType type, String description, int stepOrder) {
        this.type = type;
        this.description = description;
        this.stepOrder = stepOrder;
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public StepType getType() {
        return type;
    }

    public void setType(StepType type) {
        this.type = type;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getStepOrder() {
        return stepOrder;
    }

    public void setStepOrder(int stepOrder) {
        this.stepOrder = stepOrder;
    }

    public ScenarioEntity getScenario() {
        return scenario;
    }

    public void setScenario(ScenarioEntity scenario) {
        this.scenario = scenario;
    }

    public BackgroundEntity getBackground() {
        return background;
    }

    public void setBackground(BackgroundEntity background) {
        this.background = background;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof StepEntity)) return false;
        StepEntity that = (StepEntity) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "StepEntity{" +
                "id=" + id +
                ", type=" + type +
                ", description='" + description.substring(0, Math.min(50, description.length())) + "...'" +
                ", stepOrder=" + stepOrder +
                '}';
    }
}
