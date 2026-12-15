package cn.iocoder.yudao.module.erpext.service.sale;

import cn.iocoder.yudao.module.erpext.controller.admin.sale.vo.ErpExtSaleOrderExtRespVO;
import cn.iocoder.yudao.module.erpext.controller.admin.sale.vo.ErpExtSaleOrderExtSaveReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.sale.vo.ErpExtSaleOrderTrackingRespVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.sale.ErpExtSaleOrderExtDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.sale.ErpExtSaleOrderItemExtDO;

import java.util.List;

/**
 * 销售订单扩展 Service（FR-SD-01/03/06/09）
 *
 * <p>负责订单扩展字段（要求交期、项目号、ETO、关联 BOM、行承诺交期/仓库）维护、
 * 执行跟踪、关闭（未执行部分不再执行）与取消（未执行前作废），以及关闭/取消时释放库存占用。
 */
public interface ErpExtSaleOrderExtService {

    /** 订单头扩展（可能为 null） */
    ErpExtSaleOrderExtDO getOrderExt(Long orderId);

    /** 订单项扩展列表 */
    List<ErpExtSaleOrderItemExtDO> getItemExtList(Long orderId);

    /** 订单扩展业务状态：0 正常 1 已关闭 2 已取消（无扩展记录按正常） */
    Integer getBizStatus(Long orderId);

    /** 查询订单扩展（头 + 行），无扩展记录时返回默认值对象 */
    ErpExtSaleOrderExtRespVO getSaleOrderExt(Long orderId);

    /** 保存订单扩展（整单覆盖：未传的订单项扩展会被清除） */
    void saveSaleOrderExt(ErpExtSaleOrderExtSaveReqVO reqVO);

    /** 关闭销售订单（仅已审核且正常状态）：未执行部分不再执行，释放有效占用 */
    void closeSaleOrder(Long orderId, Long operatorId, String reason);

    /** 取消销售订单（正常状态且尚无出库/退货）：作废并释放有效占用，不可恢复 */
    void cancelSaleOrder(Long orderId, Long operatorId, String reason);

    /** 订单执行跟踪：逐行已发/未发/退货/占用/交期/逾期天数 */
    ErpExtSaleOrderTrackingRespVO getTracking(Long orderId);

}
