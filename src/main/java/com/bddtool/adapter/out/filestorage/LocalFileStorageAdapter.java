package com.bddtool.adapter.out.filestorage;

import com.bddtool.domain.model.GherkinFeature;
import com.bddtool.domain.port.FileStoragePort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * LocalFileStorageAdapter
 * 
 * 實作 FileStoragePort 介面，提供本地檔案系統的檔案儲存功能。
 * 這是 Adapter Layer 的一部分，負責將 GherkinFeature 寫入 .feature 檔案。
 * 
 * 遵循六角形架構原則：
 * - 實作 Domain Layer 定義的 FileStoragePort 介面
 * - 使用 Spring 註解（@Component）
 * - 包含所有技術實現細節（檔案 I/O 操作）
 * - 可以被其他儲存方案替換（如 S3StorageAdapter）
 * 
 * 功能：
 * 1. 產生 .feature 檔案內容
 * 2. 寫入本地檔案系統
 * 3. 檔案命名規則實作
 * 4. 目錄管理
 * 5. 讀取和解析 .feature 檔案
 * 6. 批次操作支援
 */
@Component
public class LocalFileStorageAdapter implements FileStoragePort {

    private final String basePath;
    private final GherkinFormatter formatter;

    /**
     * 建構子注入
     * 
     * @param basePath 檔案儲存基礎路徑（從配置檔讀取）
     */
    public LocalFileStorageAdapter(
        @Value("${app.file-storage.base-path:./features}") String basePath
    ) {
        this.basePath = basePath;
        this.formatter = new GherkinFormatter();
    }

    @Override
    public StorageResult writeFeatureFile(GherkinFeature feature, String path) {
        return writeFeatureFile(feature, path, StorageOptions.defaults());
    }

    @Override
    public StorageResult writeFeatureFile(GherkinFeature feature, String path, StorageOptions options) {
        if (feature == null) {
            throw new IllegalArgumentException("Feature cannot be null");
        }
        if (path == null || path.isBlank()) {
            throw new IllegalArgumentException("Path cannot be null or empty");
        }

        Path filePath = resolvePath(path);
        return writeFeatureFile(feature, filePath, options);
    }

    @Override
    public StorageResult writeFeatureFile(GherkinFeature feature, Path path, StorageOptions options) {
        if (feature == null) {
            throw new IllegalArgumentException("Feature cannot be null");
        }
        if (path == null) {
            throw new IllegalArgumentException("Path cannot be null");
        }
        if (options == null) {
            options = StorageOptions.defaults();
        }

        try {
            boolean existed = Files.exists(path);
            
            // 檢查是否允許覆寫
            if (existed && !options.overwrite()) {
                throw new FileStorageException(
                    "File already exists and overwrite is disabled: " + path,
                    "FILE_EXISTS",
                    path.toString()
                );
            }

            // 確保父目錄存在
            if (options.createDirectories()) {
                Path parent = path.getParent();
                if (parent != null && !Files.exists(parent)) {
                    Files.createDirectories(parent);
                }
            }

            // 格式化 Feature 為 Gherkin 語法
            String gherkinContent = formatter.format(feature);
            
            // 應用換行符設定
            if (!System.lineSeparator().equals(options.lineEnding())) {
                gherkinContent = gherkinContent.replace(System.lineSeparator(), options.lineEnding());
            }

            // 寫入檔案
            Files.writeString(
                path,
                gherkinContent,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING
            );

            long fileSize = Files.size(path);

            return new StorageResult(
                path,
                fileSize,
                !existed,  // created
                existed    // overwritten
            );

        } catch (IOException e) {
            throw new FileStorageException(
                "Failed to write feature file: " + path,
                "IO_ERROR",
                path.toString(),
                e
            );
        }
    }

    @Override
    public List<StorageResult> writeFeatureFiles(List<GherkinFeature> features, String directoryPath) {
        return writeFeatureFiles(features, directoryPath, StorageOptions.defaults());
    }

    @Override
    public List<StorageResult> writeFeatureFiles(
        List<GherkinFeature> features,
        String directoryPath,
        StorageOptions options
    ) {
        if (features == null || features.isEmpty()) {
            return List.of();
        }
        if (directoryPath == null || directoryPath.isBlank()) {
            throw new IllegalArgumentException("Directory path cannot be null or empty");
        }

        Path directory = resolvePath(directoryPath);
        
        // 確保目錄存在
        if (!Files.exists(directory)) {
            try {
                Files.createDirectories(directory);
            } catch (IOException e) {
                throw new FileStorageException(
                    "Failed to create directory: " + directoryPath,
                    "IO_ERROR",
                    directoryPath,
                    e
                );
            }
        }

        List<StorageResult> results = new ArrayList<>();
        for (GherkinFeature feature : features) {
            // 生成檔案名稱
            String filename = generateFileName(feature.getTitle());
            Path filePath = directory.resolve(filename);
            
            // 寫入檔案
            StorageResult result = writeFeatureFile(feature, filePath, options);
            results.add(result);
        }

        return results;
    }

    @Override
    public String formatFeature(GherkinFeature feature) {
        if (feature == null) {
            throw new IllegalArgumentException("Feature cannot be null");
        }
        return formatter.format(feature);
    }

