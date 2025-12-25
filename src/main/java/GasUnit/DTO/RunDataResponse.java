package GasUnit.DTO;


import lombok.Data;
import java.util.List;

@Data
public class RunDataResponse {
    private Integer code;
    private DataDTO data;
    private String msg;

    @Data
    public static class DataDTO {
        private List<GasUsageData> gasUsageMonth;  // 按年月累计数据
        private List<GasUsageData> gasUsageYear;   // 按年累计数据
        private ExceptionsData exceptions;
        private MonitoringData monitoring;
    }

    @Data
    public static class GasUsageData {
        private Integer year;
        private Integer month;
        private List<DataItem> items;
    }

    @Data
    public static class ExceptionsData {
        private Integer year;
        private Integer month;
        private List<DataItem> items;
    }

    @Data
    public static class MonitoringData {
        private Integer year;
        private Integer month;
        private List<DataItem> items;
    }

    @Data
    public static class DataItem {
        private String runId;
        private String dataType;
        private String category;  // 添加category字段
        private String dataName;
        private String dataDetail;
        private Double value1;
        private Double value2;
        private String unit1;
        private String unit2;

        public DataItem(String runId, String dataType, String category, String dataName, String dataDetail,
                        Double value1, Double value2, String unit1, String unit2) {
            this.runId = runId;
            this.dataType = dataType;
            this.dataName = dataName;
            this.dataDetail = dataDetail;
            this.value1 = value1;
            this.value2 = value2;
            this.unit1 = unit1;
            this.unit2 = unit2;
            this.category = category;  // 设置category字段的值
        }

        // 无参构造器
        public DataItem() {}
    }
}
