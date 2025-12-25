package GasUnit.controller;

import GasUnit.DTO.*;
import GasUnit.service.ExcelExportRunDataService;
import GasUnit.service.GasStatisticsRunService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/gas")
public class GasStatisticRunController {

//    @Autowired
//    private GasStatisticsRunService gasStatisticsRunService;
@Autowired
private ExcelExportRunDataService excelExportRunDataService;

    @Autowired
    private GasStatisticsRunService gasStatisticsRunService;

    @GetMapping("/statistics/runData")
    public RunDataResponse getRunData() {
        return gasStatisticsRunService.getRunData();
    }
    @PostMapping("/runData/update")
    public UpdateRunDataResponse upDateRunData(@RequestBody UpdateRunDataRequest request) {
        return gasStatisticsRunService.updateRunData(request);
    }
    /**
     * 导出燃气运行数据模板
     */
    @GetMapping("/run/exportTemplate")
    public ResponseEntity<Resource> exportRunTemplate() {
        try {
            return excelExportRunDataService.exportTemplate();
        } catch (Exception e) {
            throw new RuntimeException("导出模板失败: " + e.getMessage(), e);
        }
    }

    /**
     * 导入燃气运行数据
     */
    @PostMapping("/run/importTemplate")
    public ImportDataResponse importRunTemplateData(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "updateExisting", defaultValue = "true") Boolean updateExisting) {

        return excelExportRunDataService.importTemplateData(file, updateExisting);
    }

    // 添加批量更新接口
    @PostMapping("/runData/batchUpdate")
    public UpdateRunDataResponse batchUpdateRunData(@RequestBody List<UpdateRunDataRequest> requests) {
        return gasStatisticsRunService.batchUpdateRunData(requests);
    }
}