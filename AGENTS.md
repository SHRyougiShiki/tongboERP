# AGENTS.md — 小型制造企业 ERP（基于 ruoyi-vue-pro）

本文件面向所有参与本仓库开发的 AI 编程代理与开发者。开始任何改动前先读完本文件，再读 `../docs/erp-system-prd.md`（需求基线 v1.1）。

## 1. 项目是什么

- 公司：50 人以下制造企业，MTO/MTS/ETO 并存 + 成品委外 + 工序委外。
- 目标：进销存 + 生产 + 委外 + 简化质检 + 业财一体化（应收应付、成本核算、凭证、总账、报表），PC 端，云服务器私有部署。
- 代码基线：`YunaiV/ruoyi-vue-pro` 的 `master-jdk17` 分支（JDK 17+ / Spring Boot 3.5，MIT）。
- 当前分支：`erp/main`；`upstream` 指向原作者仓库（只读参考，不要 push）。
- 需求文档：`../docs/erp-system-prd.md`（§7 功能 FR-*、§8 业务规则 BR-*、§10 ADR、§16 确认结论）。
- M0 评估报告：`../docs/m0-assessment.md`。

## 2. 不可违反的规则（来自 PRD 的 ADR / NFR）

1. **ADR-01 单一库存账本**：库存余额与流水只能用 `yudao-module-erp` 的 `ErpStockService` / `ErpStockRecordService`（`erp_stock` / `erp_stock_record`）写入。
   - 禁止调用或新增任何写入 `mes.wm` 库存（`mes_wm_*`）的业务；`yudao-module-mes` 只复用 `md / pro / qc` 的只读参考与主数据。
   - 禁止在自定义代码里直接 `update erp_stock`，必须走既有 Service（它带原子扣减与负库存保护）。
2. **ADR-02 不改框架与参考模块源码**：所有自定义代码只写在 `yudao-module-erp-ext`（包 `cn.iocoder.yudao.module.erpext`）。
   - 不修改 `yudao-framework/**`、`yudao-module-{system,infra,bpm,erp,mes,fms}/**`。
   - 确需绕过参考模块缺陷时：在 ext 里写包装 Service，并把问题与绕法记到 `../docs/upstream-patches.md`。
   - 自定义表统一前缀 `erp_ext_`；不与参考模块表做外键，仅逻辑关联。
3. **ADR-03 业财同源**：业务单据（已审核/已过账）是唯一事实来源；凭证只能由「业务事件 + 凭证模板」或手工凭证产生。
4. **ADR-04 单租户/单组织/单账套/人民币**：不要引入多租户、多币种、多账套的分支逻辑。
5. **ADR-05 AI 协作**：核心业务规则先写测试再写实现；AI 生成的代码必须能通过编译与测试才可提交。
6. **数字与金额**（PRD BR-04）：单价 4 位小数、数量 4 位小数、金额 2 位小数；用 `BigDecimal`，禁止 `double/float` 做金额计算。行金额 = `round(数量 × 含税单价, 2)`。
7. **成本与计价**（BR-12～BR-15）：存货全月一次加权平均；工单归集 料+工+费+委外；月结前出库成本为「待核算」。
8. **单据不可篡改**（BR-01/02/19）：过账后不删除、不改数量，只能红冲/退货/退料；库存流水、已记账凭证、审计日志只增不删。
9. **自批禁止**（BR-05）：提交人不能审批本人提交的单据。

## 3. 模块边界

| 模块 | 角色 | 我们怎么用 |
|---|---|---|
| `yudao-module-system` / `infra` / `bpm` | 底座：用户、权限、字典、文件、日志、定时任务、Flowable 审批 | 直接复用，不改 |
| `yudao-module-erp` | 进销存基线：产品/客户/供应商/仓库、销售、采购、库存、收付款单 | 直接复用其 Service；缺口在 ext 补 |
| `yudao-module-mes` | 制造：md（物料/BOM/工作站）、pro（工单/工艺/报工）、qc（质检）、wm（不启用） | md/pro/qc 作为复用与参考；**wm 一律不调用** |
| `yudao-module-fms` | 财务基础：科目、凭证、账簿、结账、三大报表 | 复用；凭证自动生成在 ext 做 |
| `yudao-module-erp-ext` | **本项目全部自定义业务代码** | 新表 `erp_ext_*`、新 Service、新 Controller |

