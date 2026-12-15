package cn.iocoder.yudao.module.erpext.service.routing;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erpext.controller.admin.routing.vo.ErpExtRoutingPageReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.routing.vo.ErpExtRoutingSaveReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.routing.ErpExtRoutingDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.routing.ErpExtRoutingStepDO;

import java.time.LocalDate;
import java.util.List;

/**
 * 工艺路线 Service（PRD FR-MDM-08 / FR-SUB-05 工序委外标记）
 *
 * <p>生命周期：DRAFT 可改可删 → ACTIVE（只读，可设默认/停用）→ DISABLED。
 */
public interface ErpExtRoutingService {

    PageResult<ErpExtRoutingDO> getRoutingPage(ErpExtRoutingPageReqVO reqVO);

    /** 获得工艺路线头；不存在返回 null */
    ErpExtRoutingDO getRouting(Long id);

    /** 获得某工艺路线的工序行（按工序号升序） */
    List<ErpExtRoutingStepDO> getRoutingSteps(Long routingId);

    /**
     * 新增或修改草稿（头 + 工序整单保存，工序按提交顺序写入）
     *
     * @return 工艺路线编号
     */
    Long saveRouting(ErpExtRoutingSaveReqVO reqVO);

    /** 草稿 → 已生效 */
    void activateRouting(Long id);

    /** 已生效 → 已停用（清除默认标记） */
    void disableRouting(Long id);

    /** 设为产品默认工艺路线（仅已生效版本） */
    void setDefaultRouting(Long id);

    /** 删除草稿（逻辑删除头 + 工序） */
    void deleteRouting(Long id);

    /**
     * 取产品在指定日期有效的工艺路线：ACTIVE 且 effective_date ≤ date ≤ expire_date（或 expire 为空）；
     * 默认版本优先，否则取 id 最小者；无则返回 null。
     */
    ErpExtRoutingDO getEffectiveRouting(Long productId, LocalDate date);

}
