package cn.iocoder.yudao.module.erpext.service.sale;

import cn.iocoder.yudao.module.erpext.controller.admin.sale.vo.ErpExtSaleOrderChangeReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.sale.ErpExtSaleOrderChangeDO;

import java.util.List;

/**
 * 销售订单变更 Service（FR-SD-06）
 *
 * <p>变更保留版本号、变更原因与前后快照；已出库行不得删除/换产品，数量不得低于已出库净数量。
 * 已审核订单变更后仍为已审核，并按未发数量重算库存占用。
 */
public interface ErpExtSaleOrderChangeService {

    /**
     * 变更销售订单（头 + 明细全量）。
     *
     * @param reqVO      变更内容（含订单编号与变更原因）
     * @param operatorId 当前操作人
     */
    void changeSaleOrder(ErpExtSaleOrderChangeReqVO reqVO, Long operatorId);

    /** 查询订单变更记录（版本号倒序） */
    List<ErpExtSaleOrderChangeDO> getChangeList(Long orderId);

}
