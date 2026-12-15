package cn.iocoder.yudao.module.erpext.service.finance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtAgingRespVO;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtArBillManualReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtArBillPageReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.finance.ErpExtArBillDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.finance.ErpExtInvoiceDO;

import java.time.LocalDate;

/**
 * 应收单 Service（FR-FI-01 / BR-16）
 */
public interface ErpExtArBillService {

    /** 由已审核销售出库生成应收单（幂等：已存在有效应收单则返回原单） */
    Long generateFromSaleOut(Long saleOutId);

    /** 由已审核销售退货生成红字应收单（幂等） */
    Long generateFromSaleReturn(Long saleReturnId);

    /** 手工调整应收单 */
    Long manualCreate(ErpExtArBillManualReqVO reqVO);

    ErpExtArBillDO getBill(Long id);

    PageResult<ErpExtArBillDO> getBillPage(ErpExtArBillPageReqVO reqVO);

    /** 应收账龄分析（按客户分组，30/60/90/180 天分桶） */
    ErpExtAgingRespVO getAging(LocalDate asOfDate, Long customerId);

    /** 确保销售出库已有有效应收单（不存在则创建，幂等） */
    ErpExtArBillDO ensureBillForSaleOut(Long saleOutId);

    /** 确保销售退货已有有效红字应收单（不存在则创建，幂等） */
    ErpExtArBillDO ensureBillForSaleReturn(Long saleReturnId);

    /** 按销项发票生成应收单（"按开票确认收入"模式；幂等） */
    ErpExtArBillDO createBillForInvoice(ErpExtInvoiceDO invoice);

    /** 查询来源单据对应的有效应收单（已作废除外） */
    ErpExtArBillDO getActiveBillBySource(Integer sourceType, Long sourceId);

    /** 销售出库审核通过后按收入确认时点参数决定是否生成应收单（OUT 模式生成，INVOICE 模式跳过） */
    void createBillOnSaleOutApproved(Long saleOutId);

    /** 销售出库反审核前处理应收单：有已登记发票或已核销则拒绝，否则作废未核销应收单 */
    void handleSaleOutUnapprove(Long saleOutId);

}
