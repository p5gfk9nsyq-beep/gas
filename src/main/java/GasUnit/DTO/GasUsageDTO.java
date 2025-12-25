package GasUnit.DTO;

import java.math.BigDecimal;

public class GasUsageDTO {
    private String basicId;
    private String statisticsType;
    private String statisticsName;
    private String pipelineType;
    private BigDecimal value;
    private String unitName;

    // 构造方法
    public GasUsageDTO() {}

    public GasUsageDTO(String basicId, String statisticsType, String statisticsName,
                       String pipelineType, BigDecimal value, String unitName) {
        this.basicId = basicId;
        this.statisticsType = statisticsType;
        this.statisticsName = statisticsName;
        this.pipelineType = pipelineType;
        this.value = value;
        this.unitName = unitName;
    }

    // Getter和Setter
    public String getBasicId() { return basicId; }
    public void setBasicId(String basicId) { this.basicId = basicId; }

    public String getStatisticsType() { return statisticsType; }
    public void setStatisticsType(String statisticsType) { this.statisticsType = statisticsType; }

    public String getStatisticsName() { return statisticsName; }
    public void setStatisticsName(String statisticsName) { this.statisticsName = statisticsName; }

    public String getPipelineType() { return pipelineType; }
    public void setPipelineType(String pipelineType) { this.pipelineType = pipelineType; }

    public BigDecimal getValue() { return value; }
    public void setValue(BigDecimal value) { this.value = value; }

    public String getUnitName() { return unitName; }
    public void setUnitName(String unitName) { this.unitName = unitName; }
}