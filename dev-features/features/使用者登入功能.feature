Feature: 使用者登入功能
  完整的登入流程測試

  Background:
    Given 系統已初始化完成

  Scenario: 成功請為以下情境生成 Gherkin 測試場... - 場景 1
    Given 系統已初始化完成
    Given 使用者已登入（Mock ID: 1）
    When 執行操作 1
    Then 操作成功完成
    Then 系統返回成功訊息

  Scenario: 成功請為以下情境生成 Gherkin 測試場... - 場景 2
    Given 系統已初始化完成
    Given 使用者已登入（Mock ID: 2）
    When 執行操作 2
    Then 操作成功完成
    Then 系統返回成功訊息

  Scenario: 成功請為以下情境生成 Gherkin 測試場... - 場景 3
    Given 系統已初始化完成
    Given 使用者已登入（Mock ID: 3）
    When 執行操作 3
    Then 操作成功完成
    Then 系統返回成功訊息

  Scenario: 成功請為以下情境生成 Gherkin 測試場... - 場景 4
    Given 系統已初始化完成
    Given 使用者已登入（Mock ID: 4）
    When 執行操作 4
    Then 操作成功完成
    Then 系統返回成功訊息

  Scenario: 請為以下情境生成 Gherkin 測試場...失敗 - 輸入無效
    Given 系統已初始化完成
    Given 使用者已登入（Mock ID: 99）
    When 執行操作 99
    Then 系統返回錯誤訊息
    Then 操作未被執行

