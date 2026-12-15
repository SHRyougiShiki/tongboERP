package cn.iocoder.yudao.module.erpext.service.bom;

import cn.iocoder.yudao.module.erpext.controller.admin.bom.vo.ErpExtBomExpandReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.bom.vo.ErpExtBomExpandRespVO;

/**
 * BOM 多级展开 Service（PRD FR-MDM-07：多级树、累计用量）
 *
 * <p>展开规则：
 * <ul>
 *     <li>根节点 level=0；子件节点按 BOM 明细顺序展开</li>
 *     <li>净累计用量 netCumulativeQty = 父净累计 × 单位用量</li>
 *     <li>含损耗累计用量 cumulativeQty = 父含损耗累计 × 单位用量 × (1 + 损耗率/100)</li>
 *     <li>仅当供应类型为「自制」且该子件在参考日期存在有效 BOM 时继续展开；采购/委外或无有效 BOM 为叶子</li>
 * </ul>
 */
public interface ErpExtBomExpandService {

    ErpExtBomExpandRespVO expand(ErpExtBomExpandReqVO reqVO);

}
