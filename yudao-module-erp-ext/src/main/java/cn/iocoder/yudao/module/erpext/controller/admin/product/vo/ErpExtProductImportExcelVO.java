package cn.iocoder.yudao.module.erpext.controller.admin.product.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.fesod.sheet.annotation.ExcelProperty;

/**
 * 物料扩展 Excel 导入行 VO（列统一按字符串读取，由 Service 解析与校验）
 *
 * <p>注意：本类不是接口入参，不需要 Jakarta 校验注解；所有校验在导入服务中完成并汇总为逐行错误。
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ErpExtProductImportExcelVO {

    @ExcelProperty("产品条码")
    private String barCode;

    @ExcelProperty("物料属性")
    private String materialType;

    @ExcelProperty("默认仓库名称")
    private String defaultWarehouseName;

    @ExcelProperty("默认税率(%)")
    private String taxRate;

    @ExcelProperty("安全库存下限")
    private String safetyStock;

    @ExcelProperty("库存上限")
    private String maxStock;

    @ExcelProperty("最低采购量")
    private String minPurchaseQty;

    @ExcelProperty("采购提前期(天)")
    private String leadTimeDays;

    @ExcelProperty("批次管理(是/否)")
    private String batchFlag;

    @ExcelProperty("效期天数")
    private String shelfLifeDays;

    @ExcelProperty("来料必检(是/否)")
    private String inspectionRequired;

    @ExcelProperty("备注")
    private String remark;

}
