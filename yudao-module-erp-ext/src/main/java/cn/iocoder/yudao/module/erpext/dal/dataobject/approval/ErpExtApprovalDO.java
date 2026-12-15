package cn.iocoder.yudao.module.erpext.dal.dataobject.approval;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 单据审批记录 DO（PRD FR-FND-04 / FR-SD-02 / BR-05）
 *
 * <p>同一单据（biz_type + biz_id）同时只允许一条「审批中」记录，由 MySQL 生成列唯一索引保证；
 * 驳回/撤回/通过后记录保留作为审批留痕，单据可修改后重新提交生成新记录。
 */
@TableName("erp_ext_approval")
@KeySequence("erp_ext_approval_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpExtApprovalDO extends BaseDO {

    @TableId
    private Long id;

    /** 业务类型，见 {@link cn.iocoder.yudao.module.erpext.enums.ErpExtApprovalBizTypeEnum} */
    private Integer bizType;

    /** 业务单据编号 */
    private Long bizId;

    /** 业务单号（冗余展示） */
    private String bizNo;

    /** 审批状态，见 {@link cn.iocoder.yudao.module.erpext.enums.ErpExtApprovalStatusEnum} */
    private Integer status;

    /** 提交人用户编号 */
    private Long submitterId;

    /** 提交时间 */
    private LocalDateTime submitTime;

    /** 审批人用户编号（阈值内自动通过时为空） */
    private Long approverId;

    /** 审批/驳回/撤回时间 */
    private LocalDateTime approveTime;

    /** 是否阈值内自动通过 */
    private Boolean autoApproved;

    /** 驳回/撤回原因 */
    private String rejectReason;

}
