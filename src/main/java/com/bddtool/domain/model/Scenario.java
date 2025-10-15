package com.bddtool.domain.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Scenario 領域實體
 * 
 * 代表一個 Gherkin Scenario，包含標題、類型（正向/反向）、步驟集合和選中狀態。
 * 此類遵循六角形架構原則，不包含任何框架依賴，是純 Java 業務邏輯。
 */
public class Scenario {

    private Long id;
    private String title;
    private ScenarioType type;
    private List<Step> givenSteps;
    private List<Step> whenSteps;
    private List<Step> thenSteps;
    private boolean selected;

    /**
     * Scenario 類型枚舉
     */
    public enum ScenarioType {
        /**
         * 正向場景：測試正常的業務流程
         */
        POSITIVE("正向場景"),
        
        /**
         * 反向場景：測試異常情況和錯誤處理
         */
        NEGATIVE("反向場景");

        private final String displayName;

        ScenarioType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    /**
     * 私有構造函數，使用 Builder 模式創建實例
     */
    protected Scenario(Builder<?> builder) {
        this.id = builder.id;
        this.title = builder.title;
        this.type = builder.type;
        this.givenSteps = new ArrayList<>(builder.givenSteps);
        this.whenSteps = new ArrayList<>(builder.whenSteps);
        this.thenSteps = new ArrayList<>(builder.thenSteps);
        this.selected = builder.selected;
    }

    /**
     * 添加 Given 步驟
     * 
     * @param step 要添加的步驟
     * @throws IllegalArgumentException 如果 step 為 null 或類型不是 GIVEN
     */
    public void addGivenStep(Step step) {
        Objects.requireNonNull(step, "Step cannot be null");
        if (step.getType() != Step.StepType.GIVEN) {
            throw new IllegalArgumentException("Step type must be GIVEN");
        }
        this.givenSteps.add(step);
    }

    /**
     * 添加 When 步驟
     * 
     * @param step 要添加的步驟
     * @throws IllegalArgumentException 如果 step 為 null 或類型不是 WHEN
     */
    public void addWhenStep(Step step) {
        Objects.requireNonNull(step, "Step cannot be null");
        if (step.getType() != Step.StepType.WHEN) {
            throw new IllegalArgumentException("Step type must be WHEN");
        }
        this.whenSteps.add(step);
    }

    /**
     * 添加 Then 步驟
     * 
     * @param step 要添加的步驟
     * @throws IllegalArgumentException 如果 step 為 null 或類型不是 THEN
     */
    public void addThenStep(Step step) {
        Objects.requireNonNull(step, "Step cannot be null");
        if (step.getType() != Step.StepType.THEN) {
            throw new IllegalArgumentException("Step type must be THEN");
        }
        this.thenSteps.add(step);
    }

    /**
     * 獲取所有步驟（按 Given -> When -> Then 順序）
     * 
     * @return 所有步驟的列表
     */
    public List<Step> getAllSteps() {
        List<Step> allSteps = new ArrayList<>();
        allSteps.addAll(givenSteps);
        allSteps.addAll(whenSteps);
        allSteps.addAll(thenSteps);
        return Collections.unmodifiableList(allSteps);
    }

    /**
     * 驗證 Scenario 是否完整
     * 
     * @return true 如果 Scenario 包含標題、至少一個 When 步驟和至少一個 Then 步驟
     */
    public boolean isValid() {
        return title != null && !title.isBlank()
                && !whenSteps.isEmpty()
                && !thenSteps.isEmpty();
    }

    /**
     * 選中此 Scenario
     */
    public void select() {
        this.selected = true;
    }

    /**
     * 取消選中此 Scenario
     */
    public void deselect() {
        this.selected = false;
    }

    /**
     * 切換選中狀態
     */
    public void toggleSelection() {
        this.selected = !this.selected;
    }

    // Getters
    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public ScenarioType getType() {
        return type;
    }

    public List<Step> getGivenSteps() {
        return Collections.unmodifiableList(givenSteps);
    }

    public List<Step> getWhenSteps() {
        return Collections.unmodifiableList(whenSteps);
    }

    public List<Step> getThenSteps() {
        return Collections.unmodifiableList(thenSteps);
    }

    public boolean isSelected() {
        return selected;
    }

    // Setters
    public void setTitle(String title) {
        Objects.requireNonNull(title, "Title cannot be null");
        if (title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be blank");
        }
        this.title = title;
    }

    public void setType(ScenarioType type) {
        Objects.requireNonNull(type, "Type cannot be null");
        this.type = type;
    }

    void setId(Long id) {
        this.id = id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Scenario scenario = (Scenario) o;
        return Objects.equals(id, scenario.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Scenario{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", type=" + type +
                ", givenSteps=" + givenSteps.size() +
                ", whenSteps=" + whenSteps.size() +
                ", thenSteps=" + thenSteps.size() +
                ", selected=" + selected +
                '}';
    }

    /**
     * Builder 類別用於構建 Scenario 實例
     * 使用泛型支持繼承
     */
    public static class Builder<T extends Builder<T>> {
        private Long id;
        private String title;
        private ScenarioType type = ScenarioType.POSITIVE;
        private List<Step> givenSteps = new ArrayList<>();
        private List<Step> whenSteps = new ArrayList<>();
        private List<Step> thenSteps = new ArrayList<>();
        private boolean selected = false;

        @SuppressWarnings("unchecked")
        protected T self() {
            return (T) this;
        }

        public T id(Long id) {
            this.id = id;
            return self();
        }

        public T title(String title) {
            this.title = title;
            return self();
        }

        public T type(ScenarioType type) {
            this.type = type;
            return self();
        }

        public T givenSteps(List<Step> givenSteps) {
            this.givenSteps = givenSteps != null ? new ArrayList<>(givenSteps) : new ArrayList<>();
            return self();
        }

        public T whenSteps(List<Step> whenSteps) {
            this.whenSteps = whenSteps != null ? new ArrayList<>(whenSteps) : new ArrayList<>();
            return self();
        }

        public T thenSteps(List<Step> thenSteps) {
            this.thenSteps = thenSteps != null ? new ArrayList<>(thenSteps) : new ArrayList<>();
            return self();
        }

        public T addGivenStep(Step step) {
            if (step != null) {
                this.givenSteps.add(step);
            }
            return self();
        }

        public T addWhenStep(Step step) {
            if (step != null) {
                this.whenSteps.add(step);
            }
            return self();
        }

        public T addThenStep(Step step) {
            if (step != null) {
                this.thenSteps.add(step);
            }
            return self();
        }

        public T selected(boolean selected) {
            this.selected = selected;
            return self();
        }

        public Scenario build() {
            if (title == null) {
                throw new IllegalStateException("Title is required");
            }
            if (title.isBlank()) {
                throw new IllegalStateException("Title cannot be blank");
            }
            if (type == null) {
                throw new IllegalStateException("Type is required");
            }
            return new Scenario(this);
        }
    }

    /**
     * 創建一個新的 Builder 實例
     * 
     * @return Builder 實例
     */
    public static Builder<? extends Builder<?>> builder() {
        return new Builder<>();
    }
}
