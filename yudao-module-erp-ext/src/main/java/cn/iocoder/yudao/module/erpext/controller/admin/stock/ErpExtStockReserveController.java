package cn.iocoder.yudao.module.erpext.controller.admin.stock;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.erpext.controller.admin.stock.vo.ErpExtStockAvailableRespVO;
import cn.iocoder.yudao.module.erpext.controller.admin.stock.vo.ErpExtStockReserveConsumeReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.stock.vo.ErpExtStockReservePageReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.stock.vo.ErpExtStockReserveReleaseReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.stock.vo.ErpExtStockReserveRespVO;
import cn.iocoder.yudao.module.erpext.controller.admin.stock.vo.ErpExtStockReserveSaveReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.stock.ErpExtStockReserveDO;
import cn.iocoder.yudao.module.erpext.service.stock.ErpExtStockReserveService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - ERP 扩展 - 库存占用/预留")
@RestController
@RequestMapping("/erp-ext/stock-reserve")
@Validated
public class ErpExtStockReserveController {

    @Resource
    private ErpExtStockReserveService stockReserveService;

    @GetMapping("/page")
    @Operation(summary = "获得库存占用/预留分页")
    @PreAuthorize("@ss.hasPermission('erp-ext:stock-reserve:query')")
    public CommonResult<PageResult<ErpExtStockReserveRespVO>> getReservePage(@Valid ErpExtStockReservePageReqVO pageReqVO) {
        PageResult<ErpExtStockReserveDO> pageResult = stockReserveService.getReservePage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ErpExtStockReserveRespVO.class));
    }

    @GetMapping("/available")
    @Operation(summary = "获得库存可用量（现存量、占用、预留、可用量）")
    @Parameter(name = "productId", description = "物料编号", required = true, example = "1001")
    @Parameter(name = "warehouseId", description = "仓库编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('erp-ext:stock-reserve:query')")
    public CommonResult<ErpExtStockAvailableRespVO> getAvailable(@RequestParam("productId") Long productId,
                                                                 @RequestParam("warehouseId") Long warehouseId) {
        return success(stockReserveService.getAvailability(productId, warehouseId));
    }

    @PostMapping("/reserve")
    @Operation(summary = "创建/累加库存占用（返回实际占用数量，不超过当前可用量）")
    @PreAuthorize("@ss.hasPermission('erp-ext:stock-reserve:reserve')")
    public CommonResult<BigDecimal> reserve(@Valid @RequestBody ErpExtStockReserveSaveReqVO reqVO) {
        return success(stockReserveService.reserve(reqVO.getProductId(), reqVO.getWarehouseId(), reqVO.getBizType(),
                reqVO.getBizId(), reqVO.getBizItemId(), reqVO.getBizNo(), reqVO.getCount()));
    }

    @PostMapping("/release")
    @Operation(summary = "按单据释放全部有效占用（幂等，返回本次释放数量）")
    @PreAuthorize("@ss.hasPermission('erp-ext:stock-reserve:release')")
    public CommonResult<BigDecimal> release(@Valid @RequestBody ErpExtStockReserveReleaseReqVO reqVO) {
        return success(stockReserveService.release(reqVO.getBizType(), reqVO.getBizId()));
    }

    @PostMapping("/consume")
    @Operation(summary = "核销库存占用（出库/领料过账时调用，返回剩余占用量）")
    @PreAuthorize("@ss.hasPermission('erp-ext:stock-reserve:consume')")
    public CommonResult<BigDecimal> consume(@Valid @RequestBody ErpExtStockReserveConsumeReqVO reqVO) {
        return success(stockReserveService.consume(reqVO.getBizType(), reqVO.getBizItemId(),
                reqVO.getWarehouseId(), reqVO.getCount()));
    }

}
