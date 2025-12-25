package GasUnit.service;

import GasUnit.DTO.RunDataResponse;
import GasUnit.DTO.UpdateRunDataRequest;
import GasUnit.DTO.UpdateRunDataResponse;
//import com.example.demo.DTO.*;
import GasUnit.entity.GasStatisticsRun;
import GasUnit.repository.GasStatisticsRunRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;
import java.util.function.Consumer;

@Service
public class GasStatisticsRunService {

    @Autowired
    private GasStatisticsRunRepository repository;

    public RunDataResponse getRunData() {
        RunDataResponse response = new RunDataResponse();
        RunDataResponse.DataDTO dataDTO = new RunDataResponse.DataDTO();

        try {
            // 获取用气数据（gas_usage）并分别处理按年月和按年累计的数据
            List<GasStatisticsRun> gasUsageEntities = repository.findByDataType("gas_usage");

            // 按年月累计的数据（category包含"按年月"）
            List<RunDataResponse.GasUsageData> monthlyGasUsageData = buildGasUsageDataByMonth(gasUsageEntities);

            // 按年累计的数据（category包含"按年累计"）
            List<RunDataResponse.GasUsageData> yearlyGasUsageData = buildGasUsageDataByYear(gasUsageEntities);

            // 获取异常数据（exception）
            List<GasStatisticsRun> exceptionEntities = repository.findByDataType("exception");
            RunDataResponse.ExceptionsData exceptionsData = buildExceptionsData(exceptionEntities);

            // 获取监测数据（monitoring）
            List<GasStatisticsRun> monitoringEntities = repository.findByDataType("monitoring");
            RunDataResponse.MonitoringData monitoringData = buildMonitoringData(monitoringEntities);

            // 设置到DTO中 - 分为两个分类
            dataDTO.setGasUsageMonth(monthlyGasUsageData);  // 按年月累计
            dataDTO.setGasUsageYear(yearlyGasUsageData);    // 按年累计
            dataDTO.setExceptions(exceptionsData);
            dataDTO.setMonitoring(monitoringData);

            response.setCode(0);
            response.setData(dataDTO);
            response.setMsg("成功");

        } catch (Exception e) {
            response.setCode(500);
            response.setMsg("获取数据失败: " + e.getMessage());
        }

        return response;
    }

    /**
     * 对gas_usage数据按年月分组构建列表（按年月累计数据）
     */
    private List<RunDataResponse.GasUsageData> buildGasUsageDataByMonth(List<GasStatisticsRun> entities) {
        if (entities == null || entities.isEmpty()) {
            return java.util.Collections.emptyList();
        }

        // 按年月分组，只处理category包含"按年月"的记录
        Map<String, List<GasStatisticsRun>> groupedByMonth = entities.stream()
                .filter(entity -> entity.getYear() != null && entity.getMonth() != null)
                .filter(entity -> isMonthlyCategory(entity.getCategory())) // 按年月累计的数据
                .collect(Collectors.groupingBy(entity ->
                        entity.getYear() + "-" + String.format("%02d", entity.getMonth())
                ));

        // 为每个年月组构建GasUsageData对象
        return groupedByMonth.entrySet().stream()
                .map(entry -> {
                    String yearMonth = entry.getKey();
                    List<GasStatisticsRun> monthEntities = entry.getValue();

                    RunDataResponse.GasUsageData gasUsageData = new RunDataResponse.GasUsageData();

                    // 解析年月
                    String[] parts = yearMonth.split("-");
                    try {
                        gasUsageData.setYear(Integer.parseInt(parts[0]));
                        gasUsageData.setMonth(Integer.parseInt(parts[1]));
                    } catch (NumberFormatException e) {
                        return null;
                    }

                    // 转换items
                    List<RunDataResponse.DataItem> items = monthEntities.stream()
                            .map(this::convertToDataItem)
                            .collect(Collectors.toList());
                    gasUsageData.setItems(items);

                    return gasUsageData;
                })
                .filter(data -> data != null)
                .sorted((d1, d2) -> {
                    // 按年月倒序排列，最新的在前
                    int yearCompare = d2.getYear().compareTo(d1.getYear());
                    if (yearCompare != 0) return yearCompare;
                    return d2.getMonth().compareTo(d1.getMonth());
                })
                .collect(Collectors.toList());
    }

