package cn.iocoder.yudao.module.erpext.service.finance;

import cn.iocoder.yudao.module.erpext.controller.admin.finance.vo.ErpExtWriteoffApplyReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.finance.ErpExtWriteoffItemDO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 收付款核销 Service（FR-FI-01/02）
 */
public interface ErpExtWriteoffService {

    /** 手工核销：仅允许已审核的收/付款单对未结清应收/应付单核销，受单据余额与收付款单可核销金额双重限制 */
    Long applyManual(ErpExtWriteoffApplyReqVO reqVO);

    /** 自动核销（收/付款单审核时按明细行调用；不做收付款单状态与额度校验，由调用方保证） */
    Long applyAuto(Integer receiptType, Long receiptId, String receiptNo, Integer billType, Long billId,
                   BigDecimal amount, LocalDate writeoffDate, String remark);

    /** 冲销某张收/付款单的全部有效核销记录（反审核时调用），并回减对应单据已核销金额 */
    void reverseByReceipt(Integer receiptType, Long receiptId);

    /** 查询核销记录（条件均可空） */
    List<ErpExtWriteoffItemDO> getWriteoffList(Integer receiptType, Long receiptId, Integer billType, Long billId);

    /** 查询某张收/付款单的有效核销记录 */
    List<ErpExtWriteoffItemDO> getActiveListByReceipt(Integer receiptType, Long receiptId);

}
