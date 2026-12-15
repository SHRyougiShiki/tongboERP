package cn.iocoder.yudao.module.erpext.controller.admin.bom.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.fesod.sheet.annotation.ExcelProperty;

/**
 * BOM Excel 导入行 VO（扁平多行：每行一条明细，按 产品条码+版本号 分组为一个 BOM）
 *
 * <p>注意：列统一按字符串读取，由 Service 解析与校验；表头字段（生效日期/失效日期/BOM备注）
 * 只需在组内首行填写，后续行留空或与首行一致。
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ErpExtBomImportExcelVO {

    @ExcelProperty("产品条码")
    private String barCode;

    @ExcelProperty("版本号")
    private String version;

    @ExcelProperty("生效日期")
    private String effectiveDate;

    @ExcelProperty("失效日期")
    private String expireDate;

    @ExcelProperty("BOM备注")
    private String bomRemark;

    @ExcelProperty("子件条码")
    private String componentBarCode;

    @ExcelProperty("单位用量")
    private String quantity;

    @ExcelProperty("损耗率(%)")
    private String lossRate;

    @ExcelProperty("供应类型")
    private String supplyType;

    @ExcelProperty("工序号")
    private String processNo;

    @ExcelProperty("明细备注")
    private String lineRemark;

}
