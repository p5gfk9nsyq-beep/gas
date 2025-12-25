package GasUnit.DTO;

import java.math.BigDecimal;

public class UpdateRunDataRequest {
    private String runId;
    private Integer year;
    private String category;
    private Integer month;
    private String dataType;
    private String dataName;
    private String dataDetail;
    private BigDecimal value1;
    private BigDecimal value2;
    private String unit1;
    private String unit2;

    // 构造方法
    public UpdateRunDataRequest() {}

    public UpdateRunDataRequest(String runId, String category, Integer year, Integer month, String dataType,
                                String dataName, String dataDetail, BigDecimal value1,
                                BigDecimal value2, String unit1, String unit2) {
        this.runId = runId;
        this.year = year;
        this.month = month;
        this.category = category;
        this.dataType = dataType;
        this.dataName = dataName;
        this.dataDetail = dataDetail;
        this.value1 = value1;
        this.value2 = value2;
        this.unit1 = unit1;
        this.unit2 = unit2;
    }

    // 正确的Getter和Setter
    public String getRunId() { return runId; }
    public void setRunId(String runId) { this.runId = runId; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }

    public Integer getMonth() { return month; }
    public void setMonth(Integer month) { this.month = month; }

    public String getDataType() { return dataType; }
    public void setDataType(String dataType) { this.dataType = dataType; }

    public String getDataName() { return dataName; }
    public void setDataName(String dataName) { this.dataName = dataName; }

    public String getDataDetail() { return dataDetail; }
    public void setDataDetail(String dataDetail) { this.dataDetail = dataDetail; }

    public BigDecimal getValue1() { return value1; }
    public void setValue1(BigDecimal value1) { this.value1 = value1; }

    public BigDecimal getValue2() { return value2; }
    public void setValue2(BigDecimal value2) { this.value2 = value2; }

    public String getUnit1() { return unit1; }
    public void setUnit1(String unit1) { this.unit1 = unit1; }

    public String getUnit2() { return unit2; }
    public void setUnit2(String unit2) { this.unit2 = unit2; }
}