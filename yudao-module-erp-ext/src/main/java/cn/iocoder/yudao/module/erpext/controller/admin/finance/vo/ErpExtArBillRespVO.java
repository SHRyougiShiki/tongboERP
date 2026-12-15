package cn.iocoder.yudao.module.erpext.controller.admin.finance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - ERP 扩展 - 应收单 Response VO")
@Data
public class ErpExtArBillRespVO {

    @Schema(description = "编号", example = "1")
    private Long id;

    @Schema(description = "应收单号", example = "AR20261215000001")
    private String billNo;

    @Schema(description = "客户编号", example = "1")
    private Long customerId;

    @Schema(description = "来源类型：1 销售出库 2 销售退货 3 手工调整 4 销项发票", example = "1")
    private Integer sourceType;

    @Schema(description = "来源单据编号", example = "100")
    private Long sourceId;

    @Schema(description = "来源单号", example = "XSCK20261215000001")
    private String sourceNo;

    @Schema(description = "业务日期")
    private LocalDate bizDate;

    @Schema(description = "应收金额（带符号）")
    private BigDecimal totalAmount;

    @Schema(description = "已核销金额（带符号）")
    private BigDecimal settledAmount;

    @Schema(description = "未核销余额 = totalAmount - settledAmount")
    private BigDecimal remainingAmount;

    @Schema(description = "状态：1 未核销 2 部分核销 3 已结清 4 已作废", example = "1")
    private Integer status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
