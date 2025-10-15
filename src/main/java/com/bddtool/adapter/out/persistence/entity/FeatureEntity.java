package com.bddtool.adapter.out.persistence.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * FeatureEntity
 * 
 * GherkinFeature 的 JPA Entity 類別。
 * 用於將領域模型持久化到資料庫。
 * 
 * 遵循六角形架構原則：
 * - 這是 Adapter Layer 的 JPA Entity
 * - 與 Domain Model (GherkinFeature) 分離
 * - 透過 Mapper 進行雙向轉換
 * - 包含 JPA 註解和關聯關係映射
 */
@Entity
@Table(name = "features")
public class FeatureEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @OneToOne(
        mappedBy = "feature",
        cascade = CascadeType.ALL,
        orphanRemoval = true,
        fetch = FetchType.LAZY
    )
    private BackgroundEntity background;

    @OneToMany(
        mappedBy = "feature",
        cascade = CascadeType.ALL,
        orphanRemoval = true,
        fetch = FetchType.LAZY
    )
    private List<ScenarioEntity> scenarios = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * JPA 需要的無參數建構子
     */
    protected FeatureEntity() {
    }

    /**
     * 建構子
     * 
     * @param title Feature 標題
     * @param description Feature 描述
     */
    public FeatureEntity(String title, String description) {
        this.title = title;
        this.description = description;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * JPA 生命週期回調：儲存前
     */
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (updatedAt == null) {
            updatedAt = LocalDateTime.now();
        }
    }

    /**
     * JPA 生命週期回調：更新前
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * 添加 Scenario
     * 
     * 維護雙向關聯關係
     * 
     * @param scenario ScenarioEntity
     */
    public void addScenario(ScenarioEntity scenario) {
        scenarios.add(scenario);
        scenario.setFeature(this);
    }

    /**
     * 移除 Scenario
     * 
     * @param scenario ScenarioEntity
     */
    public void removeScenario(ScenarioEntity scenario) {
        scenarios.remove(scenario);
        scenario.setFeature(null);
    }

    /**
     * 設定 Background
     * 
     * 維護雙向關聯關係
     * 
     * @param background BackgroundEntity
     */
    public void setBackground(BackgroundEntity background) {
        this.background = background;
        if (background != null) {
            background.setFeature(this);
        }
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BackgroundEntity getBackground() {
        return background;
    }

    public List<ScenarioEntity> getScenarios() {
        return scenarios;
    }

    public void setScenarios(List<ScenarioEntity> scenarios) {
        this.scenarios = scenarios;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FeatureEntity)) return false;
        FeatureEntity that = (FeatureEntity) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "FeatureEntity{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", scenarioCount=" + scenarios.size() +
                ", createdAt=" + createdAt +
                '}';
    }
}
