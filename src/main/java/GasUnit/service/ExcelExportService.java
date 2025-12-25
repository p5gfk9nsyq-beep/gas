package GasUnit.service;


import GasUnit.DTO.ImportDataResponse;
import GasUnit.entity.GasStatisticsBasic;
import GasUnit.repository.GasStatisticsBasicRepository;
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
public class ExcelExportService {
    @Autowired
    private GasStatisticsBasicRepository repository;

    public ResponseEntity<Resource> exportTemplate() throws IOException {
        // 创建工作簿
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("燃气基本情况模板");

        // 设置列宽
        sheet.setColumnWidth(0, 8 * 256);    // 序号列
        sheet.setColumnWidth(1, 20 * 256);   // 大类列
        sheet.setColumnWidth(2, 20 * 256);   // 子类列
        sheet.setColumnWidth(3, 30 * 256);   // 具体内容列
        sheet.setColumnWidth(4, 20 * 256);   // 数据列
        sheet.setColumnWidth(5, 15 * 256);   // 单位列

        // 创建样式
        CellStyle headerStyle = createHeaderStyle(workbook);
        CellStyle categoryStyle = createCategoryStyle(workbook);
        CellStyle subCategoryStyle = createSubCategoryStyle(workbook);
        CellStyle dataStyle = createDataStyle(workbook);
        CellStyle centerStyle = createCenterStyle(workbook);

        // 创建标题行
        int currentRow = 0;
        Row titleRow = sheet.createRow(currentRow++);
        createMergedCell(sheet, titleRow, 0, 5, "燃气基本情况统计表", headerStyle);

        Row headerRow = sheet.createRow(currentRow++);
        createCell(headerRow, 0, "序号", headerStyle);
        createCell(headerRow, 1, "基本情况", headerStyle);
        createCell(headerRow, 2, "分类", headerStyle);
        createCell(headerRow, 3, "具体内容", headerStyle);
        createCell(headerRow, 4, "数据", headerStyle);
        createCell(headerRow, 5, "单位", headerStyle);

        // 创建数据行
        List<TemplateRow> templateData = createTemplateData();

        for (TemplateRow rowData : templateData) {
            Row row = sheet.createRow(currentRow++);

            // 序号
            if (rowData.getIndex() != 0) {
                createCell(row, 0, String.valueOf(rowData.getIndex()), centerStyle);
            }

            // 基本情况
            if (rowData.getBasicCategory() != null && !rowData.getBasicCategory().isEmpty()) {
                CellStyle style = rowData.getBasicCategory().contains("输配管道") ||
                        rowData.getBasicCategory().contains("燃气站场") ||
                        rowData.getBasicCategory().contains("附属设施") ?
                        categoryStyle : subCategoryStyle;
                createCell(row, 1, rowData.getBasicCategory(), style);
            }

            // 分类
            if (rowData.getSubCategory() != null) {
                createCell(row, 2, rowData.getSubCategory(), subCategoryStyle);
            }

            // 具体内容
            if (rowData.getContent() != null) {
                createCell(row, 3, rowData.getContent(), dataStyle);
            }

            // 数据（留空，用于填写）
            createCell(row, 4, "", dataStyle);

            // 单位
            if (rowData.getUnit() != null) {
                createCell(row, 5, rowData.getUnit(), dataStyle);
            }
        }

        // 写入到字节数组
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();

        // 创建Resource
        ByteArrayResource resource = new ByteArrayResource(outputStream.toByteArray());

        // 设置响应头
        String filename = "燃气基本情况模板.xlsx";

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(resource);
    }

