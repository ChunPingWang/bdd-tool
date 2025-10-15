package com.bddtool.domain.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Background 值物件
 * 
 * 代表 Gherkin Feature 的背景，包含一組 Given 步驟，
 * 這些步驟在每個 Scenario 執行前都會執行。
 * 此類為不可變值物件，遵循六角形架構原則，不包含任何框架依賴。
 */
public final class Background {

    private final List<Step> givenSteps;

    /**
     * 私有構造函數
     * 
     * @param givenSteps Given 步驟列表
     */
    private Background(List<Step> givenSteps) {
        Objects.requireNonNull(givenSteps, "Given steps cannot be null");
        
        // 驗證所有步驟都是 Given 類型
        for (Step step : givenSteps) {
            if (step.getType() != Step.StepType.GIVEN && 
                step.getType() != Step.StepType.AND && 
                step.getType() != Step.StepType.BUT) {
                throw new IllegalArgumentException(
                    "Background can only contain Given, And, or But steps, found: " + step.getType()
                );
            }
        }
        
        this.givenSteps = List.copyOf(givenSteps);
    }

    /**
     * 創建 Background 實例
     * 
     * @param givenSteps Given 步驟列表
     * @return Background 實例
     * @throws IllegalArgumentException 如果包含非 Given 類型的步驟
     */
    public static Background of(List<Step> givenSteps) {
        return new Background(givenSteps);
    }

    /**
     * 創建空的 Background 實例
     * 
     * @return 空的 Background 實例
     */
    public static Background empty() {
        return new Background(Collections.emptyList());
    }

    /**
     * 創建包含單個步驟的 Background
     * 
     * @param step Given 步驟
     * @return Background 實例
     */
    public static Background of(Step step) {
        Objects.requireNonNull(step, "Step cannot be null");
        return new Background(List.of(step));
    }

    /**
     * 創建 Builder 實例
     * 
     * @return Builder 實例
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * 判斷 Background 是否為空
     * 
     * @return true 如果沒有任何步驟
     */
    public boolean isEmpty() {
        return givenSteps.isEmpty();
    }

    /**
     * 獲取步驟數量
     * 
     * @return 步驟數量
     */
    public int size() {
        return givenSteps.size();
    }

    /**
     * 獲取 Given 步驟列表（不可修改）
     * 
     * @return Given 步驟列表
     */
    public List<Step> getGivenSteps() {
        return givenSteps;
    }

    /**
     * 驗證 Background 是否有效
     * 
     * @return true 如果所有步驟都有效
     */
    public boolean isValid() {
        return givenSteps.stream().allMatch(Step::isValid);
    }

    /**
     * 添加新步驟，返回新的 Background 實例（不可變）
     * 
     * @param step 要添加的步驟
     * @return 新的 Background 實例
     */
    public Background addStep(Step step) {
        Objects.requireNonNull(step, "Step cannot be null");
        List<Step> newSteps = new ArrayList<>(this.givenSteps);
        newSteps.add(step);
        return new Background(newSteps);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Background that = (Background) o;
        return Objects.equals(givenSteps, that.givenSteps);
    }

    @Override
    public int hashCode() {
        return Objects.hash(givenSteps);
    }

    @Override
    public String toString() {
        return "Background{" +
                "steps=" + givenSteps.size() +
                '}';
    }

    /**
     * Builder 類別用於構建 Background 實例
     */
    public static class Builder {
        private final List<Step> givenSteps = new ArrayList<>();

        /**
         * 添加 Given 步驟
         * 
         * @param step Given 步驟
         * @return Builder 實例
         */
        public Builder addStep(Step step) {
            if (step != null) {
                this.givenSteps.add(step);
            }
            return this;
        }

        /**
         * 添加多個 Given 步驟
         * 
         * @param steps Given 步驟列表
         * @return Builder 實例
         */
        public Builder addSteps(List<Step> steps) {
            if (steps != null) {
                this.givenSteps.addAll(steps);
            }
            return this;
        }

        /**
         * 添加 Given 步驟（使用描述文本）
         * 
         * @param description 步驟描述
         * @return Builder 實例
         */
        public Builder given(String description) {
            this.givenSteps.add(Step.given(description));
            return this;
        }

        /**
         * 添加 And 步驟
         * 
         * @param description 步驟描述
         * @return Builder 實例
         */
        public Builder and(String description) {
            this.givenSteps.add(Step.and(description));
            return this;
        }

        /**
         * 構建 Background 實例
         * 
         * @return Background 實例
         */
        public Background build() {
            return new Background(givenSteps);
        }
    }
}
