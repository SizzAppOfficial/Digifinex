---
name: project-volume-chart
description: 交易量條形圖功能的確認規格與架構決策
metadata:
  type: project
---

交易量條形圖新功能，計畫已凍結於 VOLUME_CHART_PLAN.md。

**確認規格（完整）：**
- 獨立頁面，從 HomeScreen「題目二」按鈕導航進入
- 無曲線，純 bar chart，無組別指示列、無手動切換按鈕、無統計列
- Bar 數量依資料決定（可變），圖表支援橫向滑動（HorizontalScroll + 單一 Canvas）
- 圖表高度固定 200dp，bar 寬 24dp 間距 6dp，頂部 4dp 圓角
- 雙色 bar：值 ≥ 平均 → teal #26A69A；值 < 平均 → 磚紅 #7B2D2D
- 每根 bar 底部顯示數值標籤（淺灰 12sp）
- 資料代表交易量（volume）
- 本地 JSON（assets/volume_data.json），10 組 × 10 個整數
- 每 5 秒自動切換下一組（ViewModel coroutine），animationTrigger 遞增通知動畫

**Why:** 使用者確認 2026-06-19。

**How to apply:** 實作時嚴格按照 VOLUME_CHART_PLAN.md，不要加曲線或其他 bar 規格以外的元素。
