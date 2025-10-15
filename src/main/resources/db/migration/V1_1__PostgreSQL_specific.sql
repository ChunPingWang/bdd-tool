-- Flyway Migration V1 PostgreSQL Specific
--
-- PostgreSQL 特定的資料表結構
-- 使用 SERIAL 和 BIGSERIAL 替代 AUTO_INCREMENT
-- 包含 PostgreSQL 專屬的優化和功能
--
-- 注意：此檔案僅在 PostgreSQL 環境下使用
-- 開發環境使用 H2 時，使用 V1__Create_initial_schema.sql

-- ============================================
-- Table: features
-- ============================================
CREATE TABLE IF NOT EXISTS features (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT uk_features_title UNIQUE (title)
);

-- 索引
CREATE INDEX IF NOT EXISTS idx_features_created_at ON features(created_at);
CREATE INDEX IF NOT EXISTS idx_features_updated_at ON features(updated_at);
CREATE INDEX IF NOT EXISTS idx_features_title ON features(title);

-- Comments
COMMENT ON TABLE features IS 'Gherkin Feature 主表';
COMMENT ON COLUMN features.id IS '主鍵 ID';
COMMENT ON COLUMN features.title IS 'Feature 標題（唯一）';
COMMENT ON COLUMN features.description IS 'Feature 詳細描述';
COMMENT ON COLUMN features.created_at IS '創建時間';
COMMENT ON COLUMN features.updated_at IS '更新時間';

-- ============================================
-- Table: backgrounds
-- ============================================
CREATE TABLE IF NOT EXISTS backgrounds (
    id BIGSERIAL PRIMARY KEY,
    feature_id BIGINT NOT NULL,
    
    CONSTRAINT fk_backgrounds_feature FOREIGN KEY (feature_id) 
        REFERENCES features(id) ON DELETE CASCADE,
    CONSTRAINT uk_backgrounds_feature UNIQUE (feature_id)
);

-- Comments
COMMENT ON TABLE backgrounds IS 'Gherkin Background 表（Feature 的前置條件）';
COMMENT ON COLUMN backgrounds.id IS '主鍵 ID';
COMMENT ON COLUMN backgrounds.feature_id IS '關聯的 Feature ID';

-- ============================================
-- Table: scenarios
-- ============================================
CREATE TABLE IF NOT EXISTS scenarios (
    id BIGSERIAL PRIMARY KEY,
    feature_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    type VARCHAR(20) NOT NULL,
    selected BOOLEAN NOT NULL DEFAULT FALSE,
    
    CONSTRAINT fk_scenarios_feature FOREIGN KEY (feature_id) 
        REFERENCES features(id) ON DELETE CASCADE,
    CONSTRAINT chk_scenarios_type CHECK (type IN ('POSITIVE', 'NEGATIVE'))
);

-- 索引
CREATE INDEX IF NOT EXISTS idx_scenarios_feature_id ON scenarios(feature_id);
CREATE INDEX IF NOT EXISTS idx_scenarios_type ON scenarios(type);
CREATE INDEX IF NOT EXISTS idx_scenarios_selected ON scenarios(selected);

-- Comments
COMMENT ON TABLE scenarios IS 'Gherkin Scenario 表（測試場景）';
COMMENT ON COLUMN scenarios.id IS '主鍵 ID';
COMMENT ON COLUMN scenarios.feature_id IS '關聯的 Feature ID';
COMMENT ON COLUMN scenarios.title IS 'Scenario 標題';
COMMENT ON COLUMN scenarios.type IS 'Scenario 類型：POSITIVE（正向測試）或 NEGATIVE（反向測試）';
COMMENT ON COLUMN scenarios.selected IS '是否被使用者選中';

-- ============================================
-- Table: steps
-- ============================================
CREATE TABLE IF NOT EXISTS steps (
    id BIGSERIAL PRIMARY KEY,
    scenario_id BIGINT,
    background_id BIGINT,
    type VARCHAR(10) NOT NULL,
    description TEXT NOT NULL,
    step_order INT NOT NULL,
    
    CONSTRAINT fk_steps_scenario FOREIGN KEY (scenario_id) 
        REFERENCES scenarios(id) ON DELETE CASCADE,
    CONSTRAINT fk_steps_background FOREIGN KEY (background_id) 
        REFERENCES backgrounds(id) ON DELETE CASCADE,
    CONSTRAINT chk_steps_ownership CHECK (
        (scenario_id IS NOT NULL AND background_id IS NULL) OR
        (scenario_id IS NULL AND background_id IS NOT NULL)
    ),
    CONSTRAINT chk_steps_type CHECK (type IN ('GIVEN', 'WHEN', 'THEN', 'AND', 'BUT'))
);

-- 索引
CREATE INDEX IF NOT EXISTS idx_steps_scenario_id ON steps(scenario_id);
CREATE INDEX IF NOT EXISTS idx_steps_background_id ON steps(background_id);
CREATE INDEX IF NOT EXISTS idx_steps_type ON steps(type);
CREATE INDEX IF NOT EXISTS idx_steps_order ON steps(step_order);

-- 複合索引：提升查詢效能
CREATE INDEX IF NOT EXISTS idx_steps_scenario_order ON steps(scenario_id, step_order);
CREATE INDEX IF NOT EXISTS idx_steps_background_order ON steps(background_id, step_order);

-- Comments
COMMENT ON TABLE steps IS 'Gherkin Step 表（測試步驟）';
COMMENT ON COLUMN steps.id IS '主鍵 ID';
COMMENT ON COLUMN steps.scenario_id IS '關聯的 Scenario ID（與 background_id 二選一）';
COMMENT ON COLUMN steps.background_id IS '關聯的 Background ID（與 scenario_id 二選一）';
COMMENT ON COLUMN steps.type IS '步驟類型：GIVEN, WHEN, THEN, AND, BUT';
COMMENT ON COLUMN steps.description IS '步驟描述';
COMMENT ON COLUMN steps.step_order IS '步驟順序（用於排序）';

-- ============================================
-- PostgreSQL 特定優化
-- ============================================

-- 建立觸發器：自動更新 updated_at
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trigger_features_updated_at
    BEFORE UPDATE ON features
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- 建立視圖：Feature 統計資訊
CREATE OR REPLACE VIEW v_feature_statistics AS
SELECT 
    f.id AS feature_id,
    f.title AS feature_title,
    f.created_at,
    f.updated_at,
    COUNT(DISTINCT s.id) AS total_scenarios,
    COUNT(DISTINCT CASE WHEN s.type = 'POSITIVE' THEN s.id END) AS positive_scenarios,
    COUNT(DISTINCT CASE WHEN s.type = 'NEGATIVE' THEN s.id END) AS negative_scenarios,
    COUNT(DISTINCT CASE WHEN s.selected = TRUE THEN s.id END) AS selected_scenarios,
    COUNT(DISTINCT st.id) AS total_steps,
    CASE WHEN b.id IS NOT NULL THEN TRUE ELSE FALSE END AS has_background
FROM features f
LEFT JOIN scenarios s ON f.id = s.feature_id
LEFT JOIN steps st ON s.id = st.scenario_id
LEFT JOIN backgrounds b ON f.id = b.feature_id
GROUP BY f.id, f.title, f.created_at, f.updated_at, b.id;

COMMENT ON VIEW v_feature_statistics IS 'Feature 統計資訊視圖';

-- ============================================
-- 初始資料（可選）
-- ============================================
-- INSERT INTO features (title, description) VALUES
-- ('範例 Feature', '這是一個範例 Feature，用於測試');
