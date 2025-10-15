package com.bddtool.domain.port;

import com.bddtool.domain.model.GherkinFeature;
import java.util.List;
import java.util.Optional;

/**
 * GherkinRepositoryPort 輸出埠（介面）
 * 
 * 定義 Gherkin Feature 持久化的介面。
 * 此 Port 遵循六角形架構原則，由 Domain Layer 定義，在 Adapter Layer 實作。
 * Domain Layer 和 Application Layer 依賴此介面，而不依賴具體的持久化技術（如 JPA）。
 * 
 * 職責：
 * 1. 提供 Feature 的 CRUD 操作
 * 2. 隔離 Domain Layer 與資料庫實作細節
 * 3. 定義資料存取的領域語言
 */
public interface GherkinRepositoryPort {

    /**
     * 儲存 GherkinFeature
     * 
     * 如果 Feature 已存在（有 ID），則更新；否則創建新的 Feature。
     * 
     * @param feature 要儲存的 Feature
     * @return 儲存後的 Feature（包含生成的 ID 和更新的時間戳記）
     * @throws RepositoryException 如果儲存失敗
     * @throws IllegalArgumentException 如果 feature 為 null 或無效
     */
    GherkinFeature save(GherkinFeature feature);

    /**
     * 根據 ID 查詢 GherkinFeature
     * 
     * @param id Feature ID
     * @return Optional 包含找到的 Feature，如果不存在則為空
     * @throws RepositoryException 如果查詢失敗
     * @throws IllegalArgumentException 如果 id 為 null
     */
    Optional<GherkinFeature> findById(Long id);

    /**
     * 查詢所有 GherkinFeature
     * 
     * @return Feature 列表，如果沒有資料則返回空列表
     * @throws RepositoryException 如果查詢失敗
     */
    List<GherkinFeature> findAll();

    /**
     * 根據標題查詢 GherkinFeature
     * 
     * @param title Feature 標題
     * @return 符合標題的 Feature 列表
     * @throws RepositoryException 如果查詢失敗
     * @throws IllegalArgumentException 如果 title 為 null 或空白
     */
    List<GherkinFeature> findByTitle(String title);

    /**
     * 根據標題進行模糊查詢
     * 
     * @param titlePattern 標題模式（可使用萬用字元）
     * @return 符合模式的 Feature 列表
     * @throws RepositoryException 如果查詢失敗
     * @throws IllegalArgumentException 如果 titlePattern 為 null 或空白
     */
    List<GherkinFeature> findByTitleContaining(String titlePattern);

    /**
     * 根據建立時間範圍查詢 GherkinFeature
     * 
     * @param startDate 開始時間（包含）
     * @param endDate 結束時間（包含）
     * @return 符合條件的 Feature 列表
     * @throws RepositoryException 如果查詢失敗
     * @throws IllegalArgumentException 如果日期參數無效
     */
    List<GherkinFeature> findByCreatedAtBetween(
        java.time.LocalDateTime startDate,
        java.time.LocalDateTime endDate
    );

    /**
     * 根據 ID 刪除 GherkinFeature
     * 
     * @param id Feature ID
     * @return true 如果刪除成功，false 如果 Feature 不存在
     * @throws RepositoryException 如果刪除失敗
     * @throws IllegalArgumentException 如果 id 為 null
     */
    boolean deleteById(Long id);

    /**
     * 刪除 GherkinFeature
     * 
     * @param feature 要刪除的 Feature
     * @return true 如果刪除成功，false 如果 Feature 不存在
     * @throws RepositoryException 如果刪除失敗
     * @throws IllegalArgumentException 如果 feature 為 null
     */
    boolean delete(GherkinFeature feature);

    /**
     * 檢查指定 ID 的 Feature 是否存在
     * 
     * @param id Feature ID
     * @return true 如果存在
     * @throws RepositoryException 如果檢查失敗
     * @throws IllegalArgumentException 如果 id 為 null
     */
    boolean existsById(Long id);

    /**
     * 檢查指定標題的 Feature 是否存在
     * 
     * @param title Feature 標題
     * @return true 如果存在
     * @throws RepositoryException 如果檢查失敗
     * @throws IllegalArgumentException 如果 title 為 null 或空白
     */
    boolean existsByTitle(String title);

    /**
     * 計算 Feature 總數
     * 
     * @return Feature 數量
     * @throws RepositoryException 如果計算失敗
     */
    long count();

    /**
     * 刪除所有 GherkinFeature
     * 
     * 注意：此操作會刪除所有資料，應謹慎使用
     * 
     * @throws RepositoryException 如果刪除失敗
     */
    void deleteAll();

    /**
     * 批次儲存 GherkinFeature
     * 
     * @param features 要儲存的 Feature 列表
     * @return 儲存後的 Feature 列表
     * @throws RepositoryException 如果儲存失敗
     * @throws IllegalArgumentException 如果 features 為 null 或包含無效元素
     */
    List<GherkinFeature> saveAll(List<GherkinFeature> features);