    private List<TemplateRow> createTemplateData() {
        List<TemplateRow> data = new ArrayList<>();

        // 输配管道
        data.add(new TemplateRow(1, "输配管道", "功能", "气源管道", null, "公里"));
        data.add(new TemplateRow(2, "", "", "市政管道", null, "公里"));
        data.add(new TemplateRow(4, "", "", "庭院管道", null, "公里"));

        data.add(new TemplateRow(5, "", "压力等级", "次高压以上燃气管道", null, "公里"));
        data.add(new TemplateRow(6, "", "", "中压燃气管道", null, "公里"));
        data.add(new TemplateRow(7, "", "", "低压燃气管道", null, "公里"));
        data.add(new TemplateRow(8, "", "", "输气管道", null, "公里"));

        data.add(new TemplateRow(9, "", "按材质", "钢质管道", null, "公里"));
        data.add(new TemplateRow(10, "", "", "聚乙烯管道", null, "公里"));

        data.add(new TemplateRow(11, "", "合计", "总管道长度合计", null, "公里"));

        // 燃气站场
        data.add(new TemplateRow(12, "燃气站场", "", "输配气站", null, "座"));
        data.add(new TemplateRow(13, "", "", "CNG站", null, "座"));
        data.add(new TemplateRow(14, "", "", "LNG站", null, "座"));
        data.add(new TemplateRow(15, "", "", "气源撬装柜", null, "座"));
        data.add(new TemplateRow(16, "", "合计", "站场合计", null, "座"));

        // 附属设施
//        data.add(new TemplateRow(15, "附属设施", "", "气源撬装柜", null, "个"));
        data.add(new TemplateRow(17, "附属设施", "", "阀室", null, "座"));
        data.add(new TemplateRow(18, "", "", "调压柜", null, "个"));
        data.add(new TemplateRow(19, "", "", "阴保站", null, "座"));
        data.add(new TemplateRow(20, "", "", "阀井", null, "座"));
        data.add(new TemplateRow(21, "", "", "调压箱", null, "台"));
        data.add(new TemplateRow(22, "", "", "大型穿跨越", null, "处"));
        data.add(new TemplateRow(23, "", "", "密闭空间密度", null, "处/千米"));
        data.add(new TemplateRow(24, "", "", "密闭空间总计", null, "万处"));

        return data;
    }

    private void createCell(Row row, int column, String value, CellStyle style) {
        Cell cell = row.createCell(column);
        cell.setCellValue(value);
        if (style != null) {
            cell.setCellStyle(style);
        }
    }

    private void createMergedCell(Sheet sheet, Row row, int firstCol, int lastCol, String value, CellStyle style) {
        // 创建合并单元格
        sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(
                row.getRowNum(), row.getRowNum(), firstCol, lastCol
        ));

        Cell cell = row.createCell(firstCol);
        cell.setCellValue(value);
        if (style != null) {
            cell.setCellStyle(style);
        }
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

    // 内部类，用于存储模板行数据
    public static class TemplateRow {
        private int index;
        private String basicCategory;
        private String subCategory;
        private String content;
        private String unit;

        public TemplateRow() {}

        public TemplateRow(int index, String basicCategory, String subCategory,
                           String content, String value, String unit) {
            this.index = index;
            this.basicCategory = basicCategory;
            this.subCategory = subCategory;
            this.content = content;
            this.unit = unit;
        }

        public int getIndex() { return index; }
        public void setIndex(int index) { this.index = index; }

        public String getBasicCategory() { return basicCategory; }
        public void setBasicCategory(String basicCategory) { this.basicCategory = basicCategory; }

        public String getSubCategory() { return subCategory; }
        public void setSubCategory(String subCategory) { this.subCategory = subCategory; }

        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }

