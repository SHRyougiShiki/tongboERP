# CLAUDE.md

@AGENTS.md

## Claude Code 专用提示

- 需求基线在 `../docs/erp-system-prd.md`（v1.1）；开工前先看对应 FR-* / BR-* 条款。
- 当前阶段：M0（选型验证与方案定稿）。M0 期间只做工程骨架、评估与文档，不写业务功能代码。
- 自定义代码只写 `yudao-module-erp-ext`；不要改 `yudao-framework` 和参考模块源码。
- 构建用 `source ../scripts/env.sh` 导出便携工具链，Maven 本地仓库用 `$ERP_M2_REPO`。
- 本机没有全局 JDK/Maven/Node；不要直接运行 `mvn`/`java`/`node`，除非已 source 上面的脚本。
- 本机 Docker Desktop 目前无法启动（无 WSL2）；MySQL/Redis 本地环境尚待解决，详见 `../docs/m0-assessment.md` §2。
