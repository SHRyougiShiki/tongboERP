package cn.iocoder.yudao.module.erpext.service.param;

import cn.iocoder.yudao.framework.test.core.ut.BaseDbUnitTest;
import cn.iocoder.yudao.module.erpext.controller.admin.param.vo.ErpExtBizParamRespVO;
import cn.iocoder.yudao.module.erpext.controller.admin.param.vo.ErpExtBizParamSaveReqVO;
import cn.iocoder.yudao.module.erpext.dal.mysql.param.ErpExtBizParamMapper;
import cn.iocoder.yudao.module.erpext.enums.ErpExtBizParamEnum;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.util.List;

import static cn.iocoder.yudao.framework.test.core.util.AssertUtils.assertServiceException;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BIZ_PARAM_KEY_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BIZ_PARAM_KEY_REQUIRED;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BIZ_PARAM_VALUE_INVALID;
import static cn.iocoder.yudao.module.erpext.enums.ErrorCodeConstants.BIZ_PARAM_VALUE_REQUIRED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link ErpExtBizParamServiceImpl} 的单元测试类
 */
@Import(ErpExtBizParamServiceImpl.class)
public class ErpExtBizParamServiceImplTest extends BaseDbUnitTest {

    @Resource
    private ErpExtBizParamService bizParamService;

    @Resource
    private ErpExtBizParamMapper bizParamMapper;

    @Test
    public void testGetValue_defaults() {
        // 表为空时全部取注册表默认值
        assertEquals("100000.00", bizParamService.getValue("sd.order.amount.threshold"));
        assertEquals(0, new BigDecimal("100000.00").compareTo(
                bizParamService.getDecimal("sd.order.amount.threshold")));
        assertEquals("10.00", bizParamService.getString("sd.order.discount.threshold"));
        assertEquals(0, new BigDecimal("50000.00").compareTo(
                bizParamService.getDecimal("mm.order.amount.threshold")));
        assertEquals(0, new BigDecimal("5.00").compareTo(
                bizParamService.getDecimal("mfg.over.issue.ratio.threshold")));
        assertEquals(0, new BigDecimal("1000.00").compareTo(
                bizParamService.getDecimal("inv.stock.check.loss.amount.threshold")));
        assertEquals(0, new BigDecimal("13.00").compareTo(
                bizParamService.getDecimal("mdm.default.tax.rate")));
        assertFalse(bizParamService.getBoolean("sd.credit.limit.enable"));
        assertFalse(bizParamService.getBoolean("mfg.work.order.reserve.enable"));
        assertFalse(bizParamService.getBoolean("inv.stock.check.blind.enable"));
        assertFalse(bizParamService.getBoolean("mdm.bom.approval.enable"));
        assertEquals("OUT", bizParamService.getString("fi.revenue.confirm.timing"));
    }

    @Test
    public void testSaveOverrideAndDelete() {
        // 保存覆盖值
        bizParamService.saveParamValue(buildSaveReq("sd.order.amount.threshold", " 200000.50 "));
        assertEquals("200000.50", bizParamService.getValue("sd.order.amount.threshold"));

        ErpExtBizParamRespVO param = bizParamService.getParam("sd.order.amount.threshold");
        assertNotNull(param.getId());
        assertTrue(param.getOverridden());
        assertEquals("200000.50", param.getParamValue());
        assertEquals("100000.00", param.getDefaultValue());
        assertEquals("销售订单金额审批阈值", param.getParamName());
        assertEquals("SD", param.getParamGroup());
        assertEquals(3, param.getValueType()); // 小数
        assertNotNull(param.getUpdateTime());

        // 再次保存 = 更新覆盖值，不产生第二条记录
        bizParamService.saveParamValue(buildSaveReq("sd.order.amount.threshold", "300000"));
        assertEquals(1, bizParamMapper.selectList().size());
        assertEquals("300000", bizParamService.getValue("sd.order.amount.threshold"));

        // 删除覆盖值 → 恢复默认
        bizParamService.deleteParamValue("sd.order.amount.threshold");
        assertEquals("100000.00", bizParamService.getValue("sd.order.amount.threshold"));
        assertFalse(bizParamService.getParam("sd.order.amount.threshold").getOverridden());

        // 删除幂等：不存在时不报错
        bizParamService.deleteParamValue("sd.order.amount.threshold");
        bizParamService.deleteParamValue("not.in.registry");
    }

    @Test
    public void testSaveBooleanNormalized() {
        bizParamService.saveParamValue(buildSaveReq("sd.credit.limit.enable", "1"));
        assertTrue(bizParamService.getBoolean("sd.credit.limit.enable"));
        assertEquals("true", bizParamMapper.selectByParamKey("sd.credit.limit.enable").getParamValue());

        bizParamService.saveParamValue(buildSaveReq("sd.credit.limit.enable", "FALSE"));
        assertFalse(bizParamService.getBoolean("sd.credit.limit.enable"));
        assertEquals("false", bizParamMapper.selectByParamKey("sd.credit.limit.enable").getParamValue());
    }

