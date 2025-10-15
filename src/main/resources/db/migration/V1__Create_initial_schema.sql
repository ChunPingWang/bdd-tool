-- Flyway Migration V1: Create Initial Schema
-- 
-- 創建 BDD Tool 的初始資料表結構
-- 支援 H2 和 PostgreSQL 資料庫
-- 
-- 表結構：
-- 1. features - Feature 主表
-- 2. scenarios - Scenario 表
-- 3. backgrounds - Background 表
-- 4. steps - Step 表
--
-- 關聯關係：
-- - features 1:N scenarios
-- - features 1:1 backgrounds
-- - scenarios 1:N steps
-- - backgrounds 1:N steps

-- ============================================
-- Table: features
-- Description: 儲存 Gherkin Feature 資訊
-- ============================================
CREATE TABLE features (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    -- 索引
    CONSTRAINT uk_features_title UNIQUE (title)
);

-- 建立索引以提升查詢效能
CREATE INDEX idx_features_created_at ON features(created_at);
CREATE INDEX idx_features_updated_at ON features(updated_at);
CREATE INDEX idx_features_title ON features(title);

-- ============================================
-- Table: backgrounds
-- Description: 儲存 Background 資訊
-- ============================================
CREATE TABLE backgrounds (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    feature_id BIGINT NOT NULL,
    
    -- 外鍵約束
    CONSTRAINT fk_backgrounds_feature FOREIGN KEY (feature_id) 
        REFERENCES features(id) ON DELETE CASCADE,
    
    -- 唯一約束：一個 Feature 只能有一個 Background
    CONSTRAINT uk_backgrounds_feature UNIQUE (feature_id)
);

-- ============================================
-- Table: scenarios
-- Description: 儲存 Scenario 資訊
-- ============================================
CREATE TABLE scenarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    feature_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    type VARCHAR(20) NOT NULL,  -- POSITIVE, NEGATIVE
    selected BOOLEAN NOT NULL DEFAULT FALSE,
    
    -- 外鍵約束
    CONSTRAINT fk_scenarios_feature FOREIGN KEY (feature_id) 
        REFERENCES features(id) ON DELETE CASCADE,
    
    -- 檢查約束：type 只能是 POSITIVE 或 NEGATIVE
    CONSTRAINT chk_scenarios_type CHECK (type IN ('POSITIVE', 'NEGATIVE'))
);

-- 建立索引
CREATE INDEX idx_scenarios_feature_id ON scenarios(feature_id);
CREATE INDEX idx_scenarios_type ON scenarios(type);
CREATE INDEX idx_scenarios_selected ON scenarios(selected);

-- ============================================
-- Table: steps
-- Description: 儲存 Step 資訊
-- ============================================
CREATE TABLE steps (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    scenario_id BIGINT,
    background_id BIGINT,
    type VARCHAR(10) NOT NULL,  -- GIVEN, WHEN, THEN, AND, BUT
    description TEXT NOT NULL,
    step_order INT NOT NULL,
    
    -- 外鍵約束
    CONSTRAINT fk_steps_scenario FOREIGN KEY (scenario_id) 
        REFERENCES scenarios(id) ON DELETE CASCADE,
    CONSTRAINT fk_steps_background FOREIGN KEY (background_id) 
        REFERENCES backgrounds(id) ON DELETE CASCADE,
    
    -- 檢查約束：必須屬於 Scenario 或 Background 之一（但不能同時屬於兩者）
    CONSTRAINT chk_steps_ownership CHECK (
        (scenario_id IS NOT NULL AND background_id IS NULL) OR
        (scenario_id IS NULL AND background_id IS NOT NULL)
    ),
    
    -- 檢查約束：type 必須是有效的步驟類型
    CONSTRAINT chk_steps_type CHECK (type IN ('GIVEN', 'WHEN', 'THEN', 'AND', 'BUT'))
);

-- 建立索引
CREATE INDEX idx_steps_scenario_id ON steps(scenario_id);
CREATE INDEX idx_steps_background_id ON steps(background_id);
CREATE INDEX idx_steps_type ON steps(type);
CREATE INDEX idx_steps_order ON steps(step_order);

-- ============================================
-- Comments (適用於 PostgreSQL)
-- H2 不支援 COMMENT，但不影響功能
-- ============================================
-- COMMENT ON TABLE features IS 'Gherkin Feature 主表';
-- COMMENT ON TABLE backgrounds IS 'Gherkin Background 表';
-- COMMENT ON TABLE scenarios IS 'Gherkin Scenario 表';
-- COMMENT ON TABLE steps IS 'Gherkin Step 表';

-- COMMENT ON COLUMN features.id IS '主鍵 ID';
-- COMMENT ON COLUMN features.title IS 'Feature 標題';
-- COMMENT ON COLUMN features.description IS 'Feature 描述';
-- COMMENT ON COLUMN features.created_at IS '創建時間';
-- COMMENT ON COLUMN features.updated_at IS '更新時間';

-- COMMENT ON COLUMN scenarios.type IS 'Scenario 類型：POSITIVE（正向）或 NEGATIVE（反向）';
-- COMMENT ON COLUMN scenarios.selected IS '是否被選中';

-- COMMENT ON COLUMN steps.type IS '步驟類型：GIVEN, WHEN, THEN, AND, BUT';
-- COMMENT ON COLUMN steps.step_order IS '步驟順序（用於排序）';

-- ============================================
-- Sample Data (可選，用於開發測試)
-- ============================================
-- INSERT INTO features (title, description, created_at, updated_at) VALUES
-- ('使用者登入功能', '測試使用者登入的各種場景', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- ============================================
-- Migration Notes
-- ============================================
-- 1. 使用 AUTO_INCREMENT（H2, MySQL）或 SERIAL（PostgreSQL）
-- 2. 使用 TEXT 類型儲存長文本
-- 3. 使用 TIMESTAMP 類型儲存時間
-- 4. 所有外鍵都設定 ON DELETE CASCADE 以確保資料一致性
-- 5. 建立適當的索引以提升查詢效能
-- 6. 使用約束確保資料完整性

-- ============================================
-- Rollback (如需要可手動執行)
-- ============================================
-- DROP TABLE IF EXISTS steps;
-- DROP TABLE IF EXISTS scenarios;
-- DROP TABLE IF EXISTS backgrounds;
-- DROP TABLE IF EXISTS features;
