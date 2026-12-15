# CLAUDE.md

@AGENTS.md

## Claude Code 专用提示

- 需求基线在 `../docs/erp-system-prd.md`（v1.1）；开工前先看对应 FR-* / BR-* 条款。
- 当前阶段：M1（主数据扩展与库存可用量，后端 + 数据库；前端暂缓）。设计与交付记录见 `../docs/m1-design.md`，任务清单见 `../docs/handover.md`；M1 完成后下一步是 M2（进销存单据编排）。
- 自定义代码只写 `yudao-module-erp-ext`；不要改 `yudao-framework` 和参考模块源码（ADR-02；库存只能走 `ErpStockService`/`ErpStockRecordService`，ADR-01）。
- 构建用 `source ../scripts/env.sh` 导出便携工具链，Maven 本地仓库用 `$ERP_M2_REPO`。
- 本机没有全局 JDK/Maven/Node；不要直接运行 `mvn`/`java`/`node`，除非已 source 上面的脚本。
- 本地 MySQL/Redis 使用便携版（`C:/Claude/ERP-tools/`），用 `bash ../scripts/local-services.sh start|status|import` 管理；详见 `../docs/m0-assessment.md` §2 与 `../docs/handover.md` §6。
- 测试：`mvn -o -Dmaven.repo.local="$ERP_M2_REPO" -pl yudao-module-erp-ext -am test -Dtest='ErpExt*Test' -Dsurefire.failIfNoSpecifiedTests=false`（不加筛选会跑到上游模块的既有失败用例）。
