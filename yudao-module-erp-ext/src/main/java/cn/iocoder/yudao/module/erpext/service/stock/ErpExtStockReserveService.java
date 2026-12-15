package cn.iocoder.yudao.module.erpext.service.stock;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erpext.controller.admin.stock.vo.ErpExtStockAvailableRespVO;
import cn.iocoder.yudao.module.erpext.controller.admin.stock.vo.ErpExtStockReservePageReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.stock.ErpExtStockReserveDO;

import java.math.BigDecimal;

/**
 * 库存占用/预留 Service（PRD BR-06 / FR-INV-01 / FR-INV-10）
 *
 * <p>可用量 = erp_stock 现存量 − 有效占用汇总（销售占用 + 生产预留 + 其他占用）。
 * 所有对 erp_stock 的读取都通过 {@link cn.iocoder.yudao.module.erp.service.stock.ErpStockService#getStock(Long, Long)}。
 */
public interface ErpExtStockReserveService {

    PageResult<ErpExtStockReserveDO> getReservePage(ErpExtStockReservePageReqVO pageReqVO);

    /**
     * 创建或累加占用（按 业务类型 + 单据行 + 仓库 归并）。
     *
     * @return 实际占用量 = min(请求数量, 当前可用量)；当前可用量 <= 0 时返回 0 且不落记录
     */
    BigDecimal reserve(Long productId, Long warehouseId, Integer bizType, Long bizId, Long bizItemId, String bizNo, BigDecimal count);

    /**
     * 按单据释放该单据下全部有效占用（幂等）。
     *
     * @return 本次释放的总数量
     */
    BigDecimal release(Integer bizType, Long bizId);

    /**
     * 核销占用（出库/领料过账时调用）：减少有效占用量，减到 0 置为已核销。
     *
     * @return 核销后的剩余占用量
     */
    BigDecimal consume(Integer bizType, Long bizItemId, Long warehouseId, BigDecimal count);

    /**
     * 尽力核销占用：实际核销量 = min(请求数量, 当前有效占用量)，无有效占用时返回 0 且不报错。
     *
     * <p>用于销售出库审核：销售订单占用可能因可用量不足只占了一部分，或出库仓库与占用仓库不同，
     * 核销不足不能阻断正常出库（现存量由上游库存账本的负库存保护兜底）。
     *
     * @return 实际核销数量
     */
    BigDecimal consumeUpTo(Integer bizType, Long bizItemId, Long warehouseId, BigDecimal count);

    /**
     * 有效占用数量汇总。
     *
     * @param bizType 业务类型；为空时汇总全部类型
     */
    BigDecimal getReservedCount(Long productId, Long warehouseId, Integer bizType);

    /** 某单据下全部有效占用记录（只读查询，供订单跟踪/报表使用） */
    java.util.List<ErpExtStockReserveDO> getActiveReserveList(Integer bizType, Long bizId);

    /**
     * 库存可用量明细：现存量、销售占用、生产预留、其他占用、可用量
     */
    ErpExtStockAvailableRespVO getAvailability(Long productId, Long warehouseId);

}
