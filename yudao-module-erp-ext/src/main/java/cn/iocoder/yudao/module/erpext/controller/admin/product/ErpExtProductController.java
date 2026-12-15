package cn.iocoder.yudao.module.erpext.controller.admin.product;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.erpext.controller.admin.common.vo.ErpExtImportRespVO;
import cn.iocoder.yudao.module.erpext.controller.admin.product.vo.ErpExtProductImportExcelVO;
import cn.iocoder.yudao.module.erpext.controller.admin.product.vo.ErpExtProductRespVO;
import cn.iocoder.yudao.module.erpext.controller.admin.product.vo.ErpExtProductSaveReqVO;
import cn.iocoder.yudao.module.erpext.service.product.ErpExtProductImportService;
import cn.iocoder.yudao.module.erpext.service.product.ErpExtProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.module.erpext.service.common.ErpExtImportUtils.MAX_IMPORT_ROWS;

@Tag(name = "管理后台 - ERP 扩展 - 物料扩展")
@RestController
@RequestMapping("/erp-ext/product-ext")
@Validated
public class ErpExtProductController {

    @Resource
    private ErpExtProductService productExtService;

    @Resource
    private ErpExtProductImportService productImportService;

    @PostMapping("/save")
    @Operation(summary = "保存物料扩展（按 productId 新增或更新）")
    @PreAuthorize("@ss.hasPermission('erp-ext:product-ext:save')")
    public CommonResult<Boolean> saveProductExt(@Valid @RequestBody ErpExtProductSaveReqVO reqVO) {
        productExtService.saveProductExt(reqVO);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得物料扩展（不存在时返回默认值）")
    @Parameter(name = "productId", description = "物料编号（erp_product.id）", required = true, example = "1001")
    @PreAuthorize("@ss.hasPermission('erp-ext:product-ext:query')")
    public CommonResult<ErpExtProductRespVO> getProductExt(@RequestParam("productId") Long productId) {
        return success(BeanUtils.toBean(productExtService.getProductExtOrDefault(productId), ErpExtProductRespVO.class));
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除物料扩展")
    @Parameter(name = "productId", description = "物料编号（erp_product.id）", required = true, example = "1001")
    @PreAuthorize("@ss.hasPermission('erp-ext:product-ext:delete')")
    public CommonResult<Boolean> deleteProductExt(@RequestParam("productId") Long productId) {
        productExtService.deleteProductExt(productId);
        return success(true);
    }

    @GetMapping("/get-import-template")
    @Operation(summary = "获得物料扩展导入模板")
    @PreAuthorize("@ss.hasPermission('erp-ext:product-ext:import')")
    public void importTemplate(HttpServletResponse response) throws IOException {
        List<ErpExtProductImportExcelVO> list = Arrays.asList(
                ErpExtProductImportExcelVO.builder().barCode("SP001").materialType("采购")
                        .defaultWarehouseName("原材料仓").taxRate("13").safetyStock("10").maxStock("1000")
                        .minPurchaseQty("5").leadTimeDays("7").batchFlag("是").shelfLifeDays("365")
                        .inspectionRequired("否").remark("示例数据").build(),
                ErpExtProductImportExcelVO.builder().barCode("SP002").materialType("自制")
                        .taxRate("13").batchFlag("否").inspectionRequired("是").build());
        ExcelUtils.write(response, "物料扩展导入模板.xls", "数据", ErpExtProductImportExcelVO.class, list);
    }

    @PostMapping("/import")
    @Operation(summary = "导入物料扩展")
    @Parameters({
            @Parameter(name = "file", description = "Excel 文件", required = true),
            @Parameter(name = "updateSupport", description = "是否支持更新已存在的扩展信息，默认为 false", example = "true")
    })
    @PreAuthorize("@ss.hasPermission('erp-ext:product-ext:import')")
    public CommonResult<ErpExtImportRespVO> importExcel(@RequestParam("file") MultipartFile file,
                                                        @RequestParam(value = "updateSupport", required = false,
                                                                defaultValue = "false") Boolean updateSupport) throws Exception {
        List<ErpExtProductImportExcelVO> list = ExcelUtils.read(file, ErpExtProductImportExcelVO.class,
                MAX_IMPORT_ROWS + 1);
        return success(productImportService.importProductExt(list, updateSupport));
    }

}