    /**
     * 对gas_usage数据按年分组构建列表（按年累计数据）
     */
    private List<RunDataResponse.GasUsageData> buildGasUsageDataByYear(List<GasStatisticsRun> entities) {
        if (entities == null || entities.isEmpty()) {
            return java.util.Collections.emptyList();
        }

        // 按年分组，只处理category包含"按年累计"的记录
        Map<Integer, List<GasStatisticsRun>> groupedByYear = entities.stream()
                .filter(entity -> entity.getYear() != null)
                .filter(entity -> isYearlyCategory(entity.getCategory())) // 按年累计的数据
                .collect(Collectors.groupingBy(GasStatisticsRun::getYear));

        // 为每个年组构建GasUsageData对象
        return groupedByYear.entrySet().stream()
                .map(entry -> {
                    Integer year = entry.getKey();
                    List<GasStatisticsRun> yearEntities = entry.getValue();

                    RunDataResponse.GasUsageData gasUsageData = new RunDataResponse.GasUsageData();
                    gasUsageData.setYear(year);
                    gasUsageData.setMonth(null); // 按年累计数据，月份为null

                    // 转换items
                    List<RunDataResponse.DataItem> items = yearEntities.stream()
                            .map(this::convertToDataItem)
                            .collect(Collectors.toList());
                    gasUsageData.setItems(items);

                    return gasUsageData;
                })
                .sorted((d1, d2) -> {
                    // 按年倒序排列，最新的在前
                    return d2.getYear().compareTo(d1.getYear());
                })
                .collect(Collectors.toList());
    }

    /**
     * 判断是否为按年月累计的数据
     */
    private boolean isMonthlyCategory(String category) {
        if (category == null) return false;
        return category.contains("按年月") || category.contains("年月");
    }

    /**
     * 判断是否为按年累计的数据
     */
    private boolean isYearlyCategory(String category) {
        if (category == null) return false;
        return category.contains("按年累计") || category.contains("年累计");
    }

    /**
     * 对exception数据构建数据
     */
    private RunDataResponse.ExceptionsData buildExceptionsData(List<GasStatisticsRun> entities) {
        RunDataResponse.ExceptionsData exceptionsData = new RunDataResponse.ExceptionsData();

        // exception和monitoring的年月为null
        exceptionsData.setYear(null);
        exceptionsData.setMonth(null);

        List<RunDataResponse.DataItem> items = entities.stream()
                .map(this::convertToDataItem)
                .collect(Collectors.toList());
        exceptionsData.setItems(items);

        return exceptionsData;
    }

    /**
     * 对monitoring数据构建数据
     */
    private RunDataResponse.MonitoringData buildMonitoringData(List<GasStatisticsRun> entities) {
        RunDataResponse.MonitoringData monitoringData = new RunDataResponse.MonitoringData();

        // exception和monitoring的年月为null
        monitoringData.setYear(null);
        monitoringData.setMonth(null);

        List<RunDataResponse.DataItem> items = entities.stream()
                .map(this::convertToDataItem)
                .collect(Collectors.toList());
        monitoringData.setItems(items);

        return monitoringData;
    }

