package com.bddtool.domain.port;

import com.bddtool.domain.model.GherkinFeature;
import java.nio.file.Path;
import java.util.List;

/**
 * FileStoragePort 輸出埠（介面）
 * 
 * 定義檔案儲存操作的介面，主要用於將 GherkinFeature 寫入 .feature 檔案。
 * 此 Port 遵循六角形架構原則，由 Domain Layer 定義，在 Adapter Layer 實作。
 * Domain Layer 和 Application Layer 依賴此介面，而不依賴具體的檔案系統實作。
 * 
 * 職責：
 * 1. 將 GherkinFeature 轉換為 Gherkin 格式並寫入檔案
 * 2. 提供檔案操作的領域語言介面
 * 3. 隔離 Domain Layer 與檔案系統實作細節
 */
public interface FileStoragePort {

    /**
     * 檔案儲存選項
     * 配置檔案寫入的各種參數
     */
    record StorageOptions(
        boolean overwrite,
        boolean createDirectories,
        String encoding,
        String lineEnding
    ) {
        /**
         * 創建儲存選項
         */
        public StorageOptions {
            encoding = encoding != null ? encoding : "UTF-8";
            lineEnding = lineEnding != null ? lineEnding : System.lineSeparator();
        }

        /**
         * 創建預設選項
         * 
         * @return 預設儲存選項
         */
        public static StorageOptions defaults() {
            return new StorageOptions(true, true, "UTF-8", System.lineSeparator());
        }

        /**
         * 創建不覆蓋現有檔案的選項
         * 
         * @return 不覆蓋選項
         */
        public static StorageOptions noOverwrite() {
            return new StorageOptions(false, true, "UTF-8", System.lineSeparator());
        }

        /**
         * 創建使用 Unix 換行符的選項
         * 
         * @return Unix 換行符選項
         */
        public static StorageOptions unixLineEnding() {
            return new StorageOptions(true, true, "UTF-8", "\n");
        }

        /**
         * 創建使用 Windows 換行符的選項
         * 
         * @return Windows 換行符選項
         */
        public static StorageOptions windowsLineEnding() {
            return new StorageOptions(true, true, "UTF-8", "\r\n");
        }
    }

    /**
     * 檔案儲存結果
     * 包含儲存操作的結果資訊
     */
    record StorageResult(
        Path filePath,
        long fileSize,
        boolean created,
        boolean overwritten
    ) {
        /**
         * 創建儲存結果
         */
        public StorageResult {
            if (filePath == null) {
                throw new IllegalArgumentException("File path cannot be null");
            }
            if (fileSize < 0) {
                throw new IllegalArgumentException("File size cannot be negative");
            }
        }

        /**
         * 判斷是否成功儲存
         * 
         * @return true 如果檔案已創建或覆寫
         */
        public boolean isSuccess() {
            return created || overwritten;
        }

        /**
         * 獲取檔案的絕對路徑字串
         * 
         * @return 絕對路徑
         */
        public String getAbsolutePath() {
            return filePath.toAbsolutePath().toString();
        }
    }

    /**
     * 將 GherkinFeature 寫入檔案
     * 
     * 此方法會將 Feature 轉換為標準的 Gherkin 格式，並寫入指定路徑。
     * 如果檔案已存在，根據選項決定是否覆寫。
     * 
     * @param feature 要寫入的 Feature
     * @param path 目標檔案路徑
     * @return 儲存結果
     * @throws FileStorageException 如果寫入失敗
     * @throws IllegalArgumentException 如果參數無效
     */
    StorageResult writeFeatureFile(GherkinFeature feature, String path);

    /**
     * 將 GherkinFeature 寫入檔案（帶選項）
     * 
     * @param feature 要寫入的 Feature
     * @param path 目標檔案路徑
     * @param options 儲存選項
     * @return 儲存結果
     * @throws FileStorageException 如果寫入失敗
     * @throws IllegalArgumentException 如果參數無效
     */
    StorageResult writeFeatureFile(GherkinFeature feature, String path, StorageOptions options);

    /**
     * 將 GherkinFeature 寫入檔案（使用 Path 物件）
     * 
     * @param feature 要寫入的 Feature
     * @param path 目標檔案路徑
     * @param options 儲存選項
     * @return 儲存結果
     * @throws FileStorageException 如果寫入失敗
     * @throws IllegalArgumentException 如果參數無效
     */
    StorageResult writeFeatureFile(GherkinFeature feature, Path path, StorageOptions options);

    /**
     * 批次寫入多個 GherkinFeature
     * 
     * 將多個 Feature 寫入指定目錄，每個 Feature 一個檔案。
     * 檔案名稱根據 Feature 標題自動生成。
     * 
     * @param features Feature 列表
     * @param directoryPath 目標目錄路徑
     * @return 儲存結果列表
     * @throws FileStorageException 如果寫入失敗
     * @throws IllegalArgumentException 如果參數無效
     */
    List<StorageResult> writeFeatureFiles(List<GherkinFeature> features, String directoryPath);

    /**
     * 批次寫入多個 GherkinFeature（帶選項）
     * 
     * @param features Feature 列表
     * @param directoryPath 目標目錄路徑
     * @param options 儲存選項
     * @return 儲存結果列表
     * @throws FileStorageException 如果寫入失敗
     * @throws IllegalArgumentException 如果參數無效
     */
    List<StorageResult> writeFeatureFiles(
        List<GherkinFeature> features,
        String directoryPath,
        StorageOptions options
    );

