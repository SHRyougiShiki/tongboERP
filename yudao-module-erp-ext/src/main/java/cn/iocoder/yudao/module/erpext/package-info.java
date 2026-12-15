/**
 * ERP 扩展模块（yudao-module-erp-ext）。
 *
 * <p>本包及其子包是本项目全部自定义业务代码的唯一落点，对应 PRD {@code docs/erp-system-prd.md} 中的 ADR-02：
 * <ul>
 *     <li>只做扩展：新增表（统一前缀 {@code erp_ext_}）、新增 Service、新增 Controller、编排既有 Service；</li>
 *     <li>不修改 {@code yudao-framework} 与参考模块（system / infra / bpm / erp / mes / fms）源码；</li>
 *     <li>确需修补参考模块时，先在本模块以包装 Service 的方式绕过，必要时记录到 {@code docs/upstream-patches.md}。</li>
 * </ul>
 *
 * <p>M0 阶段本模块只有骨架，不含业务代码。第一个业务落点见 M1：主数据扩展（物料属性 / 安全库存 / 默认仓库 / 税率）。
 */
package cn.iocoder.yudao.module.erpext;
