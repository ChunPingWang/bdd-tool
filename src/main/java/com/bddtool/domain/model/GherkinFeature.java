package com.bddtool.domain.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * GherkinFeature 領域實體
 * 
 * 代表一個完整的 Gherkin Feature，包含標題、描述、背景和多個 Scenario。
 * 此類遵循六角形架構原則，不包含任何框架依賴，是純 Java 業務邏輯。
 */
public class GherkinFeature {

    private Long id;
    private String title;
    private String description;
    private Background background;
    private List<Scenario> scenarios;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * 私有構造函數，使用 Builder 模式創建實例
     */
    private GherkinFeature(Builder builder) {
        this.id = builder.id;
        this.title = builder.title;
        this.description = builder.description;
        this.background = builder.background;
        this.scenarios = new ArrayList<>(builder.scenarios);
        this.createdAt = builder.createdAt != null ? builder.createdAt : LocalDateTime.now();
        this.updatedAt = builder.updatedAt != null ? builder.updatedAt : LocalDateTime.now();
    }

    /**
     * 添加 Scenario 到 Feature
     * 
     * @param scenario 要添加的 Scenario
     * @throws IllegalArgumentException 如果 scenario 為 null
     */
    public void addScenario(Scenario scenario) {
        if (scenario == null) {
            throw new IllegalArgumentException("Scenario cannot be null");
        }
        this.scenarios.add(scenario);
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 移除指定的 Scenario
     * 
     * @param scenario 要移除的 Scenario
     * @return true 如果成功移除，false 如果 scenario 不存在
     */
    public boolean removeScenario(Scenario scenario) {
        boolean removed = this.scenarios.remove(scenario);
        if (removed) {
            this.updatedAt = LocalDateTime.now();
        }
        return removed;
    }

    /**
     * 獲取已選中的 Scenarios
     * 
     * @return 已選中的 Scenario 列表
     */
    public List<Scenario> getSelectedScenarios() {
        return scenarios.stream()
                .filter(Scenario::isSelected)
                .toList();
    }

    /**
     * 驗證 Feature 是否完整
     * 
     * @return true 如果 Feature 包含標題和至少一個有效的 Scenario
     */
    public boolean isValid() {
        if (title == null || title.isBlank()) {
            return false;
        }
        if (scenarios == null || scenarios.isEmpty()) {
            return false;
        }
        // 檢查所有 scenarios 是否有效
        return scenarios.stream().allMatch(Scenario::isValid);
    }

    /**
     * 更新 Feature 的修改時間
     */
    public void markAsUpdated() {
        this.updatedAt = LocalDateTime.now();
    }

    // Getters
    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public Background getBackground() {
        return background;
    }

    public List<Scenario> getScenarios() {
        return Collections.unmodifiableList(scenarios);
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    // Setters (用於更新操作)
    public void setTitle(String title) {
        Objects.requireNonNull(title, "Title cannot be null");
        if (title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be blank");
        }
        this.title = title;
        markAsUpdated();
    }

    public void setDescription(String description) {
        this.description = description;
        markAsUpdated();
    }

    public void setBackground(Background background) {
        this.background = background;
        markAsUpdated();
    }

    void setId(Long id) {
        this.id = id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        GherkinFeature that = (GherkinFeature) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "GherkinFeature{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", scenariosCount=" + (scenarios != null ? scenarios.size() : 0) +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }

    /**
     * Builder 類別用於構建 GherkinFeature 實例
     */
    public static class Builder {
        private Long id;
        private String title;
        private String description;
        private Background background;
        private List<Scenario> scenarios = new ArrayList<>();
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder title(String title) {
            this.title = title;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder background(Background background) {
            this.background = background;
            return this;
        }

        public Builder scenarios(List<Scenario> scenarios) {
            this.scenarios = scenarios != null ? new ArrayList<>(scenarios) : new ArrayList<>();
            return this;
        }

        public Builder addScenario(Scenario scenario) {
            if (scenario != null) {
                this.scenarios.add(scenario);
            }
            return this;
        }

        public Builder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Builder updatedAt(LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }

        public GherkinFeature build() {
            if (title == null) {
                throw new IllegalStateException("Title is required");
            }
            if (title.isBlank()) {
                throw new IllegalStateException("Title cannot be blank");
            }
            return new GherkinFeature(this);
        }
    }

    /**
     * 創建一個新的 Builder 實例
     * 
     * @return Builder 實例
     */
    public static Builder builder() {
        return new Builder();
    }
}