    /**
     * 將 GherkinFeature 轉換為 Gherkin 格式的字串
     * 
     * 此方法僅進行格式轉換，不實際寫入檔案。
     * 
     * @param feature 要轉換的 Feature
     * @return Gherkin 格式的字串
     * @throws IllegalArgumentException 如果 feature 無效
     */
    String formatFeature(GherkinFeature feature);

    /**
     * 讀取 .feature 檔案並解析為 GherkinFeature
     * 
     * @param path 檔案路徑
     * @return 解析後的 Feature
     * @throws FileStorageException 如果讀取或解析失敗
     * @throws IllegalArgumentException 如果路徑無效
     */
    GherkinFeature readFeatureFile(String path);

    /**
     * 讀取 .feature 檔案並解析為 GherkinFeature（使用 Path 物件）
     * 
     * @param path 檔案路徑
     * @return 解析後的 Feature
     * @throws FileStorageException 如果讀取或解析失敗
     * @throws IllegalArgumentException 如果路徑無效
     */
    GherkinFeature readFeatureFile(Path path);

    /**
     * 檢查檔案是否存在
     * 
     * @param path 檔案路徑
     * @return true 如果檔案存在
     */
    boolean fileExists(String path);

    /**
     * 檢查目錄是否存在
     * 
     * @param path 目錄路徑
     * @return true 如果目錄存在
     */
    boolean directoryExists(String path);

    /**
     * 創建目錄（包括父目錄）
     * 
     * @param path 目錄路徑
     * @return true 如果目錄創建成功或已存在
     * @throws FileStorageException 如果創建失敗
     */
    boolean createDirectories(String path);

    /**
     * 刪除檔案
     * 
     * @param path 檔案路徑
     * @return true 如果刪除成功
     * @throws FileStorageException 如果刪除失敗
     */
    boolean deleteFile(String path);

    /**
     * 根據 Feature 標題生成檔案名稱
     * 
     * 將 Feature 標題轉換為合法的檔案名稱，並加上 .feature 副檔名。
     * 
     * @param featureTitle Feature 標題
     * @return 檔案名稱
     */
    String generateFileName(String featureTitle);

    /**
     * 列出目錄中的所有 .feature 檔案
     * 
     * @param directoryPath 目錄路徑
     * @return 檔案路徑列表
     * @throws FileStorageException 如果列舉失敗
     */
    List<Path> listFeatureFiles(String directoryPath);

    /**
     * 驗證路徑是否合法
     * 
     * @param path 路徑字串
     * @return true 如果路徑合法
     */
    boolean isValidPath(String path);

    /**
     * 獲取檔案的大小
     * 
     * @param path 檔案路徑
     * @return 檔案大小（位元組）
     * @throws FileStorageException 如果獲取失敗
     */
    long getFileSize(String path);

    /**
     * 檔案儲存異常
     * 
     * 當檔案操作失敗時拋出的異常
     */
    class FileStorageException extends RuntimeException {
        private final String errorCode;
        private final String filePath;

        /**
         * 創建檔案儲存異常
         * 
         * @param message 錯誤訊息
         */
        public FileStorageException(String message) {
            super(message);
            this.errorCode = "UNKNOWN";
            this.filePath = "";
        }

        /**
         * 創建帶錯誤代碼的檔案儲存異常
         * 
         * @param message 錯誤訊息
         * @param errorCode 錯誤代碼
         */
        public FileStorageException(String message, String errorCode) {
            super(message);
            this.errorCode = errorCode;
            this.filePath = "";
        }

        /**
         * 創建帶檔案路徑的檔案儲存異常
         * 
         * @param message 錯誤訊息
         * @param errorCode 錯誤代碼
         * @param filePath 檔案路徑
         */
        public FileStorageException(String message, String errorCode, String filePath) {
            super(message);
            this.errorCode = errorCode;
            this.filePath = filePath != null ? filePath : "";
        }

        /**
         * 創建帶原因的檔案儲存異常
         * 
         * @param message 錯誤訊息
         * @param cause 原因
         */
        public FileStorageException(String message, Throwable cause) {
            super(message, cause);
            this.errorCode = "UNKNOWN";
            this.filePath = "";
        }

        /**
         * 創建完整的檔案儲存異常
         * 
         * @param message 錯誤訊息
         * @param errorCode 錯誤代碼
         * @param filePath 檔案路徑
         * @param cause 原因
         */
        public FileStorageException(String message, String errorCode, String filePath, Throwable cause) {
            super(message, cause);
            this.errorCode = errorCode;
            this.filePath = filePath != null ? filePath : "";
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
         * 獲取檔案路徑
         * 
         * @return 檔案路徑
         */
        public String getFilePath() {
            return filePath;
        }

        /**
         * 判斷是否為權限錯誤
         * 
         * @return true 如果是權限錯誤
         */
        public boolean isPermissionError() {
            return "PERMISSION".equals(errorCode);
        }

        /**
         * 判斷是否為檔案已存在錯誤
         * 
         * @return true 如果是檔案已存在錯誤
         */
        public boolean isFileExistsError() {
            return "FILE_EXISTS".equals(errorCode);
        }

        /**
         * 判斷是否為檔案不存在錯誤
         * 
         * @return true 如果是檔案不存在錯誤
         */
        public boolean isFileNotFoundError() {
            return "FILE_NOT_FOUND".equals(errorCode);
        }

        /**
         * 判斷是否為 IO 錯誤
         * 
         * @return true 如果是 IO 錯誤
         */
        public boolean isIOError() {
            return "IO_ERROR".equals(errorCode);
        }
    }
}
