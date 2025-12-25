package GasUnit.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "GAS_STATISTICS_BASIC")
public class GasStatisticsBasic {

    @Id
    @Column(name = "BASIC_ID", length = 32)
    private String basicId;

    @Column(name = "STATISTICS_TYPE", length = 32, nullable = false)
    private String statisticsType;

    @Column(name = "STATISTICS_NAME", length = 32, nullable = false)
    private String statisticsName;

    @Column(name = "PIPELINE_TYPE", length = 32)
    private String pipelineType;

    @Column(name = "VALUE", precision = 15, scale = 2, nullable = false)
    private BigDecimal value;

    @Column(name = "UNIT_NAME", length = 20, nullable = false)
    private String unitName;

    // 构造方法
    public GasStatisticsBasic() {}

    public GasStatisticsBasic(String basicId, String statisticsType, String statisticsName,
                              String pipelineType, BigDecimal value, String unitName) {
        this.basicId = basicId;
        this.statisticsType = statisticsType;
        this.statisticsName = statisticsName;
        this.pipelineType = pipelineType;
        this.value = value;
        this.unitName = unitName;
    }

    // Getter和Setter方法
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