        public String getUnit() { return unit; }
        public void setUnit(String unit) { this.unit = unit; }
    }

    /**
     * 修改后的导入Excel数据方法 - 正确处理分类层级关系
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

            // 读取Excel文件
            Workbook workbook = new XSSFWorkbook(file.getInputStream());
            Sheet sheet = workbook.getSheetAt(0);

            int totalCount = 0;
            int successCount = 0;
            int failCount = 0;

            // 用于跟踪分类层级的变量
            String lastBasicCategory = null;  // 基本情况（大类）
            String lastSubCategory = null;    // 分类（子类别）

            // 从第3行开始读取数据（跳过标题和表头）
            for (int i = 2; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                totalCount++;

                try {
                    // 读取单元格数据
                    String basicCategory = getCellStringValue(row.getCell(1)); // 基本情况（大类）
                    String subCategory = getCellStringValue(row.getCell(2));   // 分类（子类别）
                    String content = getCellStringValue(row.getCell(3));       // 具体内容
                    String valueStr = getCellStringValue(row.getCell(4));      // 数据
                    String unit = getCellStringValue(row.getCell(5));           // 单位

                    // 跳过空行（所有主要字段都为空）
                    if (isEmpty(basicCategory) && isEmpty(subCategory) && isEmpty(content)) {
                        continue;
                    }

                    // 处理分类层级关系
                    CategoryHierarchy hierarchy = processCategoryHierarchy(basicCategory, subCategory,
                            lastBasicCategory, lastSubCategory);

                    // 更新当前行的分类信息
                    basicCategory = hierarchy.currentBasicCategory;
                    subCategory = hierarchy.currentSubCategory;

                    // 更新上一行的分类信息
                    lastBasicCategory = hierarchy.lastBasicCategory;
                    lastSubCategory = hierarchy.lastSubCategory;

                    // 验证必要字段
                    if (isEmpty(content)) {
                        details.add(new ImportDataResponse.ImportDetail(
                                i + 1, "未知内容", "", "", "失败", "具体内容不能为空"
                        ));
                        failCount++;
                        continue;
                    }

                    // 检查是否有有效数据
                    boolean hasData = hasValidData(valueStr);

                    // 如果没有数据，直接跳过
                    if (!hasData) {
                        details.add(new ImportDataResponse.ImportDetail(
                                i + 1, content, "", "", "跳过", "没有有效数据，跳过"
                        ));
                        continue;
                    }

                    // 转换数值
                    BigDecimal value;
                    try {
                        value = parseValue(valueStr);
                    } catch (NumberFormatException e) {
                        details.add(new ImportDataResponse.ImportDetail(
                                i + 1, content, valueStr, unit, "失败", "数据格式错误: " + valueStr
                        ));
                        failCount++;
                        continue;
                    }

                    // 根据内容查找对应的记录
                    Optional<GasStatisticsBasic> existingRecord = repository.findByStatisticsName(content.trim());

                    if (existingRecord.isPresent()) {
                        // 更新现有记录
                        if (updateExisting != null && updateExisting) {
                            GasStatisticsBasic entity = existingRecord.get();
                            boolean updated = updateEntityData(entity, value, unit, basicCategory, subCategory, content);

                            if (updated) {
                                repository.save(entity);
                                details.add(new ImportDataResponse.ImportDetail(
                                        i + 1, content, valueStr, unit, "成功",
                                        "数据更新成功 - 分类: " + basicCategory + "/" + subCategory
                                ));
                                successCount++;
                            } else {
                                details.add(new ImportDataResponse.ImportDetail(
                                        i + 1, content, "", "", "跳过", "数据没有变化，跳过更新"
                                ));
                            }
                        } else {
                            details.add(new ImportDataResponse.ImportDetail(
                                    i + 1, content, "", "", "跳过", "记录已存在，跳过更新"
                            ));
                        }
                    } else {
                        // 创建新记录
                        GasStatisticsBasic newEntity = createNewEntity(content, value, unit, basicCategory, subCategory);
                        repository.save(newEntity);

                        details.add(new ImportDataResponse.ImportDetail(
                                i + 1, content, valueStr, unit, "成功",
                                "新记录创建成功 - 分类: " + basicCategory + "/" + subCategory
                        ));
                        successCount++;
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

            // 设置结果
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
     * 处理分类层级关系
     */
    private CategoryHierarchy processCategoryHierarchy(String currentBasicCategory, String currentSubCategory,
                                                       String lastBasicCategory, String lastSubCategory) {
        CategoryHierarchy result = new CategoryHierarchy();

        // 处理基本情况（大类）
        if (!isEmpty(currentBasicCategory)) {
            // 当前行有基本情况，更新
            result.currentBasicCategory = currentBasicCategory;
            result.lastBasicCategory = currentBasicCategory;
        } else {
            // 当前行没有基本情况，继承上一行的
            result.currentBasicCategory = lastBasicCategory;
            result.lastBasicCategory = lastBasicCategory;
        }

        // 处理分类（子类别）
        if (!isEmpty(currentSubCategory)) {
            // 当前行有分类，更新
            result.currentSubCategory = currentSubCategory;
            result.lastSubCategory = currentSubCategory;
        } else {
            // 当前行没有分类，需要判断是否继承
            if (shouldInheritSubCategory(currentBasicCategory, lastBasicCategory, currentSubCategory, lastSubCategory)) {
                // 继承上一行的分类
                result.currentSubCategory = lastSubCategory;
                result.lastSubCategory = lastSubCategory;
            } else {
                // 不继承，设为null
                result.currentSubCategory = null;
                result.lastSubCategory = null;
            }
        }

        return result;
    }

    /**
     * 判断是否应该继承子类别
     */
    private boolean shouldInheritSubCategory(String currentBasicCategory, String lastBasicCategory,
                                             String currentSubCategory, String lastSubCategory) {
        // 如果当前行有基本情况，且与上一行相同，则继承子类别
        if (!isEmpty(currentBasicCategory) && currentBasicCategory.equals(lastBasicCategory)) {
            return true;
        }

        // 如果当前行没有基本情况，但上一行有子类别，则继承
        if (isEmpty(currentBasicCategory) && !isEmpty(lastSubCategory)) {
            return true;
        }

        return false;
    }

    /**
     * 分类层级结果类
     */
    private static class CategoryHierarchy {
        String currentBasicCategory;  // 当前行的基本情况
        String currentSubCategory;    // 当前行的分类
        String lastBasicCategory;     // 更新后的上一行基本情况
        String lastSubCategory;       // 更新后的上一行分类
    }

    /**
     * 创建新实体 - 简化管道类型处理
     */
    private GasStatisticsBasic createNewEntity(String content, BigDecimal value, String unit,
                                               String basicCategory, String subCategory) {
        GasStatisticsBasic entity = new GasStatisticsBasic();

        // 生成基本ID
        entity.setBasicId(generateBasicId());

        // 设置统计名称
        entity.setStatisticsName(content.trim());

        // 设置数值
        entity.setValue(value);

        // 设置单位
        entity.setUnitName(unit != null && !unit.trim().isEmpty() ? unit.trim() : "个");

        // 设置统计类型
        entity.setStatisticsType(determineStatisticsType(basicCategory, subCategory, content));

        // 设置管道类型（简化为三类）
        String pipelineType = determinePipelineType(basicCategory, subCategory, content);
        if (pipelineType != null) {
            entity.setPipelineType(pipelineType);
        }

        return entity;
    }

    /**
     * 更新实体数据 - 简化管道类型处理
     */
    private boolean updateEntityData(GasStatisticsBasic entity, BigDecimal value, String unit,
                                     String basicCategory, String subCategory, String content) {
        boolean updated = false;

        // 更新数值字段
        if (value != null && !value.equals(entity.getValue())) {
            entity.setValue(value);
            updated = true;
        }

        // 更新单位字段
        if (!isEmpty(unit) && !unit.equals(entity.getUnitName())) {
            entity.setUnitName(unit.trim());
            updated = true;
        }

        // 更新统计类型
        String statisticsType = determineStatisticsType(basicCategory, subCategory, content);
        if (!statisticsType.equals(entity.getStatisticsType())) {
            entity.setStatisticsType(statisticsType);
            updated = true;
        }

        // 更新管道类型（简化为三类）
        String pipelineType = determinePipelineType(basicCategory, subCategory, content);
        if (pipelineType != null && !pipelineType.equals(entity.getPipelineType())) {
            entity.setPipelineType(pipelineType);
            updated = true;
        }

        return updated;
    }
    /**
     * 根据内容确定统计类型
     */
    private String determineStatisticsType(String basicCategory, String subCategory, String content) {
        // 优先使用基本情况判断
        if (!isEmpty(basicCategory)) {
            if (basicCategory.contains("输配管道") || basicCategory.contains("管道")) {
                return "pipeline";
            } else if (basicCategory.contains("燃气站场") || basicCategory.contains("站场")) {
                return "station";
            } else if (basicCategory.contains("附属设施") || basicCategory.contains("设施")) {
                return "facility";
            }
        }

        // 其次使用分类判断
        if (!isEmpty(subCategory)) {
            if (subCategory.contains("功能") || subCategory.contains("压力") || subCategory.contains("材质")) {
                return "pipeline";
            }
        }

        // 最后使用内容判断
        if (content.contains("管道")) {
            return "pipeline";
        } else if (content.contains("站") || content.contains("CNG") || content.contains("LNG")) {
            return "station";
        } else if (content.contains("柜") || content.contains("阀") || content.contains("箱") ||
                content.contains("跨越") || content.contains("空间")) {
            return "facility";
        } else {
            return "other";
        }
    }

    /**
     * 修改后的管道类型确定方法 - 简化为三类
     */
    private String determinePipelineType(String basicCategory, String subCategory, String content) {
        // 优先使用分类判断
        if (!isEmpty(subCategory)) {
            if (subCategory.contains("功能")) {
                return "function";
            } else if (subCategory.contains("压力等级")) {
                return "pressure";
            } else if (subCategory.contains("按材质")) {
                return "material";
            }
        }

        // 如果分类为空，根据内容推断分类
        if (isEmpty(subCategory)) {
            // 功能相关的内容
            if (content.contains("气源") || content.contains("市政") || content.contains("庭院")) {
                return "function";
            }
            // 压力等级相关的内容
            else if (content.contains("次高压") || content.contains("中压") || content.contains("低压")) {
                return "pressure";
            }
            // 材质相关的内容
            else if (content.contains("钢质") || content.contains("聚乙烯")) {
                return "material";
            }
        }

        // 默认返回null
        return null;
    }
    /**
     * 获取单元格字符串值
     */
    private String getCellStringValue(Cell cell) {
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
                    return BigDecimal.valueOf(cell.getNumericCellValue()).toString();
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return "";
        }
    }
    /**
     * 检查是否有有效数据
     */
    private boolean hasValidData(String value1Str) {
        // 检查数值字段是否至少有一个包含有效数据
        if (!isEmpty(value1Str) && isNumericValue(value1Str)) {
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
     * 检查字符串是否为空
     */
    private boolean isEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }


    /**
     * 生成基本ID
     */
    private String generateBasicId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 32);
    }
}