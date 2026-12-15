package cn.iocoder.yudao.module.erpext.service.finance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtAgingRespVO;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtApBillManualReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtApBillPageReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.finance.ErpExtApBillDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.finance.ErpExtInvoiceDO;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 应付单 Service（FR-FI-02）
 */
public interface ErpExtApBillService {

    /** 由已审核采购入库生成应付单（暂估，幂等） */
    Long generateFromPurchaseIn(Long purchaseInId);

    /** 由已审核采购退货生成红字应付单（幂等） */
    Long generateFromPurchaseReturn(Long purchaseReturnId);

    /** 手工调整应付单 */
    Long manualCreate(ErpExtApBillManualReqVO reqVO);

    ErpExtApBillDO getBill(Long id);

    PageResult<ErpExtApBillDO> getBillPage(ErpExtApBillPageReqVO reqVO);

    /** 应付账龄分析（按供应商分组，30/60/90/180 天分桶） */
    ErpExtAgingRespVO getAging(LocalDate asOfDate, Long supplierId);

    /** 确保采购入库已有有效应付单（不存在则创建，幂等） */
    ErpExtApBillDO ensureBillForPurchaseIn(Long purchaseInId);

    /** 确保采购退货已有有效红字应付单（不存在则创建，幂等） */
    ErpExtApBillDO ensureBillForPurchaseReturn(Long purchaseReturnId);

    /**
     * 采购发票差异调整：按「发票价税合计 − 采购入库价税合计」生成调整应付单（差异为 0 或已生成则返回 null/原单）
     */
    ErpExtApBillDO createPurchaseInvoiceAdjustmentBill(ErpExtInvoiceDO invoice, BigDecimal purchaseInTotalPrice);

}
