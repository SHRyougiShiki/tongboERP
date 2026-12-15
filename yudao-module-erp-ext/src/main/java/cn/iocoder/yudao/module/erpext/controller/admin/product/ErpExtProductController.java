package cn.iocoder.yudao.module.erpext.controller.admin.product;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.erpext.controller.admin.product.vo.ErpExtProductRespVO;
import cn.iocoder.yudao.module.erpext.controller.admin.product.vo.ErpExtProductSaveReqVO;
import cn.iocoder.yudao.module.erpext.service.product.ErpExtProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - ERP 扩展 - 物料扩展")
@RestController
@RequestMapping("/erp-ext/product-ext")
@Validated
public class ErpExtProductController {

    @Resource
    private ErpExtProductService productExtService;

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

}