    @Test
    public void testSaveStringAllowedValuesAndLength() {
        // STRING 类型可选值校验（fi.revenue.confirm.timing 仅允许 OUT / INVOICE）
        bizParamService.saveParamValue(buildSaveReq("fi.revenue.confirm.timing", "INVOICE"));
        assertEquals("INVOICE", bizParamService.getString("fi.revenue.confirm.timing"));

        assertServiceException(() -> bizParamService.saveParamValue(buildSaveReq("fi.revenue.confirm.timing", "OTHER")),
                BIZ_PARAM_VALUE_INVALID, "fi.revenue.confirm.timing", "OTHER", "可选值为 OUT,INVOICE");

        // 长度上限 500：超过即拒绝
        StringBuilder tooLong = new StringBuilder();
        for (int i = 0; i < 501; i++) {
            tooLong.append('a');
        }
        String raw = tooLong.toString();
        assertServiceException(() -> bizParamService.saveParamValue(buildSaveReq("fi.revenue.confirm.timing", raw)),
                BIZ_PARAM_VALUE_INVALID, "fi.revenue.confirm.timing", raw, "长度不能超过 500");
    }

    @Test
    public void testSave_invalid() {
        // 参数键不存在
        assertServiceException(() -> bizParamService.saveParamValue(buildSaveReq("unknown.key", "1")),
                BIZ_PARAM_KEY_INVALID, "unknown.key");
        // 参数值为空
        assertServiceException(() -> bizParamService.saveParamValue(buildSaveReq("sd.order.amount.threshold", "  ")),
                BIZ_PARAM_VALUE_REQUIRED);
        // 小数格式非法
        assertServiceException(() -> bizParamService.saveParamValue(buildSaveReq("sd.order.amount.threshold", "abc")),
                BIZ_PARAM_VALUE_INVALID, "sd.order.amount.threshold", "abc", "必须为数字");
        // 小数不能为负
        assertServiceException(() -> bizParamService.saveParamValue(buildSaveReq("sd.order.amount.threshold", "-1")),
                BIZ_PARAM_VALUE_INVALID, "sd.order.amount.threshold", "-1", "不能为负数");
        // 布尔取值有限
        assertServiceException(() -> bizParamService.saveParamValue(buildSaveReq("sd.credit.limit.enable", "yes")),
                BIZ_PARAM_VALUE_INVALID, "sd.credit.limit.enable", "yes", "必须为布尔值（true/false/1/0）");
        // 非法请求不落库
        assertEquals(0, bizParamMapper.selectList().size());
    }

    @Test
    public void testGet_unknownKey() {
        assertServiceException(() -> bizParamService.getValue("not.exist"), BIZ_PARAM_KEY_INVALID, "not.exist");
        assertServiceException(() -> bizParamService.getParam("not.exist"), BIZ_PARAM_KEY_INVALID, "not.exist");
        assertServiceException(() -> bizParamService.getDecimal("not.exist"), BIZ_PARAM_KEY_INVALID, "not.exist");
        assertServiceException(() -> bizParamService.getValue(null), BIZ_PARAM_KEY_REQUIRED);
        assertServiceException(() -> bizParamService.getValue("  "), BIZ_PARAM_KEY_REQUIRED);
    }

    @Test
    public void testGetParamList() {
        bizParamService.saveParamValue(buildSaveReq("sd.order.amount.threshold", "150000.00"));

        // 全量：注册表参数全部可见，覆盖值生效
        List<ErpExtBizParamRespVO> all = bizParamService.getParamList(null, null);
        assertEquals(ErpExtBizParamEnum.values().length, all.size());
        ErpExtBizParamRespVO overridden = all.stream()
                .filter(p -> "sd.order.amount.threshold".equals(p.getParamKey()))
                .findFirst().orElse(null);
        assertNotNull(overridden);
        assertTrue(overridden.getOverridden());
        assertEquals("150000.00", overridden.getParamValue());
        ErpExtBizParamRespVO notOverridden = all.stream()
                .filter(p -> "mm.order.amount.threshold".equals(p.getParamKey()))
                .findFirst().orElse(null);
        assertNotNull(notOverridden);
        assertFalse(notOverridden.getOverridden());
        assertNull(notOverridden.getId());
        assertEquals("50000.00", notOverridden.getParamValue());
        assertEquals("50000.00", notOverridden.getDefaultValue());

        // 按分组过滤
        List<ErpExtBizParamRespVO> sd = bizParamService.getParamList("SD", null);
        assertEquals(3, sd.size());
        assertTrue(sd.stream().allMatch(p -> "SD".equals(p.getParamGroup())));

        // 按 key 模糊过滤
        List<ErpExtBizParamRespVO> byKey = bizParamService.getParamList(null, "amount.threshold");
        assertTrue(byKey.size() >= 3);
        assertTrue(byKey.stream().allMatch(p -> p.getParamKey().contains("amount.threshold")));
    }

    private static ErpExtBizParamSaveReqVO buildSaveReq(String key, String value) {
        ErpExtBizParamSaveReqVO reqVO = new ErpExtBizParamSaveReqVO();
        reqVO.setParamKey(key);
        reqVO.setParamValue(value);
        return reqVO;
    }

}
