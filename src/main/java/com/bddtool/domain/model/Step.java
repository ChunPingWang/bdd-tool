package com.bddtool.domain.model;

import java.util.Objects;

/**
 * Step 值物件
 * 
 * 代表 Gherkin 中的一個步驟，包含步驟類型和描述。
 * 此類為不可變值物件，遵循六角形架構原則，不包含任何框架依賴。
 */
public final class Step {

    private final StepType type;
    private final String description;

    /**
     * 步驟類型枚舉
     */
    public enum StepType {
        /**
         * Given: 前置條件
         */
        GIVEN("Given"),
        
        /**
         * When: 執行動作
         */
        WHEN("When"),
        
        /**
         * Then: 預期結果
         */
        THEN("Then"),
        
        /**
         * And: 連接同類型的步驟
         */
        AND("And"),
        
        /**
         * But: 連接相反的步驟
         */
        BUT("But");

        private final String keyword;

        StepType(String keyword) {
            this.keyword = keyword;
        }

        public String getKeyword() {
            return keyword;
        }

        /**
         * 判斷是否為主要步驟類型（Given/When/Then）
         * 
         * @return true 如果是 Given、When 或 Then
         */
        public boolean isPrimary() {
            return this == GIVEN || this == WHEN || this == THEN;
        }

        /**
         * 判斷是否為連接詞（And/But）
         * 
         * @return true 如果是 And 或 But
         */
        public boolean isConnector() {
            return this == AND || this == BUT;
        }
    }

    /**
     * 私有構造函數
     * 
     * @param type 步驟類型
     * @param description 步驟描述
     */
    private Step(StepType type, String description) {
        this.type = Objects.requireNonNull(type, "Step type cannot be null");
        this.description = Objects.requireNonNull(description, "Step description cannot be null");
        
        if (description.isBlank()) {
            throw new IllegalArgumentException("Step description cannot be blank");
        }
    }

    /**
     * 創建 Given 步驟
     * 
     * @param description 步驟描述
     * @return Step 實例
     */
    public static Step given(String description) {
        return new Step(StepType.GIVEN, description);
    }

    /**
     * 創建 When 步驟
     * 
     * @param description 步驟描述
     * @return Step 實例
     */
    public static Step when(String description) {
        return new Step(StepType.WHEN, description);
    }

    /**
     * 創建 Then 步驟
     * 
     * @param description 步驟描述
     * @return Step 實例
     */
    public static Step then(String description) {
        return new Step(StepType.THEN, description);
    }

    /**
     * 創建 And 步驟
     * 
     * @param description 步驟描述
     * @return Step 實例
     */
    public static Step and(String description) {
        return new Step(StepType.AND, description);
    }

    /**
     * 創建 But 步驟
     * 
     * @param description 步驟描述
     * @return Step 實例
     */
    public static Step but(String description) {
        return new Step(StepType.BUT, description);
    }

    /**
     * 創建指定類型的步驟
     * 
     * @param type 步驟類型
     * @param description 步驟描述
     * @return Step 實例
     */
    public static Step of(StepType type, String description) {
        return new Step(type, description);
    }

    /**
     * 獲取步驟的完整文本（包含關鍵字）
     * 
     * @return 完整的步驟文本，例如 "Given 使用者已登入"
     */
    public String getFullText() {
        return type.getKeyword() + " " + description;
    }

    /**
     * 驗證步驟是否有效
     * 
     * @return true 如果步驟包含類型和非空描述
     */
    public boolean isValid() {
        return type != null && description != null && !description.isBlank();
    }

    // Getters
    public StepType getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Step step = (Step) o;
        return type == step.type && Objects.equals(description, step.description);
    }

    @Override
    public int hashCode() {
        return Objects.hash(type, description);
    }

    @Override
    public String toString() {
        return getFullText();
    }
}
