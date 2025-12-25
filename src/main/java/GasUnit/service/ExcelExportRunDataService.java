package GasUnit.service;

import GasUnit.DTO.ImportDataResponse;
import GasUnit.entity.GasStatisticsRun;
import GasUnit.repository.GasStatisticsRunRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ExcelExportRunDataService {
    @Autowired
    private GasStatisticsRunRepository repository;

    /**
     * 导出模板 - 根据八列结构重新设计
     */
    public ResponseEntity<Resource> exportTemplate() throws IOException {
        // 创建工作簿
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("燃气运行数据模板");

        // 设置列宽
        sheet.setColumnWidth(0, 8 * 256);    // 序号列
        sheet.setColumnWidth(1, 20 * 256);   // 数据类别
        sheet.setColumnWidth(2, 20 * 256);   // 子类别
        sheet.setColumnWidth(3, 25 * 256);   // 项目
        sheet.setColumnWidth(4, 15 * 256);   // 数据1
        sheet.setColumnWidth(5, 15 * 256);   // 单位1
        sheet.setColumnWidth(6, 20 * 256);   // 具体情况
        sheet.setColumnWidth(7, 15 * 256);   // 数据2
        sheet.setColumnWidth(8, 15 * 256);   // 单位2
        sheet.setColumnWidth(9, 15 * 256);   // 单位2
        sheet.setColumnWidth(10, 15 * 256);   // 单位2
        sheet.setColumnWidth(11, 15 * 256);   // 单位2

        // 创建样式
        CellStyle headerStyle = createHeaderStyle(workbook);
        CellStyle categoryStyle = createCategoryStyle(workbook);
        CellStyle subCategoryStyle = createSubCategoryStyle(workbook);
        CellStyle dataStyle = createDataStyle(workbook);
        CellStyle centerStyle = createCenterStyle(workbook);

        // 创建标题行
        int currentRow = 0;
        Row titleRow = sheet.createRow(currentRow++);
        createMergedCell(sheet, titleRow, 0, 10, "燃气运行数据统计表", headerStyle);

        Row headerRow = sheet.createRow(currentRow++);
        createCell(headerRow, 0, "序号", headerStyle);
        createCell(headerRow, 1, "数据类别", headerStyle);
        createCell(headerRow, 2, "统计类别", headerStyle);
        createCell(headerRow, 3, "年份", headerStyle);
        createCell(headerRow, 4, "月份", headerStyle);
        createCell(headerRow, 5, "项目", headerStyle);
        createCell(headerRow, 6, "项目数据", headerStyle);
        createCell(headerRow, 7, "项目单位", headerStyle);
        createCell(headerRow, 8, "具体情况", headerStyle);
        createCell(headerRow, 9, "具体情况数据", headerStyle);
        createCell(headerRow, 10, "具体情况单位", headerStyle);

        // 根据八列结构创建模板数据
        List<TemplateRow> templateData = createTemplateDataForEightColumns();

        for (TemplateRow rowData : templateData) {
            Row row = sheet.createRow(currentRow++);

            // 序号
            createCell(row, 0, rowData.getIndex() > 0 ? String.valueOf(rowData.getIndex()) : "", centerStyle);

            // 数据类别
            createCell(row, 1, rowData.getCategory() != null ? rowData.getCategory() : "",
                    rowData.getCategory() != null && !rowData.getCategory().isEmpty() ? categoryStyle : dataStyle);

            // 子类别
            createCell(row, 2, rowData.getSubCategory() != null ? rowData.getSubCategory() : "", subCategoryStyle);
            // 年份 - 修复：使用实际的year值
            createCell(row, 3, rowData.getYear() != null ? String.valueOf(rowData.getYear()) : "", centerStyle);

            // 月份 - 修复：使用实际的month值
            createCell(row, 4, rowData.getMonth() != null ? String.valueOf(rowData.getMonth()) : "", centerStyle);
            // 项目
            createCell(row, 5, rowData.getItem() != null ? rowData.getItem() : "", dataStyle);

            // 数据1
            createCell(row, 6, rowData.getValue1() != null ? rowData.getValue1() : "", dataStyle);

            // 单位1
            createCell(row, 7, rowData.getUnit1() != null ? rowData.getUnit1() : "", dataStyle);

            // 具体情况
            createCell(row, 8, rowData.getDetail() != null ? rowData.getDetail() : "", dataStyle);

            // 数据2
            createCell(row, 9, rowData.getValue2() != null ? rowData.getValue2() : "", dataStyle);

            // 单位2
            createCell(row, 10, rowData.getUnit2() != null ? rowData.getUnit2() : "", dataStyle);
        }

        // 写入到字节数组
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();

        // 创建Resource
        ByteArrayResource resource = new ByteArrayResource(outputStream.toByteArray());

        // 设置响应头
        String filename = "燃气运行数据模板.xlsx";

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(resource);
    }

    /**
     * 根据9列结构创建模板数据
     */
    private List<TemplateRow> createTemplateDataForEightColumns() {
        List<TemplateRow> data = new ArrayList<>();

        int index = 1;
        Integer currentYear = getCurrentYear();
        Integer currentMonth = getCurrentMonth();
//        data.add(new TemplateRow(index++, "输销气量", "按年月", currentYear, currentMonth, "工业用气", "", "万方", "同比增长", "", "%"));
//        data.add(new TemplateRow(index++, "输销气量", "", currentYear, currentMonth, "居民用气", "", "万方", "同比增长", "", "%"));
//        data.add(new TemplateRow(index++, "输销气量", "", currentYear, currentMonth, "商业及集体用气", "", "万方", "同比增长", "", "%"));
//        data.add(new TemplateRow(index++, "输销气量", "", currentYear, currentMonth, "自营CNG站", "", "万方", "同比增长", "", "%"));
//        data.add(new TemplateRow(index++, "输销气量", "", currentYear, currentMonth, "转供燃气及CNG", "", "万方", "同比增长", "", "%"));

        for (int year = 2025 ; year <= currentYear; year++) {
            for (int month = 1; month <= 12; month++) { // 示例：1-3月数据
                data.add(new TemplateRow(index++, "输销气量", "按年月", year, month, "工业用气", "", "万方", "同比增长", "", "%"));
                data.add(new TemplateRow(index++, "输销气量", "", year, month, "居民用气", "", "万方", "同比增长", "", "%"));
                data.add(new TemplateRow(index++, "输销气量", "", year, month, "商业及集体用气", "", "万方", "同比增长", "", "%"));
                data.add(new TemplateRow(index++, "输销气量", "", year, month, "自营CNG站", "", "万方", "同比增长", "", "%"));
                data.add(new TemplateRow(index++, "输销气量", "", year, month, "转供燃气及CNG", "", "万方", "同比增长", "", "%"));
                data.add(new TemplateRow(index++, "输销气量", "", year, month, "合计", "", "万方", "同比增长", "", "%"));

//            if (month < 3) { // 添加空行分隔不同月份
//                data.add(new TemplateRow(index++, "输销气量", "", null, null, "", "", "", "", "", ""));
//            }
            }
        }
        // 输销气量 - 按年累计（多个年份示例）
        for (int year = 2025 ; year <= currentYear; year++) { // 示例：近3年数据
            data.add(new TemplateRow(index++, "输销气量", "按年累计", year, null, "工业用气", "", "万方", "同比增长", "", "%"));
            data.add(new TemplateRow(index++, "输销气量", "", year, null, "居民用气", "", "万方", "同比增长", "", "%"));
            data.add(new TemplateRow(index++, "输销气量", "", year, null, "商业及集体用气", "", "万方", "同比增长", "", "%"));
            data.add(new TemplateRow(index++, "输销气量", "", year, null, "自营CNG站", "", "万方", "同比增长", "", "%"));
            data.add(new TemplateRow(index++, "输销气量", "", year, null, "转供燃气及CNG", "", "万方", "同比增长", "", "%"));
            data.add(new TemplateRow(index++, "输销气量", "", year, null, "合计", "", "万方", "同比增长", "", "%"));

            if (year < currentYear) { // 添加空行分隔不同年份
                data.add(new TemplateRow(index++, "输销气量", "", null, null, "", "", "", "", "", ""));
            }
        }

        // 输配异常
        data.add(new TemplateRow(index++, "输配异常", "管道失效",null, null, "管道失效次数", "", "次", "综合失效率", "", "次/千公里/年"));
        data.add(new TemplateRow(index++, "输配异常", "设备失效",null, null, "设备失效次数", "", "次", "影响气量", "", "万方"));


        // 风险监测
        data.add(new TemplateRow(index++, "风险监测", "",null, null, "泄露监测", "", "处", "报警处置", "", "次"));
        data.add(new TemplateRow(index++, "风险监测", "",null, null, "视频监控", "", "处", "报警处置", "", "次"));
        data.add(new TemplateRow(index++, "风险监测", "",null, null, "激光云台", "", "处", "报警处置", "", "次"));
        data.add(new TemplateRow(index++, "风险监测", "",null, null, "恒电位仪", "", "处", "报警处置", "", "次"));

        return data;
    }

    /**
     * 完善后的导入Excel数据方法 - 处理子类别继承
     */
    public ImportDataResponse importTemplateData(MultipartFile file, Boolean updateExisting) {
        ImportDataResponse response = new ImportDataResponse();
        ImportDataResponse.ImportResult result = new ImportDataResponse.ImportResult();
        List<ImportDataResponse.ImportDetail> details = new ArrayList<>();

        try {
            // 验证文件
            if (file == null || file.isEmpty()) {
                return new ImportDataResponse(1, "文件不能为空");
            }

            if (!file.getOriginalFilename().toLowerCase().endsWith(".xlsx")) {
                return new ImportDataResponse(1, "只支持.xlsx格式的Excel文件");
            }

            Workbook workbook = new XSSFWorkbook(file.getInputStream());
            Sheet sheet = workbook.getSheetAt(0);

            int totalCount = 0;
            int successCount = 0;
            int failCount = 0;

            // 用于跟踪子类别的变量
            String lastSubCategory = null;
            String lastCategory = null;

            // 从第3行开始读取数据（跳过标题和表头）
            for (int i = 2; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                totalCount++;

                try {
                    // 读取单元格数据
                    String currentCategory = getCellValue(row.getCell(1));      // 数据类别
                    String subCategory = getCellValue(row.getCell(2));    // 子类别
                    String yearStr = getCellValue(row.getCell(3));       // 年份
                    String monthStr = getCellValue(row.getCell(4));      // 月份
                    String item = getCellValue(row.getCell(5));          // 项目
                    String value1Str = getCellValue(row.getCell(6));     // 数据1
                    String unit1Str = getCellValue(row.getCell(7));      // 单位1
                    String detail = getCellValue(row.getCell(8));        // 具体情况
                    String value2Str = getCellValue(row.getCell(9));     // 数据2
                    String unit2Str = getCellValue(row.getCell(10));     // 单位2

                    // 跳过空行（所有主要字段都为空）
                    if (isEmpty(currentCategory) && isEmpty(item)) {
                        continue;
                    }

                    // 验证必要字段
                    if (isEmpty(item)) {
                        details.add(new ImportDataResponse.ImportDetail(
                                i + 1, "未知项目", "", "", "失败", "项目名称不能为空"
                        ));
                        failCount++;
                        continue;
                    }

                    // 处理子类别的继承逻辑
                    // 1. 如果当前行有子类别，更新lastSubCategory
                    // 2. 如果当前行没有子类别但有数据类别，使用lastSubCategory
                    // 3. 如果数据类别发生变化，重置lastSubCategory

                    if (!isEmpty(currentCategory) && !currentCategory.equals(lastCategory)) {
                        // 数据类别变化，重置子类别
                        lastCategory = currentCategory;
                        if (!isEmpty(subCategory)) {
                            lastSubCategory = subCategory;
                        } else {
                            lastSubCategory = null;
                        }
                    } else if (isEmpty(subCategory) && !isEmpty(lastSubCategory)) {
                        // 子类别为空，但上一次有子类别，则继承
                        subCategory = lastSubCategory;
                    } else if (!isEmpty(subCategory)) {
                        // 子类别不为空，更新
                        lastSubCategory = subCategory;
                    }

                    // 检查是否有数据（数值字段至少有一个不为空）
                    boolean hasData = hasValidData(value1Str, value2Str);

                    // 如果没有数据，直接跳过
                    if (!hasData) {
                        details.add(new ImportDataResponse.ImportDetail(
                                i + 1, item, "", "", "跳过", "没有有效数据，跳过"
                        ));
                        continue;
                    }

                    // 解析年份和月份
                    Integer year = parseInteger(yearStr);
                    Integer month = parseInteger(monthStr);

                    // 映射数据类型
                    String dataType = mapCategoryToDataType(currentCategory);

                    // 根据数据类型处理年份
                    // 对于非输销气量数据，年份可以为null
                    // 对于输销气量数据，如果年份为空，使用当前年份
                    if ("gas_usage".equals(dataType) && year == null) {
                        year = getCurrentYear();
                    }

                    // 查找或创建实体
                    GasStatisticsRun entity = findOrCreateEntity(dataType, year, month, currentCategory, item, hasData);

                    if (entity == null) {
                        details.add(new ImportDataResponse.ImportDetail(
                                i + 1, item, "", "", "跳过", "无法创建或找到实体"
                        ));
                        continue;
                    }

                    // 更新实体数据
                    boolean updated = updateEntityData(entity, year, month, currentCategory, subCategory, item,
                            value1Str, unit1Str, detail, value2Str, unit2Str);

                    if (updated) {
                        repository.save(entity);
                        String operation = entity.getRunId().contains("new") ? "新增" : "更新";
                        details.add(new ImportDataResponse.ImportDetail(
                                i + 1, item, operation + "成功", "", "成功",
                                "RUN_ID: " + entity.getRunId()
                        ));
                        successCount++;
                    } else {
                        details.add(new ImportDataResponse.ImportDetail(
                                i + 1, item, "", "", "跳过", "数据更新失败"
                        ));
                    }

                } catch (Exception e) {
                    details.add(new ImportDataResponse.ImportDetail(
                            i + 1, "处理失败", "", "", "失败",
                            "行 " + (i + 1) + " 处理错误: " + e.getMessage()
                    ));
                    failCount++;
                }
            }

            workbook.close();

            // 设置响应结果
            result.setTotalCount(totalCount);
            result.setSuccessCount(successCount);
            result.setFailCount(failCount);
            result.setDetails(details);

            response.setCode(0);
            response.setData(result);
            response.setMsg(String.format("导入完成：成功%d条，失败%d条，总计%d条", successCount, failCount, totalCount));

        } catch (IOException e) {
            return new ImportDataResponse(1, "读取文件失败: " + e.getMessage());
        } catch (Exception e) {
            return new ImportDataResponse(1, "导入过程发生错误: " + e.getMessage());
        }

        return response;
    }
    /**
     * 检查是否有有效数据
     */
    private boolean hasValidData(String value1Str, String value2Str) {
        // 检查数值字段是否至少有一个包含有效数据
        if (!isEmpty(value1Str) && isNumericValue(value1Str)) {
            return true;
        }
        if (!isEmpty(value2Str) && isNumericValue(value2Str)) {
            return true;
        }
        return false;
    }

    /**
     * 检查是否为有效的数值
     */
    private boolean isNumericValue(String value) {
        if (value == null || value.trim().isEmpty()) {
            return false;
        }

        String cleanedValue = value.trim();

        // 处理特殊字符
        if (cleanedValue.equals("/") || cleanedValue.equals("-") || cleanedValue.equals("")) {
            return false;
        }

        // 检查是否为数字（包括小数、负数、百分比）
        try {
            // 如果是百分比，去掉百分号后检查
            if (cleanedValue.endsWith("%")) {
                cleanedValue = cleanedValue.replace("%", "");
            }

            // 尝试转换为数字
            Double.parseDouble(cleanedValue);
            return true;
        } catch (NumberFormatException e) {
            // 尝试提取数字部分
            String numericPart = extractNumericPart(cleanedValue);
            return numericPart != null && !numericPart.isEmpty();
        }
    }

    /**
     * 查找或创建实体 - 优化版本
     */
    private GasStatisticsRun findOrCreateEntity(String dataType, Integer year, Integer month,
                                                String category, String item, boolean hasData) {

        // 只有有数据时才进行查找或创建
        if (!hasData) {
            return null;
        }

        // 对于输销气量（gas_usage）类型，按年月处理
        if ("gas_usage".equals(dataType)) {
            // 按年月累计：年月不为空
            if (year != null && month != null) {
                Optional<GasStatisticsRun> existing = repository.findByDataTypeAndYearAndMonthAndDataName(
                        dataType, year, month, item);
                if (existing.isPresent()) {
                    return existing.get();
                } else {
                    return createNewEntity(year, month, category, item);
                }
            }
            // 按年累计：年份不为空，月份为空
            else if (year != null && month == null) {
                Optional<GasStatisticsRun> existing = repository.findByDataTypeAndYearAndMonthIsNullAndDataName(
                        dataType, year, item);
                if (existing.isPresent()) {
                    return existing.get();
                } else {
                    return createNewEntity(year, null, category, item);
                }
            }
        }
        // 对于其他类型（exception, monitoring），年月为空
        else {
            Optional<GasStatisticsRun> existing = repository.findByDataTypeAndYearIsNullAndMonthIsNullAndDataName(
                    dataType, item);
            if (existing.isPresent()) {
                return existing.get();
            } else {
                return createNewEntity(null, null, category, item);
            }
        }

        return null;
    }

    /**
     * 创建新实体
     */
    private GasStatisticsRun createNewEntity(Integer year, Integer month, String dataCategory, String item) {
        GasStatisticsRun entity = new GasStatisticsRun();

        // 生成RUN_ID
        String runId = generateRunId(year, month, dataCategory, item);
        entity.setRunId(runId);

        // 设置基础字段
        entity.setYear(year);
        entity.setMonth(month);
        entity.setDataType(mapCategoryToDataType(dataCategory));
        entity.setDataName(truncateString(item, 32));

        return entity;
    }

    /**
     * 更新实体数据 - 优化版本
     */
    private boolean updateEntityData(GasStatisticsRun entity, Integer year, Integer month,
                                     String dataCategory, String subCategory, String item,
                                     String value1Str, String unit1Str, String detail,
                                     String value2Str, String unit2Str) {

        boolean updated = false;

        // 更新基础字段
        if (year != null && !year.equals(entity.getYear())) {
            entity.setYear(year);
            updated = true;
        }

        if (month != null ? !month.equals(entity.getMonth()) : entity.getMonth() != null) {
            entity.setMonth(month);
            updated = true;
        }

        // 更新数据类型
        String dataType = mapCategoryToDataType(dataCategory);
        if (!dataType.equals(entity.getDataType())) {
            entity.setDataType(dataType);
            updated = true;
        }

        // 更新子类别字段
        if (subCategory != null && !subCategory.equals(entity.getCategory())) {
            entity.setCategory(truncateString(subCategory, 32));
            updated = true;
        }

        // 更新数据名称
        if (!item.equals(entity.getDataName())) {
            entity.setDataName(truncateString(item, 32));
            updated = true;
        }

        // 更新数据详情
        String newDataDetail = buildDataDetail(detail);
        if (!newDataDetail.equals(entity.getDataDetail())) {
            entity.setDataDetail(newDataDetail);
            updated = true;
        }

        // 更新数值字段（只有有有效值时更新）
        if (isNumericValue(value1Str) && !value1Str.equals(entity.getValue1())) {
            entity.setValue1(truncateString(value1Str, 15));
            updated = true;
        }

        if (isNumericValue(value2Str) && !value2Str.equals(entity.getValue2())) {
            entity.setValue2(truncateString(value2Str, 15));
            updated = true;
        }

        // 更新单位字段（只有有值时更新）
        if (!isEmpty(unit1Str) && !unit1Str.equals(entity.getUnit1())) {
            entity.setUnit1(truncateString(unit1Str, 32));
            updated = true;
        }

        if (!isEmpty(unit2Str) && !unit2Str.equals(entity.getUnit2())) {
            entity.setUnit2(truncateString(unit2Str, 32));
            updated = true;
        }

        return updated;
    }

    /**
     * 构建数据详情
     */
    private String buildDataDetail( String detail) {
        StringBuilder dataDetailBuilder = new StringBuilder();



        if (!isEmpty(detail)) {

            dataDetailBuilder.append(detail.trim());
        }

        return truncateString(dataDetailBuilder.toString(), 32);
    }
    /**
     * 从字符串中提取数字部分
     */
    private String extractNumericPart(String valueStr) {
        if (valueStr == null) return null;

        StringBuilder result = new StringBuilder();
        boolean hasDecimalPoint = false;
        boolean hasNegativeSign = false;

        for (char c : valueStr.toCharArray()) {
            if (Character.isDigit(c)) {
                result.append(c);
            } else if (c == '.' && !hasDecimalPoint) {
                result.append(c);
                hasDecimalPoint = true;
            } else if (c == '-' && result.length() == 0 && !hasNegativeSign) {
                result.append(c);
                hasNegativeSign = true;
            } else if (result.length() > 0) {
                // 遇到非数字字符且已经有数字内容，停止提取
                break;
            }
        }

        return result.toString();
    }
    /**
     * 生成RUN_ID（32位）
     */
    private String generateRunId(Integer year, Integer month, String category, String item) {
        StringBuilder sb = new StringBuilder();

        // 使用年月+类别+项目的hashcode组合
        if (year != null) {
            sb.append(year);
        }
        if (month != null) {
            sb.append(String.format("%02d", month));
        }

        // 添加类别和项目的hashcode
        String base = (category != null ? category : "") + "_" + (item != null ? item : "");
        int hash = Math.abs(base.hashCode());
        sb.append(String.format("%010d", hash % 1000000000L));

        // 补全到32位
        String baseId = sb.toString();
        if (baseId.length() < 32) {
            String uuid = UUID.randomUUID().toString().replace("-", "");
            baseId = baseId + uuid.substring(0, 32 - baseId.length());
        } else if (baseId.length() > 32) {
            baseId = baseId.substring(0, 32);
        }

        return baseId;
    }

    /**
     * 更新实体
     */
    private void updateEntity(GasStatisticsRun entity, Integer year, Integer month,
                              String category, String subCategory, String item,
                              String value1, String unit1, String detail,
                              String value2, String unit2) {
        // 更新基础字段
        if (year != null) {
            entity.setYear(year);
        }
        entity.setMonth(month); // month可以为null

        // 映射数据类型
        entity.setDataType(mapCategoryToDataType(category));

        // 数据名称（截断到32字符）
        if (item != null) {
            entity.setDataName(truncateString(item, 32));
        }

        // 组合数据详情：子类别+具体情况（截断到32字符）
        StringBuilder dataDetail = new StringBuilder();
        if (!isEmpty(subCategory)) {
            dataDetail.append(subCategory.trim());
        }
        if (!isEmpty(detail)) {
            if (dataDetail.length() > 0) dataDetail.append("|");
            dataDetail.append(detail.trim());
        }
        entity.setDataDetail(truncateString(dataDetail.toString(), 32));

        // 更新数值字段（截断到15字符）
        entity.setValue1(truncateString(value1, 15));
        entity.setValue2(truncateString(value2, 15));

        // 更新单位字段（截断到4字符）
        entity.setUnit1(truncateString(unit1, 32));
        entity.setUnit2(truncateString(unit2, 32));
    }

    /**
     * 创建新实体
     */
    private GasStatisticsRun createNewEntity(String runId, Integer year, Integer month,
                                             String category, String subCategory, String item,
                                             String value1, String unit1, String detail,
                                             String value2, String unit2) {
        GasStatisticsRun entity = new GasStatisticsRun();

        entity.setRunId(runId);
        entity.setYear(year != null ? year : getCurrentYear());
        entity.setMonth(month);
        entity.setDataType(mapCategoryToDataType(category));
        entity.setDataName(truncateString(item, 32));

        // 组合数据详情
        StringBuilder dataDetail = new StringBuilder();
        if (!isEmpty(subCategory)) {
            dataDetail.append(subCategory.trim());
        }
        if (!isEmpty(detail)) {
            if (dataDetail.length() > 0) dataDetail.append("|");
            dataDetail.append(detail.trim());
        }
        entity.setDataDetail(truncateString(dataDetail.toString(), 32));

        // 设置数值和单位（确保不超过字段长度）
        entity.setValue1(truncateString(value1, 15));
        entity.setUnit1(truncateString(unit1, 32));
        entity.setValue2(truncateString(value2, 15));
        entity.setUnit2(truncateString(unit2, 32));

        return entity;
    }

    /**
     * 映射数据类别
     */
    private String mapCategoryToDataType(String category) {
        if (category == null) return "other";
        switch (category) {
            case "输销气量": return "gas_usage";
            case "输配异常": return "exception";
            case "风险监测": return "monitoring";
            default: return "other";
        }
    }

    /**
     * 字符串截断
     */
    private String truncateString(String str, int maxLength) {
        if (str == null) return null;
        if (str.length() <= maxLength) return str;
        return str.substring(0, maxLength);
    }

    /**
     * 检查字符串是否为空
     */
    private boolean isEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }
    /**
     * 解析整数
     */
    private Integer parseInteger(String str) {
        if (str == null || str.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(str.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * 获取单元格值
     */
    private String getCellValue(Cell cell) {
        if (cell == null) {
            return null;
        }

        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    double value = cell.getNumericCellValue();
                    // 如果是整数，显示为整数；否则显示为小数（保留2位）
                    if (value == Math.floor(value)) {
                        return String.valueOf((int) value);
                    } else {
                        return String.format("%.2f", value);
                    }
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try {
                    // 尝试获取公式计算后的数值
                    return String.valueOf(cell.getNumericCellValue());
                } catch (Exception e) {
                    try {
                        return cell.getStringCellValue();
                    } catch (Exception ex) {
                        return "";
                    }
                }
            case BLANK:
                return "";
            default:
                return "";
        }
    }
    /**
     * 构建包含年月的数据名称
     */
    private String buildDataNameWithYearMonth(Integer year, Integer month, String category, String subCategory, String item) {
        StringBuilder sb = new StringBuilder();

        if (year != null) {
            sb.append(year);
        }
        if (month != null) {
            if (sb.length() > 0) sb.append("_");
            sb.append(String.format("%02d", month));
        }
        if (category != null && !category.trim().isEmpty()) {
            if (sb.length() > 0) sb.append("_");
            sb.append(category.trim());
        }
        if (subCategory != null && !subCategory.trim().isEmpty()) {
            if (sb.length() > 0) sb.append("_");
            sb.append(subCategory.trim());
        }
        if (item != null && !item.trim().isEmpty()) {
            if (sb.length() > 0) sb.append("_");
            sb.append(item.trim());
        }
        return sb.toString();
    }
    /**
     * 解析数值字符串
     */
    private BigDecimal parseValue(String valueStr) {
        if (valueStr == null || valueStr.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }

        // 处理特殊字符
        if (valueStr.equals("/") || valueStr.equals("-")) {
            return BigDecimal.ZERO;
        }

        try {
            // 提取数字部分
            String numericValue = extractNumericValue(valueStr);
            if (numericValue != null && !numericValue.isEmpty()) {
                return new BigDecimal(numericValue);
            }
            return BigDecimal.ZERO;
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }



    private Integer getCurrentYear() {
        return java.time.Year.now().getValue();
    }

    private Integer getCurrentMonth() {
        return java.time.LocalDate.now().getMonthValue();
    }

    private String buildDataName(String category, String subCategory, String item) {
        StringBuilder sb = new StringBuilder();
        if (category != null && !category.trim().isEmpty()) {
            sb.append(category.trim());
        }
        if (subCategory != null && !subCategory.trim().isEmpty()) {
            if (sb.length() > 0) sb.append("_");
            sb.append(subCategory.trim());
        }
        if (item != null && !item.trim().isEmpty()) {
            if (sb.length() > 0) sb.append("_");
            sb.append(item.trim());
        }
        return sb.toString();
    }

    private String extractNumericValue(String valueStr) {
        if (valueStr == null) return null;
        valueStr = valueStr.replace(",", "").replace(" ", "");
        StringBuilder result = new StringBuilder();
        boolean hasDot = false;
        for (char c : valueStr.toCharArray()) {
            if (Character.isDigit(c) || c == '.') {
                if (c == '.') {
                    if (hasDot) break;
                    hasDot = true;
                }
                result.append(c);
            } else if (c == '-') {
                result.append(c);
            } else if (result.length() > 0) {
                break;
            }
        }
        return result.toString();
    }

    /**
     * 生成32位UUID
     */
    private String generateUUID() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 32);
    }

    private String getCellStringValue(Cell cell) {
        if (cell == null) return null;
        switch (cell.getCellType()) {
            case STRING: return cell.getStringCellValue().trim();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    BigDecimal bd = BigDecimal.valueOf(cell.getNumericCellValue());
                    return bd.toPlainString();
                }
            case BOOLEAN: return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try {
                    return String.valueOf(cell.getNumericCellValue());
                } catch (Exception e) {
                    return cell.getStringCellValue();
                }
            default: return "";
        }
    }

    // 样式创建辅助方法保持不变
    private void createCell(Row row, int column, String value, CellStyle style) {
        Cell cell = row.createCell(column);
        cell.setCellValue(value);
        if (style != null) cell.setCellStyle(style);
    }

    private void createMergedCell(Sheet sheet, Row row, int firstCol, int lastCol, String value, CellStyle style) {
        sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(row.getRowNum(), row.getRowNum(), firstCol, lastCol));
        Cell cell = row.createCell(firstCol);
        cell.setCellValue(value);
        if (style != null) cell.setCellStyle(style);
    }

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 12);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        setBorder(style);
        setBackgroundColor(style, IndexedColors.GREY_25_PERCENT);
        return style;
    }

    private CellStyle createCategoryStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.LEFT);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        setBorder(style);
        setBackgroundColor(style, IndexedColors.PALE_BLUE);
        return style;
    }

    private CellStyle createSubCategoryStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setAlignment(HorizontalAlignment.LEFT);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        setBorder(style);
        setBackgroundColor(style, IndexedColors.LIGHT_YELLOW);
        return style;
    }

    private CellStyle createDataStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setAlignment(HorizontalAlignment.LEFT);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        setBorder(style);
        return style;
    }

    private CellStyle createCenterStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        setBorder(style);
        return style;
    }

    private void setBorder(CellStyle style) {
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
    }

    private void setBackgroundColor(CellStyle style, IndexedColors color) {
        style.setFillForegroundColor(color.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
    }

    // 更新TemplateRow内部类以支持八列
    // 修复TemplateRow类中的year和month字段
    public static class TemplateRow {
        private int index;
        private String category;
        private String subCategory;
        private Integer year;  // 改为Integer类型
        private Integer month; // 改为Integer类型
        private String item;
        private String value1;
        private String unit1;
        private String detail;
        private String value2;
        private String unit2;

        public TemplateRow() {}

        public TemplateRow(int index, String category, String subCategory, Integer year, Integer month, String item,
                           String value1, String unit1, String detail, String value2, String unit2) {
            this.index = index;
            this.category = category;
            this.subCategory = subCategory;
            this.year = year;
            this.month = month;
            this.item = item;
            this.value1 = value1;
            this.unit1 = unit1;
            this.detail = detail;
            this.value2 = value2;
            this.unit2 = unit2;
        }

        // Getter和Setter方法
        public int getIndex() { return index; }
        public void setIndex(int index) { this.index = index; }

        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }

        public String getSubCategory() { return subCategory; }
        public void setSubCategory(String subCategory) { this.subCategory = subCategory; }

        public Integer getYear() { return year; }  // 返回Integer
        public void setYear(Integer year) { this.year = year; }  // 参数为Integer

        public Integer getMonth() { return month; } // 返回Integer
        public void setMonth(Integer month) { this.month = month; } // 参数为Integer

        public String getItem() { return item; }
        public void setItem(String item) { this.item = item; }

        public String getValue1() { return value1; }
        public void setValue1(String value1) { this.value1 = value1; }

        public String getUnit1() { return unit1; }
        public void setUnit1(String unit1) { this.unit1 = unit1; }

        public String getDetail() { return detail; }
        public void setDetail(String detail) { this.detail = detail; }

        public String getValue2() { return value2; }
        public void setValue2(String value2) { this.value2 = value2; }

        public String getUnit2() { return unit2; }
        public void setUnit2(String unit2) { this.unit2 = unit2; }
    }
}