    /**
     * 转换实体为DataItem
     */
    private RunDataResponse.DataItem convertToDataItem(GasStatisticsRun entity) {
        RunDataResponse.DataItem dataItem = new RunDataResponse.DataItem();
        dataItem.setRunId(entity.getRunId());
        dataItem.setDataType(entity.getDataType());
        dataItem.setDataName(entity.getDataName());
        dataItem.setDataDetail(entity.getDataDetail());
        dataItem.setCategory(entity.getCategory()); // 添加category字段

        // 处理数值字段转换
        if (entity.getValue1() != null && !entity.getValue1().trim().isEmpty()) {
            try {
                dataItem.setValue1(parseStringToDouble(entity.getValue1()));
            } catch (NumberFormatException e) {
                dataItem.setValue1(null);
            }
        } else {
            dataItem.setValue1(null);
        }

        if (entity.getValue2() != null && !entity.getValue2().trim().isEmpty()) {
            try {
                dataItem.setValue2(parseStringToDouble(entity.getValue2()));
            } catch (NumberFormatException e) {
                dataItem.setValue2(null);
            }
        } else {
            dataItem.setValue2(null);
        }

        dataItem.setUnit1(entity.getUnit1());
        dataItem.setUnit2(entity.getUnit2());

        return dataItem;
    }

    /**
     * 将字符串转换为Double
     */
    private Double parseStringToDouble(String valueStr) {
        if (valueStr == null || valueStr.trim().isEmpty()) {
            return null;
        }

        try {
            String cleanedValue = valueStr.replace(",", "").replace(" ", "").trim();

            if (cleanedValue.equals("/") || cleanedValue.equals("-") || cleanedValue.equals("")) {
                return null;
            }

            if (cleanedValue.endsWith("%")) {
                cleanedValue = cleanedValue.replace("%", "");
                double value = Double.parseDouble(cleanedValue);
                return value / 100.0;
            }

            return Double.parseDouble(cleanedValue);
        } catch (NumberFormatException e) {
            String numericPart = extractNumericPart(valueStr);
            if (numericPart != null && !numericPart.isEmpty()) {
                return Double.parseDouble(numericPart);
            }
            return null;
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
                break;
            }
        }