    @Override
    public GherkinFeature readFeatureFile(String path) {
        if (path == null || path.isBlank()) {
            throw new IllegalArgumentException("Path cannot be null or empty");
        }
        return readFeatureFile(resolvePath(path));
    }

    @Override
    public GherkinFeature readFeatureFile(Path path) {
        if (path == null) {
            throw new IllegalArgumentException("Path cannot be null");
        }
        if (!Files.exists(path)) {
            throw new FileStorageException(
                "Feature file not found: " + path,
                "FILE_NOT_FOUND",
                path.toString()
            );
        }

        // 注意：目前只是簡單實現，返回 null
        // 實際應該要解析 Gherkin 語法，這需要 Gherkin parser
        // TODO: 實作 Gherkin parser 或整合現有的 parser library
        throw new UnsupportedOperationException(
            "Reading and parsing .feature files is not yet implemented. " +
            "This requires a Gherkin parser integration."
        );
    }

    @Override
    public boolean fileExists(String path) {
        if (path == null || path.isBlank()) {
            return false;
        }
        try {
            return Files.exists(resolvePath(path));
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public boolean directoryExists(String path) {
        if (path == null || path.isBlank()) {
            return false;
        }
        try {
            Path p = resolvePath(path);
            return Files.exists(p) && Files.isDirectory(p);
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public boolean createDirectories(String path) {
        if (path == null || path.isBlank()) {
            throw new IllegalArgumentException("Path cannot be null or empty");
        }
        try {
            Path p = resolvePath(path);
            if (Files.exists(p)) {
                return true;
            }
            Files.createDirectories(p);
            return true;
        } catch (IOException e) {
            throw new FileStorageException(
                "Failed to create directories: " + path,
                "IO_ERROR",
                path,
                e
            );
        }
    }

    @Override
    public boolean deleteFile(String path) {
        if (path == null || path.isBlank()) {
            throw new IllegalArgumentException("Path cannot be null or empty");
        }
        try {
            Path p = resolvePath(path);
            if (!Files.exists(p)) {
                return false;
            }
            Files.delete(p);
            return true;
        } catch (IOException e) {
            throw new FileStorageException(
                "Failed to delete file: " + path,
                "IO_ERROR",
                path,
                e
            );
        }
    }

    @Override
    public String generateFileName(String featureTitle) {
        if (featureTitle == null || featureTitle.isBlank()) {
            return "feature-" + System.currentTimeMillis() + ".feature";
        }

        // 將標題轉換為合法的檔案名稱
        String filename = featureTitle
            .toLowerCase()
            .replaceAll("\\s+", "-")                    // 空白轉為連字號
            .replaceAll("[^a-zA-Z0-9\\u4e00-\\u9fa5-]", "")  // 移除非法字元
            .replaceAll("-+", "-")                      // 多個連字號合併為一個
            .replaceAll("^-|-$", "");                   // 移除開頭和結尾的連字號

        // 如果處理後為空，使用時間戳
        if (filename.isBlank()) {
            filename = "feature-" + System.currentTimeMillis();
        }

        // 限制長度
        if (filename.length() > 200) {
            filename = filename.substring(0, 200);
        }

        return filename + ".feature";
    }

    @Override
    public List<Path> listFeatureFiles(String directoryPath) {
        if (directoryPath == null || directoryPath.isBlank()) {
            throw new IllegalArgumentException("Directory path cannot be null or empty");
        }

        Path directory = resolvePath(directoryPath);
        
        if (!Files.exists(directory)) {
            throw new FileStorageException(
                "Directory not found: " + directoryPath,
                "FILE_NOT_FOUND",
                directoryPath
            );
        }

        if (!Files.isDirectory(directory)) {
            throw new FileStorageException(
                "Path is not a directory: " + directoryPath,
                "IO_ERROR",
                directoryPath
            );
        }

        try (Stream<Path> paths = Files.walk(directory)) {
            return paths
                .filter(Files::isRegularFile)
                .filter(p -> p.toString().endsWith(".feature"))
                .toList();
        } catch (IOException e) {
            throw new FileStorageException(
                "Failed to list feature files: " + directoryPath,
                "IO_ERROR",
                directoryPath,
                e
            );
        }
    }

    @Override
    public boolean isValidPath(String path) {
        if (path == null || path.isBlank()) {
            return false;
        }
        try {
            Paths.get(path);
            return true;
        } catch (InvalidPathException e) {
            return false;
        }
    }

    @Override
    public long getFileSize(String path) {
        if (path == null || path.isBlank()) {
            throw new IllegalArgumentException("Path cannot be null or empty");
        }

        Path p = resolvePath(path);
        
        if (!Files.exists(p)) {
            throw new FileStorageException(
                "File not found: " + path,
                "FILE_NOT_FOUND",
                path
            );
        }

        try {
            return Files.size(p);
        } catch (IOException e) {
            throw new FileStorageException(
                "Failed to get file size: " + path,
                "IO_ERROR",
                path,
                e
            );
        }
    }

    /**
     * 解析路徑
     * 
     * 將相對路徑轉換為基於 basePath 的絕對路徑。
     * 如果輸入是絕對路徑，直接使用。
     * 
     * @param path 路徑字串
     * @return Path 物件
     */
    private Path resolvePath(String path) {
        Path p = Paths.get(path);
        if (p.isAbsolute()) {
            return p;
        }
        return Paths.get(basePath).resolve(p);
    }
}
