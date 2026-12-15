package cn.iocoder.yudao.module.erpext.controller.admin.routing;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.erpext.controller.admin.routing.vo.ErpExtRoutingPageReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.routing.vo.ErpExtRoutingRespVO;
import cn.iocoder.yudao.module.erpext.controller.admin.routing.vo.ErpExtRoutingSaveReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.routing.ErpExtRoutingDO;
import cn.iocoder.yudao.module.erpext.service.routing.ErpExtRoutingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - ERP 扩展 - 工艺路线")
@RestController
@RequestMapping("/erp-ext/routing")
@Validated
public class ErpExtRoutingController {

    @Resource
    private ErpExtRoutingService routingService;

    @GetMapping("/page")
    @Operation(summary = "获得工艺路线分页")
    @PreAuthorize("@ss.hasPermission('erp-ext:routing:query')")
    public CommonResult<PageResult<ErpExtRoutingRespVO>> getRoutingPage(@Valid ErpExtRoutingPageReqVO pageReqVO) {
        PageResult<ErpExtRoutingDO> pageResult = routingService.getRoutingPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ErpExtRoutingRespVO.class));
    }

    @GetMapping("/get")
    @Operation(summary = "获得工艺路线（头 + 工序）")
    @Parameter(name = "id", description = "工艺路线编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('erp-ext:routing:query')")
    public CommonResult<ErpExtRoutingRespVO> getRouting(@RequestParam("id") Long id) {
        ErpExtRoutingDO routing = routingService.getRouting(id);
        if (routing == null) {
            return success(null);
        }
        ErpExtRoutingRespVO resp = BeanUtils.toBean(routing, ErpExtRoutingRespVO.class);
        resp.setSteps(BeanUtils.toBean(routingService.getRoutingSteps(id), ErpExtRoutingRespVO.Step.class));
        return success(resp);
    }

    @PostMapping("/save")
    @Operation(summary = "保存工艺路线草稿（头 + 工序整单保存）")
    @PreAuthorize("@ss.hasPermission('erp-ext:routing:save')")
    public CommonResult<Long> saveRouting(@Valid @RequestBody ErpExtRoutingSaveReqVO reqVO) {
        return success(routingService.saveRouting(reqVO));
    }

    @PostMapping("/activate")
    @Operation(summary = "生效工艺路线（草稿 → 已生效）")
    @Parameter(name = "id", description = "工艺路线编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('erp-ext:routing:update')")
    public CommonResult<Boolean> activateRouting(@RequestParam("id") Long id) {
        routingService.activateRouting(id);
        return success(true);
    }

    @PostMapping("/disable")
    @Operation(summary = "停用工艺路线（已生效 → 已停用）")
    @Parameter(name = "id", description = "工艺路线编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('erp-ext:routing:update')")
    public CommonResult<Boolean> disableRouting(@RequestParam("id") Long id) {
        routingService.disableRouting(id);
        return success(true);
    }

    @PostMapping("/set-default")
    @Operation(summary = "设为产品默认工艺路线")
    @Parameter(name = "id", description = "工艺路线编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('erp-ext:routing:update')")
    public CommonResult<Boolean> setDefaultRouting(@RequestParam("id") Long id) {
        routingService.setDefaultRouting(id);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除工艺路线草稿")
    @Parameter(name = "id", description = "工艺路线编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('erp-ext:routing:delete')")
    public CommonResult<Boolean> deleteRouting(@RequestParam("id") Long id) {
        routingService.deleteRouting(id);
        return success(true);
    }

    @GetMapping("/effective")
    @Operation(summary = "获得产品在指定日期生效的工艺路线（默认优先，无则返回 null）")
    @Parameter(name = "productId", description = "产品编号", required = true, example = "1001")
    @Parameter(name = "date", description = "参考日期 yyyy-MM-dd，默认今天", example = "2026-12-15")
    @PreAuthorize("@ss.hasPermission('erp-ext:routing:query')")
    public CommonResult<ErpExtRoutingRespVO> getEffectiveRouting(
            @RequestParam("productId") Long productId,
            @RequestParam(value = "date", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        ErpExtRoutingDO routing = routingService.getEffectiveRouting(productId, date);
        if (routing == null) {
            return success(null);
        }
        ErpExtRoutingRespVO resp = BeanUtils.toBean(routing, ErpExtRoutingRespVO.class);
        resp.setSteps(BeanUtils.toBean(routingService.getRoutingSteps(routing.getId()), ErpExtRoutingRespVO.Step.class));
        return success(resp);
    }

}
