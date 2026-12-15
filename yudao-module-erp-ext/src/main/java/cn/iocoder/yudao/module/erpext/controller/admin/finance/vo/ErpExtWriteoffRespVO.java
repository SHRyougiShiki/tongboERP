package cn.iocoder.yudao.module.erpext.controller.admin.finance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - ERP 扩展 - 核销明细 Response VO")
@Data
public class ErpExtWriteoffRespVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "收付款单类型：1 收款单 2 付款单")
    private Integer receiptType;

    @Schema(description = "收付款单编号")
    private Long receiptId;

    @Schema(description = "收付款单号")
    private String receiptNo;

    @Schema(description = "应收/应付单类型：1 应收单 2 应付单")
    private Integer billType;

    @Schema(description = "应收/应付单编号")
    private Long billId;

    @Schema(description = "应收/应付单号")
    private String billNo;

    @Schema(description = "核销金额（带符号）")
    private BigDecimal amount;

    @Schema(description = "状态：1 有效 2 已冲销")
    private Integer status;

    @Schema(description = "核销日期")
    private LocalDate writeoffDate;

    @Schema(description = "冲销时间")
    private LocalDateTime reverseTime;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
