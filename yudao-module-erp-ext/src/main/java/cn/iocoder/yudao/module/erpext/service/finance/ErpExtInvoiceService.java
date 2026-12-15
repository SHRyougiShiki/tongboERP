package cn.iocoder.yudao.module.erpext.service.finance;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtInvoicePageReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtInvoiceSaveReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.finance.ErpExtInvoiceDO;

/**
 * 发票登记 Service（FR-FI-03）
 */
public interface ErpExtInvoiceService {

    /** 登记发票（同方向发票号唯一）；按业务规则联动采购发票差异调整/按开票确认收入生成应收 */
    Long createInvoice(ErpExtInvoiceSaveReqVO reqVO);

    ErpExtInvoiceDO getInvoice(Long id);

    PageResult<ErpExtInvoiceDO> getInvoicePage(ErpExtInvoicePageReqVO reqVO);

}