        return result.toString();
    }

    @Transactional
    public UpdateRunDataResponse updateRunData(UpdateRunDataRequest request) {
        try {
            // 参数验证
            if (request.getRunId() == null || request.getRunId().trim().isEmpty()) {
                return new UpdateRunDataResponse(3, "runId不能为空");
            }

            if (request.getYear() != null && (request.getYear() < 1900 || request.getYear() > 2100)) {
                return new UpdateRunDataResponse(4, "年份格式不正确");
            }
            if (request.getMonth() != null && (request.getMonth() < 1 || request.getMonth() > 12)) {
                return new UpdateRunDataResponse(5, "月份格式不正确");
            }

            // 根据runId查找数据
            Optional<GasStatisticsRun> optionalEntity = repository.findById(request.getRunId());

            if (!optionalEntity.isPresent()) {
                return new UpdateRunDataResponse(1, "未找到对应的数据，runId: " + request.getRunId());
            }

            // 更新所有字段
            GasStatisticsRun entity = optionalEntity.get();

            // 更新基础信息
            updateFieldIfNotNull(request.getYear(), entity::setYear);
            updateFieldIfNotNull(request.getMonth(), entity::setMonth);
            updateFieldIfNotNull(request.getDataName(), entity::setDataName);
            updateFieldIfNotNull(request.getDataDetail(), entity::setDataDetail);
            updateFieldIfNotNull(request.getDataType(), entity::setDataType);
            updateFieldIfNotNull(request.getCategory(), entity::setCategory); // 更新category字段

            // 更新数值字段
            if (request.getValue1() != null) {
                entity.setValue1(String.valueOf(request.getValue1()));
            }
            if (request.getValue2() != null) {
                entity.setValue2(String.valueOf(request.getValue2()));
            }

            // 更新单位字段
            updateFieldIfNotNull(request.getUnit1(), entity::setUnit1);
            updateFieldIfNotNull(request.getUnit2(), entity::setUnit2);

            // 保存更新
            repository.save(entity);

            return new UpdateRunDataResponse(0, "更新成功", entity);

        } catch (Exception e) {
            e.printStackTrace();
            return new UpdateRunDataResponse(2, "更新失败: " + e.getMessage());
        }
    }

    // 辅助方法
    private <T> void updateFieldIfNotNull(T newValue, Consumer<T> setter) {
        if (newValue != null) {
            setter.accept(newValue);
        }
    }

    @Transactional
    public UpdateRunDataResponse batchUpdateRunData(List<UpdateRunDataRequest> requests) {
        try {
            // 参数验证
            if (requests == null || requests.isEmpty()) {
                return new UpdateRunDataResponse(6, "更新数据列表不能为空");
            }

            List<GasStatisticsRun> entitiesToSave = new ArrayList<>();
            int updateCount = 0;
            int insertCount = 0;

            for (UpdateRunDataRequest request : requests) {
                try {
                    //
                    System.out.println("Category: " + requests.get(0).getCategory());
                    if (request.getRunId() == null || request.getRunId().trim().isEmpty()) {
                        // 新增数据验证
                        if (request.getDataType() == null || request.getDataType().trim().isEmpty()) {
                            throw new RuntimeException("新增数据时，数据类型(dataType)不能为空");
                        }
                        if (request.getDataName() == null || request.getDataName().trim().isEmpty()) {
                            throw new RuntimeException("新增数据时，数据名称(dataName)不能为空");
                        }
                        if (request.getCategory() != null || request.getCategory().trim().isEmpty()) {
                            throw new RuntimeException("新增数据时，数据类型(category)不能为空");
                        }
                    }

                    if (request.getYear() != null && (request.getYear() < 1900 || request.getYear() > 2100)) {
                        throw new RuntimeException("年份格式不正确: " + request.getYear());
                    }
                    if (request.getMonth() != null && (request.getMonth() < 1 || request.getMonth() > 12)) {
                        throw new RuntimeException("月份格式不正确: " + request.getMonth());
                    }


                    GasStatisticsRun entity = null;

                    // ✅ 关键修改：模仿Excel导入服务的查询逻辑
                    if (request.getRunId() != null && !request.getRunId().trim().isEmpty()) {
                        // 方式1：优先通过RUN_ID查询
                        Optional<GasStatisticsRun> existingById = repository.findByRunId(request.getRunId());
                        if (existingById.isPresent()) {
                            entity = existingById.get();
                        }
                    }

                    // 方式2：如果通过RUN_ID没找到，通过组合条件查询（模仿Excel导入）
                    if (entity == null) {
                        entity = findExistingEntityByConditions(request);
                    }

                    if (entity != null) {
                        // 更新已存在的实体
                        updateEntityFromRequest(request, entity);
                        updateCount++;
                    } else {
                        // 创建新实体
                        entity = createNewEntityFromRequest(request);
                        insertCount++;
                    }

                    entitiesToSave.add(entity);

                } catch (Exception e) {
                    throw new RuntimeException("处理请求失败: " + e.getMessage());
                }
            }

            // 批量保存
            if (!entitiesToSave.isEmpty()) {
                repository.saveAll(entitiesToSave);
            }

            String resultMsg = String.format("批量操作成功，更新%d条数据，插入%d条数据", updateCount, insertCount);
            return new UpdateRunDataResponse(0, resultMsg, null);

        } catch (Exception e) {
            e.printStackTrace();
            return new UpdateRunDataResponse(2, "批量操作失败: " + e.getMessage());
        }
    }

    /**
     * ✅ 关键新增：模仿Excel导入服务的查询逻辑
     */
    private GasStatisticsRun findExistingEntityByConditions(UpdateRunDataRequest request) {
        String dataType = request.getDataType();
        Integer year = request.getYear();
        Integer month = request.getMonth();
        String dataName = request.getDataName();

        if (dataType == null || dataName == null) {
            return null;
        }

        try {
            // 对于输销气量（gas_usage）类型，按年月处理
            if ("gas_usage".equals(dataType)) {
                // 按年月累计：年月不为空
                if (year != null && month != null) {
                    Optional<GasStatisticsRun> existing = repository.findByDataTypeAndYearAndMonthAndDataName(
                            dataType, year, month, dataName);
                    if (existing.isPresent()) {
                        return existing.get();
                    }
                }
                // 按年累计：年份不为空，月份为空
                else if (year != null && month == null) {
                    Optional<GasStatisticsRun> existing = repository.findByDataTypeAndYearAndMonthIsNullAndDataName(
                            dataType, year, dataName);
                    if (existing.isPresent()) {
                        return existing.get();
                    }
                }
            }
            // 对于其他类型（exception, monitoring），年月为空
            else {
                Optional<GasStatisticsRun> existing = repository.findByDataTypeAndYearIsNullAndMonthIsNullAndDataName(
                        dataType, dataName);
                if (existing.isPresent()) {
                    return existing.get();
                }
            }
        } catch (Exception e) {
            // 查询出错，返回null表示没找到
        }

        return null;
    }

    /**
     * 创建新实体 - 确保与Excel导入服务一致
     */
    private GasStatisticsRun createNewEntityFromRequest(UpdateRunDataRequest request) {
        GasStatisticsRun entity = new GasStatisticsRun();

        // ✅ 关键：使用与Excel导入服务相同的RUN_ID生成逻辑
//        String runId = generateRunIdForRequest(request);
        entity.setRunId(request.getRunId());

        // 设置基础字段
        entity.setYear(request.getYear());
        entity.setMonth(request.getMonth());
        entity.setCategory(request.getCategory());
        entity.setDataType(request.getDataType());
        entity.setDataName(request.getDataName());
        entity.setDataDetail(request.getDataDetail());

        // 设置数值字段
        if (request.getValue1() != null) {
            entity.setValue1(request.getValue1().toString());
        } else {
            entity.setValue1(null);
        }

        if (request.getValue2() != null) {
            entity.setValue2(request.getValue2().toString());
        } else {
            entity.setValue2(null);
        }

        // 设置单位字段
        entity.setUnit1(request.getUnit1());
        entity.setUnit2(request.getUnit2());

        return entity;
    }

    /**
     * RUN_ID生成逻辑 - 与Excel导入服务保持一致
     */
    private String generateRunIdForRequest(UpdateRunDataRequest request) {
        StringBuilder sb = new StringBuilder();

        // 使用年月+类别+项目的hashcode组合（与Excel导入服务相同）
        if (request.getYear() != null) {
            sb.append(request.getYear());
        }
        if (request.getMonth() != null) {
            sb.append(String.format("%02d", request.getMonth()));
        }

        String base = (request.getCategory() != null ? request.getCategory() : "") + "_" +
                (request.getDataName() != null ? request.getDataName() : "");
        int hash = Math.abs(base.hashCode());
        sb.append(String.format("%010d", hash % 1000000000L));

        // 补全到32位（与Excel导入服务相同）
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
     * 根据请求更新实体字段（辅助方法）- 保持不变
     */
    private void updateEntityFromRequest(UpdateRunDataRequest request, GasStatisticsRun entity) {
        updateFieldIfNotNull(request.getYear(), entity::setYear);
        updateFieldIfNotNull(request.getMonth(), entity::setMonth);
        updateFieldIfNotNull(request.getDataName(), entity::setDataName);
        updateFieldIfNotNull(request.getDataDetail(), entity::setDataDetail);
        updateFieldIfNotNull(request.getDataType(), entity::setDataType);
        updateFieldIfNotNull(request.getCategory(), entity::setCategory);

        // 更新数值字段
        if (request.getValue1() != null) {
            entity.setValue1(String.valueOf(request.getValue1()));
        }
        if (request.getValue2() != null) {
            entity.setValue2(String.valueOf(request.getValue2()));
        }

        updateFieldIfNotNull(request.getUnit1(), entity::setUnit1);
        updateFieldIfNotNull(request.getUnit2(), entity::setUnit2);
    }

}