package GasUnit.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "GAS_STATISTICS_RUN")
public class GasStatisticsRun {

    @Id
    @Column(name = "RUN_ID", length = 32)
    private String runId;

    @Column(name = "CATEGORY", precision = 32, scale = 0)
    private String category;

    @Column(name = "YEAR", precision = 4, scale = 0)
    private Integer year;

    @Column(name = "MONTH", precision = 2, scale = 0)
    private Integer month;

    @Column(name = "DATA_TYPE", length = 32, nullable = false)
    private String dataType;

    @Column(name = "DATA_NAME", length = 32, nullable = false)
    private String dataName;

    @Column(name = "DATA_DETAIL", length = 32)
    private String dataDetail;

    @Column(name = "VALUE1", length = 15)  // VARCHAR2(15) 对应 String
    private String value1;  // 改为 String 类型

    @Column(name = "VALUE2", length = 15)  // VARCHAR2(15) 对应 String
    private String value2;  // 改为 String 类型

    @Column(name = "UNIT1", length = 32)
    private String unit1;

    @Column(name = "UNIT2", length = 32)
    private String unit2;

    // 无参构造方法
    public GasStatisticsRun() {}

    // 全参构造方法
    public GasStatisticsRun(String runId, Integer year, String category,Integer month, String dataType,
                            String dataName, String dataDetail, String value1,
                            String value2, String unit1, String unit2) {
        this.runId = runId;
        this.year = year;
        this.category = category;
        this.month = month;
        this.dataType = dataType;
        this.dataName = dataName;
        this.dataDetail = dataDetail;
        this.value1 = value1;
        this.value2 = value2;
        this.unit1 = unit1;
        this.unit2 = unit2;
    }

    // Getter和Setter方法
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

    public String getValue1() { return value1; }
    public void setValue1(String value1) { this.value1 = value1; }

    public String getValue2() { return value2; }
    public void setValue2(String value2) { this.value2 = value2; }

    public String getUnit1() { return unit1; }
    public void setUnit1(String unit1) { this.unit1 = unit1; }

    public String getUnit2() { return unit2; }
    public void setUnit2(String unit2) { this.unit2 = unit2; }

    // toString方法（可选，便于调试）
    @Override
    public String toString() {
        return "GasStatisticsRun{" +
                "runId='" + runId + '\'' +
                ", category='" + category + '\'' +
                ", year=" + year +
                ", month=" + month +
                ", dataType='" + dataType + '\'' +
                ", dataName='" + dataName + '\'' +
                ", dataDetail='" + dataDetail + '\'' +
                ", value1=" + value1 +
                ", value2=" + value2 +
                ", unit1='" + unit1 + '\'' +
                ", unit2='" + unit2 + '\'' +
                '}';
    }
}