    /**
     * 根據 ID 列表查詢 GherkinFeature
     * 
     * @param ids Feature ID 列表
     * @return Feature 列表，不存在的 ID 會被忽略
     * @throws RepositoryException 如果查詢失敗
     * @throws IllegalArgumentException 如果 ids 為 null
     */
    List<GherkinFeature> findAllById(List<Long> ids);

    /**
     * 分頁查詢 GherkinFeature
     * 
     * @param page 頁碼（從 0 開始）
     * @param size 每頁大小
     * @return Feature 列表
     * @throws RepositoryException 如果查詢失敗
     * @throws IllegalArgumentException 如果參數無效（page < 0 或 size <= 0）
     */
    List<GherkinFeature> findAll(int page, int size);

    /**
     * 分頁結果
     * 包含分頁資訊的查詢結果
     */
    record PageResult(
        List<GherkinFeature> content,
        int pageNumber,
        int pageSize,
        long totalElements,
        int totalPages
    ) {
        /**
         * 創建分頁結果
         */
        public PageResult {
            content = content != null ? List.copyOf(content) : List.of();
            if (pageNumber < 0) {
                throw new IllegalArgumentException("Page number cannot be negative");
            }
            if (pageSize <= 0) {
                throw new IllegalArgumentException("Page size must be positive");
            }
            if (totalElements < 0) {
                throw new IllegalArgumentException("Total elements cannot be negative");
            }
            if (totalPages < 0) {
                throw new IllegalArgumentException("Total pages cannot be negative");
            }
        }

        /**
         * 判斷是否有下一頁
         * 
         * @return true 如果有下一頁
         */
        public boolean hasNext() {
            return pageNumber < totalPages - 1;
        }

        /**
         * 判斷是否有上一頁
         * 
         * @return true 如果有上一頁
         */
        public boolean hasPrevious() {
            return pageNumber > 0;
        }

        /**
         * 判斷是否為第一頁
         * 
         * @return true 如果是第一頁
         */
        public boolean isFirst() {
            return pageNumber == 0;
        }

        /**
         * 判斷是否為最後一頁
         * 
         * @return true 如果是最後一頁
         */
        public boolean isLast() {
            return pageNumber == totalPages - 1;
        }

        /**
         * 獲取當前頁的元素數量
         * 
         * @return 元素數量
         */
        public int numberOfElements() {
            return content.size();
        }

        /**
         * 判斷是否為空頁
         * 
         * @return true 如果沒有任何元素
         */
        public boolean isEmpty() {
            return content.isEmpty();
        }
    }

    /**
     * 分頁查詢 GherkinFeature（返回分頁結果）
     * 
     * @param page 頁碼（從 0 開始）
     * @param size 每頁大小
     * @return 分頁結果
     * @throws RepositoryException 如果查詢失敗
     * @throws IllegalArgumentException 如果參數無效
     */
    PageResult findAllPaged(int page, int size);

    /**
     * Repository 異常
     * 
     * 當資料存取操作失敗時拋出的異常
     */
    class RepositoryException extends RuntimeException {
        private final String errorCode;

        /**
         * 創建 Repository 異常
         * 
         * @param message 錯誤訊息
         */
        public RepositoryException(String message) {
            super(message);
            this.errorCode = "UNKNOWN";
        }

        /**
         * 創建帶錯誤代碼的 Repository 異常
         * 
         * @param message 錯誤訊息
         * @param errorCode 錯誤代碼
         */
        public RepositoryException(String message, String errorCode) {
            super(message);
            this.errorCode = errorCode;
        }

        /**
         * 創建帶原因的 Repository 異常
         * 
         * @param message 錯誤訊息
         * @param cause 原因
         */
        public RepositoryException(String message, Throwable cause) {
            super(message, cause);
            this.errorCode = "UNKNOWN";
        }

        /**
         * 創建完整的 Repository 異常
         * 
         * @param message 錯誤訊息
         * @param errorCode 錯誤代碼
         * @param cause 原因
         */
        public RepositoryException(String message, String errorCode, Throwable cause) {
            super(message, cause);
            this.errorCode = errorCode;
        }

        /**
         * 獲取錯誤代碼
         * 
         * @return 錯誤代碼
         */
        public String getErrorCode() {
            return errorCode;
        }

        /**
         * 判斷是否為連接錯誤
         * 
         * @return true 如果是連接錯誤
         */
        public boolean isConnectionError() {
            return "CONNECTION".equals(errorCode);
        }

        /**
         * 判斷是否為資料完整性錯誤
         * 
         * @return true 如果是資料完整性錯誤
         */
        public boolean isDataIntegrityError() {
            return "DATA_INTEGRITY".equals(errorCode);
        }
    }
}
