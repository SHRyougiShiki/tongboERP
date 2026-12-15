package cn.iocoder.yudao.module.erpext.controller.admin.finance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Schema(description = "管理后台 - ERP 扩展 - 应收/应付账龄分析 Response VO")
@Data
public class ErpExtAgingRespVO {

    @Schema(description = "截止日期", example = "2026-12-15")
    private LocalDate asOfDate;

    @Schema(description = "按往来单位分组的账龄行")
    private List<Row> rows = new ArrayList<>();

    @Data
    public static class Row {

        @Schema(description = "客户编号（应收）或供应商编号（应付）")
        private Long partyId;

        @Schema(description = "往来单位名称")
        private String partyName;

        @Schema(description = "未结清单据数")
        private Long billCount;

        @Schema(description = "未结清余额合计（带符号）")
        private BigDecimal totalRemaining = BigDecimal.ZERO;

        @Schema(description = "1-30 天（含 0 天及未到期）")
        private BigDecimal within30 = BigDecimal.ZERO;

        @Schema(description = "31-60 天")
        private BigDecimal days31To60 = BigDecimal.ZERO;

        @Schema(description = "61-90 天")
        private BigDecimal days61To90 = BigDecimal.ZERO;

        @Schema(description = "91-180 天")
        private BigDecimal days91To180 = BigDecimal.ZERO;

        @Schema(description = "180 天以上")
        private BigDecimal over180 = BigDecimal.ZERO;

    }

}