未启用的模块（`wms`、`crm`、`mall`、`pay`、`hrm`、`oa`、`pms`、`im`、`iot`、`member`、`mp`、`report`、`ai1-springai`）不要引入依赖，不要使用其中任何类。

## 4. 代码约定（ext 模块内）

```
cn.iocoder.yudao.module.erpext
├── controller/admin/<域>/        # 仅 admin 端；类名 ErpExtXxxController；返回 CommonResult
│   └── vo/                       # XxxSaveReqVO / XxxPageReqVO / XxxRespVO
├── service/<域>/                 # 接口 + 实现类 XxxServiceImpl
├── dal/dataobject/<域>/          # ErpExtXxxDO，表名 @TableName("erp_ext_xxx")
├── dal/mysql/<域>/               # ErpExtXxxMapper（继承 BaseMapperX）
├── enums/                        # 枚举与错误码定义
└── convert/ or 使用 BeanUtils     # 对象转换
```

- 权限注解：Controller 方法一律 `@PreAuthorize("@ss.hasPermission('erp-ext:xxx:query')")` 等；权限标识以 `erp-ext:` 开头。
- 审计字段：DO 继承 `BaseDO`（creator/create_time/updater/update_time/deleted/tenant_id）；主键用 `Long`。
- 异常：抛 `cn.iocoder.yudao.framework.common.exception.ServiceException`，错误码统一在 ext 的 `ErrorCodeConstants` 定义（使用 `1-070-000-000` 段，与现有模块 1-001/002/009/030/040/052/060 不冲突）。
- 事务：写业务方法加 `@Transactional(rollbackFor = Exception.class)`；库存变更必须与来源单据状态变更在同一事务。
- 查询：分页用 `PageResult` + `PageParam`；Mapper 继承 `BaseMapperX`。
- 不要新增 lombok/MapStruct 之外的代码生成工具；不要引入新的第三方依赖到 ext，除非在 PRD 评审中确认。
- 注释使用中文，说明「为什么」而不是复述代码。

## 5. 构建与运行

```bash
# 在仓库根目录（Git Bash）
source ../scripts/env.sh                      # 导出便携版 JDK21 / Maven / Node
mvn -Dmaven.repo.local="$ERP_M2_REPO" -DskipTests package   # 首次构建较慢（下载依赖）
mvn -Dmaven.repo.local="$ERP_M2_REPO" -DskipTests -pl yudao-server -am package  # 只打 server 及其依赖
java -jar yudao-server/target/yudao-server.jar              # 需要本地 MySQL + Redis 可用
```

- 运行配置：`yudao-server/src/main/resources/application-local.yaml`（MySQL `127.0.0.1:3306/ruoyi-vue-pro` 用户 `root`/`123456`，Redis `127.0.0.1:6379` 无密码）。
- 本地数据库状态见 `../docs/m0-assessment.md` §2；在 MySQL/Redis 就绪前，不要假设应用能启动。
- 不提交：`target/`、`.idea/`、本地日志、任何真实密码或密钥。生产/测试配置里的密码必须走环境变量或部署时替换。

## 6. 数据库变更

- 所有 DDL/DML 以版本化 SQL 文件放在 `sql/mysql/`，命名 `YYYYMMDD-<说明>.sql`；不手工改库。
- 参考模块（erp/mes/fms/bpm）业务表的生产 DDL 不在上游仓库根 SQL 中，由我们在 M1 产出（见 `../docs/m0-assessment.md` §4.6）。
- 修改参考模块表结构是不允许的；需要新字段就新建 `erp_ext_*` 扩展表（一对一/一对多关联原表 ID）。

## 7. 测试要求

- 每个新 Service 至少覆盖：正常路径、参数校验失败、业务规则拒绝（如负库存、超领、已过账不可改）。
- 测试基类参考参考模块的测试写法（`BaseDbUnitTest` / `BaseMockitoUnitTest`），测试类放 `src/test/java/...`。
- 改库存/成本/凭证/月结相关代码必须附测试；改不动测试就先与需求方确认规则。

## 8. 提交与文档

- 提交信息：`feat(erp-ext): ...` / `fix(erp-ext): ...` / `docs: ...`，首行不超过 72 字符。
- 每个里程碑的评估/设计文档放 `../docs/`（如 `m0-assessment.md`、`m1-design.md`）。
- 交付给需求方的用户可见文字用中文。
