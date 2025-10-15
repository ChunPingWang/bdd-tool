package com.bddtool.adapter.out.persistence.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * BackgroundEntity
 * 
 * Background 的 JPA Entity 類別。
 * 用於將 Background 值物件持久化到資料庫。
 * 
 * 遵循六角形架構原則：
 * - 這是 Adapter Layer 的 JPA Entity
 * - 與 Domain Model (Background) 分離
 * - 透過 Mapper 進行雙向轉換
 */
@Entity
@Table(name = "backgrounds")
public class BackgroundEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "feature_id", nullable = false, unique = true)
    private FeatureEntity feature;

    @OneToMany(
        mappedBy = "background",
        cascade = CascadeType.ALL,
        orphanRemoval = true,
        fetch = FetchType.LAZY
    )
    private List<StepEntity> steps = new ArrayList<>();

    /**
     * JPA 需要的無參數建構子
     */
    protected BackgroundEntity() {
    }

    /**
     * 建構子
     */
    public BackgroundEntity(FeatureEntity feature) {
        this.feature = feature;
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
        step.setBackground(this);
    }

    /**
     * 移除 Step
     * 
     * @param step StepEntity
     */
    public void removeStep(StepEntity step) {
        steps.remove(step);
        step.setBackground(null);
    }

    /**
     * 清空所有 Steps
     */
    public void clearSteps() {
        steps.forEach(step -> step.setBackground(null));
        steps.clear();
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
        if (!(o instanceof BackgroundEntity)) return false;
        BackgroundEntity that = (BackgroundEntity) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "BackgroundEntity{" +
                "id=" + id +
                ", stepCount=" + steps.size() +
                '}';
    }
}
