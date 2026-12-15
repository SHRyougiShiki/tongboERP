package cn.iocoder.yudao.module.erpext.dal.dataobject.stock;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 库存占用锁锚点 DO（ADR-01：不改 erp_stock，用独立锚点行做并发串行化）
 *
 * <p>每个「物料 + 仓库」一行，只增不删；reserve 事务内先确保该行存在并 SELECT ... FOR UPDATE 锁定，
 * 使同物料同仓库的并发占用串行执行，避免在可能为空的范围上加间隙锁导致的死锁或失效。
 */
@TableName("erp_ext_stock_lock")
@KeySequence("erp_ext_stock_lock_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErpExtStockLockDO extends BaseDO {

    @TableId
    private Long id;

    /** 物料，关联 erp_product.id */
    private Long productId;

    /** 仓库，关联 erp_warehouse.id */
    private Long warehouseId;

}
