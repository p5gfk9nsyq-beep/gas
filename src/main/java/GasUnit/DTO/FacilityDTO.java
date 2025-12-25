package GasUnit.DTO;

import java.math.BigDecimal;

public class FacilityDTO {
    private String basicId;
    private String statisticsType;
    private String statisticsName;
    private BigDecimal value;
    private String unitName;

    // 构造方法
    public FacilityDTO() {}

    public FacilityDTO(String basicId, String statisticsType, String statisticsName,
                       BigDecimal value, String unitName) {
        this.basicId = basicId;
        this.statisticsType = statisticsType;
        this.statisticsName = statisticsName;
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

    public BigDecimal getValue() { return value; }
    public void setValue(BigDecimal value) { this.value = value; }

    public String getUnitName() { return unitName; }
    public void setUnitName(String unitName) { this.unitName = unitName; }
}