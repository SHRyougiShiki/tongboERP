package cn.iocoder.yudao.module.erpext.dal.dataobject.sale;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 销售订单变更记录 DO（FR-SD-06）
 *
 * <p>每次变更保留版本号、变更原因与变更前后快照（订单头 + 明细 JSON）。
 */
@TableName("erp_ext_sale_order_change")
@KeySequence("erp_ext_sale_order_change_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpExtSaleOrderChangeDO extends BaseDO {

    @TableId
    private Long id;

    /** 销售订单编号 */
    private Long orderId;

    /** 变更版本号（同一订单从 1 递增） */
    private Integer versionNo;

    /** 变更原因 */
    private String changeReason;

    /** 变更前快照（JSON） */
    private String beforeSnapshot;

    /** 变更后快照（JSON） */
    private String afterSnapshot;

}
