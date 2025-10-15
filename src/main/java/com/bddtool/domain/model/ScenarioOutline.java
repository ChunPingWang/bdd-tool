package com.bddtool.domain.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * ScenarioOutline 領域實體
 * 
 * 代表 Gherkin Scenario Outline，繼承自 Scenario，額外包含 Examples 資料表。
 * Scenario Outline 用於參數化測試，可以使用不同的資料組合執行同一個測試場景。
 * 此類遵循六角形架構原則，不包含任何框架依賴，是純 Java 業務邏輯。
 */
public class ScenarioOutline extends Scenario {

    private Examples examples;

    /**
     * 私有構造函數，使用 Builder 模式創建實例
     */
    private ScenarioOutline(Builder builder) {
        super(builder);
        this.examples = builder.examples;
    }

    /**
     * Examples 資料表
     */
    public static class Examples {
        private final List<String> headers;
        private final List<Map<String, String>> rows;

        /**
         * 私有構造函數
         */
        private Examples(List<String> headers, List<Map<String, String>> rows) {
            this.headers = List.copyOf(headers);
            this.rows = List.copyOf(rows);
        }

        /**
         * 創建 Examples 實例
         * 
         * @param headers 表頭列表
         * @param rows 資料行列表
         * @return Examples 實例
         */
        public static Examples of(List<String> headers, List<Map<String, String>> rows) {
            Objects.requireNonNull(headers, "Headers cannot be null");
            Objects.requireNonNull(rows, "Rows cannot be null");
            
            if (headers.isEmpty()) {
                throw new IllegalArgumentException("Headers cannot be empty");
            }
            
            // 驗證每一行的鍵都在表頭中
            for (Map<String, String> row : rows) {
                for (String key : row.keySet()) {
                    if (!headers.contains(key)) {
                        throw new IllegalArgumentException(
                            "Row contains key '" + key + "' which is not in headers"
                        );
                    }
                }
            }
            
            return new Examples(headers, rows);
        }

        /**
         * 創建空的 Examples 實例
         * 
         * @return 空的 Examples 實例
         */
        public static Examples empty() {
            return new Examples(Collections.emptyList(), Collections.emptyList());
        }

        /**
         * 獲取表頭
         * 
         * @return 表頭列表
         */
        public List<String> getHeaders() {
            return headers;
        }

        /**
         * 獲取資料行
         * 
         * @return 資料行列表
         */
        public List<Map<String, String>> getRows() {
            return rows;
        }

        /**
         * 獲取資料行數量
         * 
         * @return 資料行數量
         */
        public int size() {
            return rows.size();
        }

        /**
         * 判斷是否為空
         * 
         * @return true 如果沒有任何資料行
         */
        public boolean isEmpty() {
            return rows.isEmpty();
        }

        /**
         * 驗證 Examples 是否有效
         * 
         * @return true 如果表頭不為空且所有資料行都包含所有表頭的鍵
         */
        public boolean isValid() {
            if (headers.isEmpty()) {
                return false;
            }
            
            for (Map<String, String> row : rows) {
                if (!row.keySet().containsAll(headers)) {
                    return false;
                }
            }
            
            return true;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            Examples examples = (Examples) o;
            return Objects.equals(headers, examples.headers) &&
                    Objects.equals(rows, examples.rows);
        }

        @Override
        public int hashCode() {
            return Objects.hash(headers, rows);
        }

        @Override
        public String toString() {
            return "Examples{" +
                    "headers=" + headers +
                    ", rowsCount=" + rows.size() +
                    '}';
        }

        /**
         * Builder 類別用於構建 Examples 實例
         */
        public static class Builder {
            private final List<String> headers = new ArrayList<>();
            private final List<Map<String, String>> rows = new ArrayList<>();

            /**
             * 設置表頭
             * 
             * @param headers 表頭列表
             * @return Builder 實例
             */
            public Builder headers(List<String> headers) {
                this.headers.clear();
                if (headers != null) {
                    this.headers.addAll(headers);
                }
                return this;
            }

            /**
             * 添加表頭
             * 
             * @param header 表頭名稱
             * @return Builder 實例
             */
            public Builder addHeader(String header) {
                if (header != null && !header.isBlank()) {
                    this.headers.add(header);
                }
                return this;
            }

            /**
             * 添加資料行
             * 
             * @param row 資料行
             * @return Builder 實例
             */
            public Builder addRow(Map<String, String> row) {
                if (row != null) {
                    this.rows.add(new LinkedHashMap<>(row));
                }
                return this;
            }

            /**
             * 添加資料行（使用變長參數）
             * 
             * @param values 資料值，順序對應表頭
             * @return Builder 實例
             */
            public Builder addRow(String... values) {
                if (values.length != headers.size()) {
                    throw new IllegalArgumentException(
                        "Number of values (" + values.length + 
                        ") does not match number of headers (" + headers.size() + ")"
                    );
                }
                
                Map<String, String> row = new LinkedHashMap<>();
                for (int i = 0; i < headers.size(); i++) {
                    row.put(headers.get(i), values[i]);
                }
                this.rows.add(row);
                return this;
            }

            /**
             * 構建 Examples 實例
             * 
             * @return Examples 實例
             */
            public Examples build() {
                return Examples.of(headers, rows);
            }
        }

        /**
         * 創建 Builder 實例
         * 
         * @return Builder 實例
         */
        public static Builder builder() {
            return new Builder();
        }
    }

    /**
     * 獲取 Examples 資料表
     * 
     * @return Examples 資料表
     */
    public Examples getExamples() {
        return examples;
    }

    /**
     * 設置 Examples 資料表
     * 
     * @param examples Examples 資料表
     */
    public void setExamples(Examples examples) {
        this.examples = examples;
    }

    /**
     * 驗證 ScenarioOutline 是否完整
     * 覆寫父類方法，額外檢查 Examples
     * 
     * @return true 如果基本驗證通過且包含有效的 Examples
     */
    @Override
    public boolean isValid() {
        return super.isValid() 
                && examples != null 
                && examples.isValid() 
                && !examples.isEmpty();
    }

    @Override
    public String toString() {
        return "ScenarioOutline{" +
                "id=" + getId() +
                ", title='" + getTitle() + '\'' +
                ", type=" + getType() +
                ", examplesCount=" + (examples != null ? examples.size() : 0) +
                ", selected=" + isSelected() +
                '}';
    }

    /**
     * Builder 類別用於構建 ScenarioOutline 實例
     */
    public static class Builder extends Scenario.Builder<Builder> {
        private Examples examples;

        @Override
        protected Builder self() {
            return this;
        }

        /**
         * 設置 Examples 資料表
         * 
         * @param examples Examples 資料表
         * @return Builder 實例
         */
        public Builder examples(Examples examples) {
            this.examples = examples;
            return this;
        }

        @Override
        public ScenarioOutline build() {
            Objects.requireNonNull(examples, "Examples is required for ScenarioOutline");
            return new ScenarioOutline(this);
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
