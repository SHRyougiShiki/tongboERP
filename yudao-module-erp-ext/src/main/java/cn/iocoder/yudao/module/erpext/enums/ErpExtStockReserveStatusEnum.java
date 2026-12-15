package cn.iocoder.yudao.module.erpext.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 库存占用/预留记录的状态
 */
@Getter
@AllArgsConstructor
public enum ErpExtStockReserveStatusEnum {

    /** 有效占用（计入可用量扣减） */
    ACTIVE(1, "有效"),
    /** 已释放（订单关闭/取消，不再占用） */
    RELEASED(2, "已释放"),
    /** 已核销（出库/领料过账后消耗完） */
    CONSUMED(3, "已核销");

    private final Integer status;
    private final String name;

}
