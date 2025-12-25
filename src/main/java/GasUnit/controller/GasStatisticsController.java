package GasUnit.controller;

import GasUnit.DTO.*;
//import com.example.demo.DTO.*;
import GasUnit.service.ExcelExportService;
import GasUnit.service.GasStatisticsService;
//import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/gas")
public class GasStatisticsController {

    @Autowired
    private GasStatisticsService gasStatisticsService;

    @Autowired
    private ExcelExportService excelExportService;

    @GetMapping("/basicData")
    public BasicDataResponse getBasicData() {
        return gasStatisticsService.getBasicData();
    }
    @PostMapping("/basicData/update")
    public UpdateBasicDataResponse upDateBasicData(@RequestBody UpdateBasicDataRequest request) {
        return gasStatisticsService.updateBasicData(request);
    }
    @GetMapping("/exportTemplate")
    public ResponseEntity<Resource> exportTemplate() {
        try {
            return excelExportService.exportTemplate();
        } catch (Exception e) {
            throw new RuntimeException("导出模板失败: " + e.getMessage(), e);
        }
    }
    /**
     * 导入Excel数据接口
     * 接口路径：/gas/importTemplate
     * 请求方式：POST
     */
    @PostMapping("/importTemplate")
    public ImportDataResponse importTemplateData(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "updateExisting", defaultValue = "true") Boolean updateExisting) {

        return excelExportService.importTemplateData(file, updateExisting);
    }

    @PostMapping("/importTemplateJson")
    public ImportDataResponse importTemplateDataJson(@RequestBody FileUploadRequest request) {
        return excelExportService.importTemplateData(request.getFile(), request.getUpdateExisting());
    }

    // 新增的批量更新方法
    @PostMapping("/batchUpdateBasicData")
    public BatchUpdateBasicDataResponse batchUpdateBasicData(@RequestBody BatchUpdateBasicDataRequest request) {
        return gasStatisticsService.updateBatchBasicData(request);
    }

    // 或者使用处理完整数据的方法
//    @PostMapping("/updateAllBasicData")
//    public BatchUpdateBasicDataResponse updateAllBasicData(@RequestBody BasicDataResponse.DataDTO dataDTO) {
//        return gasStatisticsService.updateAllBasicData(dataDTO);
//    }
}