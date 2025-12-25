package GasUnit.DTO;

import java.math.BigDecimal;
import java.util.List;

public class BatchUpdateBasicDataRequest {

    private List<PipelineItem> pipelines;
    private List<StationItem> stations;
    private List<FacilityItem> facilities;

    public static class PipelineItem {
        private String basicId;
        private BigDecimal value;

        // 添加getter和setter
        public String getBasicId() { return basicId; }
        public void setBasicId(String basicId) { this.basicId = basicId; }

        public BigDecimal getValue() { return value; }
        public void setValue(BigDecimal value) { this.value = value; }
    }

    public static class StationItem {
        private String basicId;
        private BigDecimal value;

        public String getBasicId() { return basicId; }
        public void setBasicId(String basicId) { this.basicId = basicId; }

        public BigDecimal getValue() { return value; }
        public void setValue(BigDecimal value) { this.value = value; }
    }

    public static class FacilityItem {
        private String basicId;
        private BigDecimal value;

        public String getBasicId() { return basicId; }
        public void setBasicId(String basicId) { this.basicId = basicId; }

        public BigDecimal getValue() { return value; }
        public void setValue(BigDecimal value) { this.value = value; }
    }

    // 外部类的getter和setter
    public List<PipelineItem> getPipelines() { return pipelines; }
    public void setPipelines(List<PipelineItem> pipelines) { this.pipelines = pipelines; }

    public List<StationItem> getStations() { return stations; }
    public void setStations(List<StationItem> stations) { this.stations = stations; }

    public List<FacilityItem> getFacilities() { return facilities; }
    public void setFacilities(List<FacilityItem> facilities) { this.facilities = facilities; }
}