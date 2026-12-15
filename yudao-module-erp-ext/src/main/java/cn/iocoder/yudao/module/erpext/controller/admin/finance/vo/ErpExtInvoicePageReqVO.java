package cn.iocoder.yudao.module.erpext.controller.admin.finance.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Schema(description = "管理后台 - ERP 扩展 - 发票登记分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class ErpExtInvoicePageReqVO extends PageParam {

    @Schema(description = "发票号码（模糊）", example = "INV")
    private String invoiceNo;

    @Schema(description = "方向：1 销项 2 进项", example = "1")
    private Integer direction;

    @Schema(description = "往来单位编号", example = "1")
    private Long partyId;

    @Schema(description = "关联单据类型", example = "2")
    private Integer linkType;

    @Schema(description = "关联单据编号", example = "10")
    private Long linkId;

    @Schema(description = "开票日期起", example = "2026-12-01")
    private LocalDate invoiceDateStart;

    @Schema(description = "开票日期止", example = "2026-12-31")
    private LocalDate invoiceDateEnd;

}
