package cn.iocoder.yudao.module.erpext.dal.dataobject.finance;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 收付款核销明细 DO（FR-FI-01/02）
 *
 * <p>一行表示某张收/付款单对某张应收/应付单的一次核销；收付款单反审核时把有效记录置为已冲销并回减单据已核销金额。
 */
@TableName("erp_ext_writeoff_item")
@KeySequence("erp_ext_writeoff_item_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpExtWriteoffItemDO extends BaseDO {

    @TableId
    private Long id;

    /** 收付款单类型，见 {@link cn.iocoder.yudao.module.erpext.enums.ErpExtWriteoffReceiptTypeEnum} */
    private Integer receiptType;

    /** 收付款单编号 */
    private Long receiptId;

    /** 收付款单号（冗余展示） */
    private String receiptNo;

    /** 应收/应付单类型，见 {@link cn.iocoder.yudao.module.erpext.enums.ErpExtWriteoffBillTypeEnum} */
    private Integer billType;

    /** 应收/应付单编号 */
    private Long billId;

    /** 应收/应付单号（冗余展示） */
    private String billNo;

    /** 核销金额（带符号） */
    private BigDecimal amount;

    /** 状态，见 {@link cn.iocoder.yudao.module.erpext.enums.ErpExtWriteoffStatusEnum} */
    private Integer status;

    /** 核销日期 */
    private LocalDate writeoffDate;

    /** 冲销时间 */
    private LocalDateTime reverseTime;

    /** 备注 */
    private String remark;

}
