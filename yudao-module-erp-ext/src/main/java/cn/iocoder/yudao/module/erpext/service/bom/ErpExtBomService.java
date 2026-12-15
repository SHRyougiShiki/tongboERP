package cn.iocoder.yudao.module.erpext.service.bom;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.erpext.controller.admin.bom.vo.ErpExtBomCopyReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.bom.vo.ErpExtBomPageReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.bom.vo.ErpExtBomSaveReqVO;
import cn.iocoder.yudao.module.erpext.controller.admin.bom.vo.ErpExtBomWhereUsedRespVO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.bom.ErpExtBomDO;
import cn.iocoder.yudao.module.erpext.dal.dataobject.bom.ErpExtBomLineDO;

import java.time.LocalDate;
import java.util.List;

/**
 * BOM Service（PRD FR-MDM-07 / BR-09）
 *
 * <p>生命周期：DRAFT 可改可删 → ACTIVE（只读，可设默认/停用）→ DISABLED。
 * 同一产品可多版本；版本号未删除记录内唯一；同一产品最多一个默认版本。
 */
public interface ErpExtBomService {

    PageResult<ErpExtBomDO> getBomPage(ErpExtBomPageReqVO reqVO);

    /** 获得 BOM 头；不存在返回 null */
    ErpExtBomDO getBom(Long id);

    /** 获得某 BOM 的明细行（按行号升序） */
    List<ErpExtBomLineDO> getBomLines(Long bomId);

    /**
     * 新增或修改草稿（头 + 明细整单保存，行号按提交顺序 1..n 重排）。
     * 保存时校验：产品/子件存在、子件≠父件、子件不重复、用量>0、损耗率 0-100、供应类型合法、循环引用。
     *
     * @return BOM 编号
     */
    Long saveBom(ErpExtBomSaveReqVO reqVO);

    /**
     * 复制 BOM 为新版本草稿（明细行全量复制）
     *
     * @return 新 BOM 编号
     */
    Long copyBom(ErpExtBomCopyReqVO reqVO);

    /**
     * 草稿 → 已生效：检查审批开关（mdm.bom.approval.enable）与循环引用
     */
    void activateBom(Long id);

    /** 已生效 → 已停用（清除默认标记） */
    void disableBom(Long id);

    /** 设为产品默认版本（仅已生效版本；清掉同产品其他默认标记） */
    void setDefaultBom(Long id);

    /** 删除草稿（逻辑删除头 + 明细） */
    void deleteBom(Long id);

    /**
     * BOM 反查（用在何处）：按子件产品查出所有引用它的 BOM 行
     */
    List<ErpExtBomWhereUsedRespVO> getWhereUsed(Long componentProductId);

    /**
     * 取产品在指定日期有效的 BOM：ACTIVE 且 effective_date ≤ date ≤ expire_date（或 expire 为空）；
     * 默认版本优先，否则取 id 最小者；无则返回 null。
     */
    ErpExtBomDO resolveActiveBom(Long productId, LocalDate date);

}
