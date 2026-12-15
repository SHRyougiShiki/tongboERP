package cn.iocoder.yudao.module.erpext.controller.admin.common.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * ERP 扩展 Excel 导入结果 VO
 *
 * <p>整个文件为一批：预校验存在任一错误时不写入任何数据（valid=false），
 * 通过校验后才在同一事务内写入（valid=true）。
 */
@Schema(description = "管理后台 - ERP 扩展 - Excel 导入结果")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ErpExtImportRespVO {

    @Schema(description = "是否全部通过预校验并已提交", requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean valid;

    @Schema(description = "数据行数（不含表头与空行）", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer totalRows;

    @Schema(description = "新建条数（失败时为 0）", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer createCount;

    @Schema(description = "更新条数（失败时为 0）", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer updateCount;

    @Schema(description = "逐行错误列表；valid=true 时为空", requiredMode = Schema.RequiredMode.REQUIRED)
    @Builder.Default
    private List<RowError> errors = new ArrayList<>();

    @Schema(description = "逐行错误")
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RowError {

        @Schema(description = "Excel 行号（表头为第 1 行，首条数据为第 2 行）", requiredMode = Schema.RequiredMode.REQUIRED)
        private Integer rowNo;

        @Schema(description = "行标识（如产品条码、产品条码/版本号）", requiredMode = Schema.RequiredMode.REQUIRED)
        private String key;

        @Schema(description = "错误原因", requiredMode = Schema.RequiredMode.REQUIRED)
        private String message;

    }

}
