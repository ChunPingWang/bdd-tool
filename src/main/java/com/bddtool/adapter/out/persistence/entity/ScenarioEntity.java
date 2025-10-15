package com.bddtool.adapter.out.persistence.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ScenarioEntity
 * 
 * Scenario 的 JPA Entity 類別。
 * 用於將 Scenario 領域模型持久化到資料庫。
 * 
 * 遵循六角形架構原則：
 * - 這是 Adapter Layer 的 JPA Entity
 * - 與 Domain Model (Scenario) 分離
 * - 透過 Mapper 進行雙向轉換
 */
@Entity
@Table(name = "scenarios")
public class ScenarioEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private ScenarioType type;

    @Column(name = "selected", nullable = false)
    private boolean selected = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "feature_id", nullable = false)
    private FeatureEntity feature;

    @OneToMany(
        mappedBy = "scenario",
        cascade = CascadeType.ALL,
        orphanRemoval = true,
        fetch = FetchType.LAZY
    )
    private List<StepEntity> steps = new ArrayList<>();

    /**
     * Scenario 類型枚舉
     */
    public enum ScenarioType {
        POSITIVE,  // 正向場景
        NEGATIVE   // 反向場景
    }

    /**
     * JPA 需要的無參數建構子
     */
    protected ScenarioEntity() {
    }

    /**
     * 建構子
     * 
     * @param title Scenario 標題
     * @param type Scenario 類型
     */
    public ScenarioEntity(String title, ScenarioType type) {
        this.title = title;
        this.type = type;
        this.selected = false;
    }

    /**
     * 添加 Step
     * 
     * 維護雙向關聯關係
     * 
     * @param step StepEntity
     */
    public void addStep(StepEntity step) {
        steps.add(step);
        step.setScenario(this);
    }

    /**
     * 移除 Step
     * 
     * @param step StepEntity
     */
    public void removeStep(StepEntity step) {
        steps.remove(step);
        step.setScenario(null);
    }

    /**
     * 清空所有 Steps
     */
    public void clearSteps() {
        steps.forEach(step -> step.setScenario(null));
        steps.clear();
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public ScenarioType getType() {
        return type;
    }

    public void setType(ScenarioType type) {
        this.type = type;
    }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    public FeatureEntity getFeature() {
        return feature;
    }

    public void setFeature(FeatureEntity feature) {
        this.feature = feature;
    }

    public List<StepEntity> getSteps() {
        return steps;
    }

    public void setSteps(List<StepEntity> steps) {
        this.steps = steps;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ScenarioEntity)) return false;
        ScenarioEntity that = (ScenarioEntity) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "ScenarioEntity{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", type=" + type +
                ", selected=" + selected +
                ", stepCount=" + steps.size() +
                '}';
    }
}
