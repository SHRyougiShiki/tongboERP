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

/**
 * 应收单 DO（FR-FI-01 / BR-16）
 *
 * <p>来源单据快照：销售出库（正）、销售退货（负/红字）、手工调整、销项发票（按开票确认收入模式）。
 * 已核销金额 settled_amount 与 total_amount 同向带符号，余额 = total_amount - settled_amount。
 */
@TableName("erp_ext_ar_bill")
@KeySequence("erp_ext_ar_bill_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpExtArBillDO extends BaseDO {

    @TableId
    private Long id;

    /** 应收单号 */
    private String billNo;

    /** 客户编号（erp_customer.id） */
    private Long customerId;

    /** 来源类型，见 {@link cn.iocoder.yudao.module.erpext.enums.ErpExtArBillSourceTypeEnum} */
    private Integer sourceType;

    /** 来源单据编号（手工调整为空） */
    private Long sourceId;

    /** 来源单号（冗余展示） */
    private String sourceNo;

    /** 业务日期（账龄起算日） */
    private LocalDate bizDate;

    /** 应收金额（带符号） */
    private BigDecimal totalAmount;

    /** 已核销金额（带符号） */
    private BigDecimal settledAmount;

    /** 状态，见 {@link cn.iocoder.yudao.module.erpext.enums.ErpExtBillStatusEnum} */
    private Integer status;

    /** 备注 */
    private String remark;

}
