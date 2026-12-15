package cn.iocoder.yudao.module.erpext.excel;

import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.erpext.controller.admin.bom.vo.ErpExtBomImportExcelVO;
import cn.iocoder.yudao.module.erpext.controller.admin.product.vo.ErpExtProductImportExcelVO;
import org.apache.fesod.sheet.FesodSheet;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayOutputStream;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 导入 Excel VO 与 Fesod 读写往返测试（验证 @ExcelProperty 表头与全字符串列可正确读写）
 */
public class ErpExtImportExcelTest {

    @Test
    public void testProductImportExcelRoundTrip() throws Exception {
        List<ErpExtProductImportExcelVO> rows = Arrays.asList(
                ErpExtProductImportExcelVO.builder().barCode("SP001").materialType("采购")
                        .defaultWarehouseName("原材料仓").taxRate("13").safetyStock("10").maxStock("1000")
                        .minPurchaseQty("5").leadTimeDays("7").batchFlag("是").shelfLifeDays("365")
                        .inspectionRequired("否").remark("示例数据").build(),
                ErpExtProductImportExcelVO.builder().barCode("SP002").materialType("自制").taxRate("9").build());
        MockMultipartFile file = writeToFile("产品扩展.xls", ErpExtProductImportExcelVO.class, rows);

        List<ErpExtProductImportExcelVO> read = ExcelUtils.read(file, ErpExtProductImportExcelVO.class);

        assertEquals(2, read.size());
        ErpExtProductImportExcelVO first = read.get(0);
        assertEquals("SP001", first.getBarCode());
        assertEquals("采购", first.getMaterialType());
        assertEquals("原材料仓", first.getDefaultWarehouseName());
        assertEquals("13", first.getTaxRate());
        assertEquals("10", first.getSafetyStock());
        assertEquals("1000", first.getMaxStock());
        assertEquals("5", first.getMinPurchaseQty());
        assertEquals("7", first.getLeadTimeDays());
        assertEquals("是", first.getBatchFlag());
        assertEquals("365", first.getShelfLifeDays());
        assertEquals("否", first.getInspectionRequired());
        assertEquals("示例数据", first.getRemark());
        assertEquals("SP002", read.get(1).getBarCode());
        assertEquals("9", read.get(1).getTaxRate());
    }

    @Test
    public void testBomImportExcelRoundTrip() throws Exception {
        List<ErpExtBomImportExcelVO> rows = Arrays.asList(
                ErpExtBomImportExcelVO.builder().barCode("SP001").version("V1.0").effectiveDate("2026-01-01")
                        .bomRemark("示例BOM").componentBarCode("SP002").quantity("2").lossRate("0")
                        .supplyType("自制").processNo("10").build(),
                ErpExtBomImportExcelVO.builder().barCode("SP001").version("V1.0")
                        .componentBarCode("SP003").quantity("1").lossRate("5").supplyType("采购").build());
        MockMultipartFile file = writeToFile("BOM.xls", ErpExtBomImportExcelVO.class, rows);

        List<ErpExtBomImportExcelVO> read = ExcelUtils.read(file, ErpExtBomImportExcelVO.class);

        assertEquals(2, read.size());
        ErpExtBomImportExcelVO first = read.get(0);
        assertEquals("SP001", first.getBarCode());
        assertEquals("V1.0", first.getVersion());
        assertEquals("2026-01-01", first.getEffectiveDate());
        assertEquals("示例BOM", first.getBomRemark());
        assertEquals("SP002", first.getComponentBarCode());
        assertEquals("2", first.getQuantity());
        assertEquals("0", first.getLossRate());
        assertEquals("自制", first.getSupplyType());
        assertEquals("10", first.getProcessNo());
        assertEquals("SP003", read.get(1).getComponentBarCode());
        assertEquals("5", read.get(1).getLossRate());
    }

    private static <T> MockMultipartFile writeToFile(String filename, Class<T> head, List<T> data) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        FesodSheet.write(out, head).sheet("数据").doWrite(data);
        return new MockMultipartFile("file", filename, "application/vnd.ms-excel", out.toByteArray());
    }

}
