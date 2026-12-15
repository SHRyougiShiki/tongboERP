package cn.iocoder.yudao.module.erpext.controller.admin.workcenter;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.erpext.controller.admin.workcenter.vo.ErpExtWorkCenterPageReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.workcenter.vo.ErpExtWorkCenterRespVO;
import cn.iocoder.yudao.module.erpext.controller.admin.workcenter.vo.ErpExtWorkCenterSaveReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.workcenter.ErpExtWorkCenterDO;
import cn.iocoder.yudao.module.erpext.service.workcenter.ErpExtWorkCenterService;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - ERP 扩展 - 工作中心")
@RestController
@RequestMapping("/erp-ext/work-center")
@Validated
public class ErpExtWorkCenterController {

    @Resource
    private ErpExtWorkCenterService workCenterService;

    @GetMapping("/page")
    @Operation(summary = "获得工作中心分页")
    @PreAuthorize("@ss.hasPermission('erp-ext:work-center:query')")
    public CommonResult<PageResult<ErpExtWorkCenterRespVO>> getWorkCenterPage(@Valid ErpExtWorkCenterPageReqVO pageReqVO) {
        PageResult<ErpExtWorkCenterDO> pageResult = workCenterService.getWorkCenterPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, ErpExtWorkCenterRespVO.class));
    }

    @GetMapping("/get")
    @Operation(summary = "获得工作中心")
    @Parameter(name = "id", description = "工作中心编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('erp-ext:work-center:query')")
    public CommonResult<ErpExtWorkCenterRespVO> getWorkCenter(@RequestParam("id") Long id) {
        return success(BeanUtils.toBean(workCenterService.getWorkCenter(id), ErpExtWorkCenterRespVO.class));
    }

    @PostMapping("/create")
    @Operation(summary = "新增工作中心")
    @PreAuthorize("@ss.hasPermission('erp-ext:work-center:create')")
    public CommonResult<Long> createWorkCenter(@Valid @RequestBody ErpExtWorkCenterSaveReqVO reqVO) {
        reqVO.setId(null);
        return success(workCenterService.createWorkCenter(reqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "修改工作中心")
    @PreAuthorize("@ss.hasPermission('erp-ext:work-center:update')")
    public CommonResult<Boolean> updateWorkCenter(@Valid @RequestBody ErpExtWorkCenterSaveReqVO reqVO) {
        workCenterService.updateWorkCenter(reqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除工作中心")
    @Parameter(name = "id", description = "工作中心编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('erp-ext:work-center:delete')")
    public CommonResult<Boolean> deleteWorkCenter(@RequestParam("id") Long id) {
        workCenterService.deleteWorkCenter(id);
        return success(true);
    }

}
