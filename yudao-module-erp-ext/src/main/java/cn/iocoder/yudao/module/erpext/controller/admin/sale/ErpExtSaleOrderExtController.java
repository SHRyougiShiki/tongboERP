package cn.iocoder.yudao.module.erpext.controller.admin.sale;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.erpext.controller.admin.sale.vo.ErpExtSaleOrderChangeReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.sale.vo.ErpExtSaleOrderChangeRespVO;
import cn.iocoder.yudao.module.erpext.controller.admin.sale.vo.ErpExtSaleOrderCloseReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.sale.vo.ErpExtSaleOrderExtRespVO;
import cn.iocoder.yudao.module.erpext.controller.admin.sale.vo.ErpExtSaleOrderExtSaveReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.sale.vo.ErpExtSaleOrderTrackingRespVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.sale.ErpExtSaleOrderChangeDO;
import cn.iocoder.yudao.module.erpext.service.sale.ErpExtSaleOrderChangeService;
import cn.iocoder.yudao.module.erpext.service.sale.ErpExtSaleOrderExtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - ERP 扩展 - 销售订单扩展")
@RestController
@RequestMapping("/erp-ext/sale-order-ext")
@Validated
public class ErpExtSaleOrderExtController {

    @Resource
    private ErpExtSaleOrderExtService saleOrderExtService;

    @Resource
    private ErpExtSaleOrderChangeService saleOrderChangeService;

    @GetMapping("/get")
    @Operation(summary = "获得销售订单扩展（要求交期、项目号、ETO、行承诺交期/仓库、业务状态）")
    @Parameter(name = "orderId", description = "销售订单编号", required = true, example = "100")
    @PreAuthorize("@ss.hasPermission('erp-ext:sale-order-ext:query')")
    public CommonResult<ErpExtSaleOrderExtRespVO> getSaleOrderExt(@RequestParam("orderId") Long orderId) {
        return success(saleOrderExtService.getSaleOrderExt(orderId));
    }

    @PostMapping("/save")
    @Operation(summary = "保存销售订单扩展（整单覆盖）")
    @PreAuthorize("@ss.hasPermission('erp-ext:sale-order-ext:save')")
    public CommonResult<Boolean> saveSaleOrderExt(@Validated @RequestBody ErpExtSaleOrderExtSaveReqVO reqVO) {
        saleOrderExtService.saveSaleOrderExt(reqVO);
        return success(true);
    }

    @GetMapping("/tracking")
    @Operation(summary = "销售订单执行跟踪（逐行已发/未发/退货/占用/交期/逾期天数）")
    @Parameter(name = "orderId", description = "销售订单编号", required = true, example = "100")
    @PreAuthorize("@ss.hasPermission('erp-ext:sale-order-ext:query')")
    public CommonResult<ErpExtSaleOrderTrackingRespVO> getTracking(@RequestParam("orderId") Long orderId) {
        return success(saleOrderExtService.getTracking(orderId));
    }

    @PostMapping("/close")
    @Operation(summary = "关闭销售订单（未执行部分不再执行，释放库存占用）")
    @PreAuthorize("@ss.hasPermission('erp-ext:sale-order-ext:close')")
    public CommonResult<Boolean> closeSaleOrder(@Validated @RequestBody ErpExtSaleOrderCloseReqVO reqVO) {
        saleOrderExtService.closeSaleOrder(reqVO.getId(), getLoginUserId(), reqVO.getReason());
        return success(true);
    }

    @PostMapping("/cancel")
    @Operation(summary = "取消销售订单（未出库/退货前作废，释放库存占用，不可恢复）")
    @PreAuthorize("@ss.hasPermission('erp-ext:sale-order-ext:close')")
    public CommonResult<Boolean> cancelSaleOrder(@Validated @RequestBody ErpExtSaleOrderCloseReqVO reqVO) {
        saleOrderExtService.cancelSaleOrder(reqVO.getId(), getLoginUserId(), reqVO.getReason());
        return success(true);
    }

    @PostMapping("/change")
    @Operation(summary = "变更销售订单（保留版本、原因与前后快照；已出库行数量不得低于已发净数量）")
    @PreAuthorize("@ss.hasPermission('erp-ext:sale-order-ext:change')")
    public CommonResult<Boolean> changeSaleOrder(@Validated @RequestBody ErpExtSaleOrderChangeReqVO reqVO) {
        saleOrderChangeService.changeSaleOrder(reqVO, getLoginUserId());
        return success(true);
    }

    @GetMapping("/change-list")
    @Operation(summary = "获得销售订单变更记录列表")
    @Parameter(name = "orderId", description = "销售订单编号", required = true, example = "100")
    @PreAuthorize("@ss.hasPermission('erp-ext:sale-order-ext:query')")
    public CommonResult<List<ErpExtSaleOrderChangeRespVO>> getChangeList(@RequestParam("orderId") Long orderId) {
        List<ErpExtSaleOrderChangeDO> list = saleOrderChangeService.getChangeList(orderId);
        return success(BeanUtils.toBean(list, ErpExtSaleOrderChangeRespVO.class));
    }

}
