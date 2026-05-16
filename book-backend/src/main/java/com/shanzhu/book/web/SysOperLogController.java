package com.shanzhu.book.web;

import com.shanzhu.book.model.SysOperLog;
import com.shanzhu.book.service.SysOperLogService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/system/log")
public class SysOperLogController {

    @Resource
    private SysOperLogService sysOperLogService;

    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "10") int limit,
                                    @RequestParam(required = false) String operModule,
                                    @RequestParam(required = false) String operType,
                                    @RequestParam(required = false) String startTime,
                                    @RequestParam(required = false) String endTime) {
        Map<String, Object> params = new HashMap<>();
        params.put("page", page * limit);
        params.put("limit", limit);
        params.put("operModule", operModule);
        params.put("operType", operType);
        params.put("startTime", startTime);
        params.put("endTime", endTime);
        return sysOperLogService.selectByPage(params);
    }

    @GetMapping("/{logId}")
    public Map<String, Object> getById(@PathVariable Long logId) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("data", sysOperLogService.selectById(logId));
        return result;
    }

    @GetMapping("/export")
    public void export(HttpServletResponse response,
                       @RequestParam(required = false) String operModule,
                       @RequestParam(required = false) String operType,
                       @RequestParam(required = false) String startTime,
                       @RequestParam(required = false) String endTime) throws IOException {
        Map<String, Object> params = new HashMap<>();
        params.put("operModule", operModule);
        params.put("operType", operType);
        params.put("startTime", startTime);
        params.put("endTime", endTime);
        
        List<SysOperLog> logList = sysOperLogService.selectByParams(params);
        
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("操作日志");
        
        Row headerRow = sheet.createRow(0);
        String[] headers = {"日志ID", "操作人", "操作模块", "操作类型", "操作内容", "操作结果", "操作时间", "操作IP", "请求方式", "请求URL", "耗时(ms)"};
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);
        
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        int rowNum = 1;
        for (SysOperLog log : logList) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(log.getLogId() != null ? log.getLogId() : 0);
            row.createCell(1).setCellValue(log.getUsername() != null ? log.getUsername() : "");
            row.createCell(2).setCellValue(log.getOperModule() != null ? log.getOperModule() : "");
            row.createCell(3).setCellValue(log.getOperType() != null ? log.getOperType() : "");
            row.createCell(4).setCellValue(log.getOperContent() != null ? log.getOperContent() : "");
            row.createCell(5).setCellValue(log.getOperResult() != null ? log.getOperResult() : "");
            row.createCell(6).setCellValue(log.getOperTime() != null ? sdf.format(log.getOperTime()) : "");
            row.createCell(7).setCellValue(log.getOperIp() != null ? log.getOperIp() : "");
            row.createCell(8).setCellValue(log.getRequestMethod() != null ? log.getRequestMethod() : "");
            row.createCell(9).setCellValue(log.getRequestUrl() != null ? log.getRequestUrl() : "");
            row.createCell(10).setCellValue(log.getCostTime() != null ? log.getCostTime() : 0);
        }
        
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
        
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=" + URLEncoder.encode("操作日志_" + System.currentTimeMillis() + ".xlsx", "UTF-8"));
        
        workbook.write(response.getOutputStream());
        workbook.close();
    }
}
