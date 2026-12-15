package cn.iocoder.yudao.module.erpext.service.workcenter;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erpext.controller.admin.workcenter.vo.ErpExtWorkCenterPageReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.workcenter.vo.ErpExtWorkCenterSaveReqVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.workcenter.ErpExtWorkCenterDO;

/**
 * 工作中心 Service（PRD FR-MDM-09 P0）
 */
public interface ErpExtWorkCenterService {

    PageResult<ErpExtWorkCenterDO> getWorkCenterPage(ErpExtWorkCenterPageReqVO reqVO);

    /** 获得工作中心；不存在返回 null */
    ErpExtWorkCenterDO getWorkCenter(Long id);

    Long createWorkCenter(ErpExtWorkCenterSaveReqVO reqVO);

    void updateWorkCenter(ErpExtWorkCenterSaveReqVO reqVO);

    /** 删除工作中心（被工艺路线引用时拒绝） */
    void deleteWorkCenter(Long id);

}
