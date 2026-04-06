package org.example.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ExcelReader {
    private static final Logger logger = LogManager.getLogger(ExcelReader.class);
    private String filePath;
    private Workbook workbook;
    private Sheet sheet;

    public ExcelReader(String filePath, String sheetName) {
        this.filePath = filePath;
        try {
            FileInputStream fis = new FileInputStream(filePath);
            workbook = new XSSFWorkbook(fis);
            sheet = workbook.getSheet(sheetName);
            logger.info("Excel file loaded: {} - Sheet: {}", filePath, sheetName);
        } catch (IOException e) {
            logger.error("Failed to load Excel file: {}", e.getMessage());
            throw new RuntimeException("Failed to load Excel file: " + e.getMessage());
        }
    }

    public String getCellData(int rowNum, int colNum) {
        try {
            Cell cell = sheet.getRow(rowNum).getCell(colNum);
            return getCellValueAsString(cell);
        } catch (Exception e) {
            logger.error("Failed to read cell data at row {} col {}: {}", rowNum, colNum, e.getMessage());
            return "";
        }
    }

    public String getCellData(int rowNum, String columnName) {
        try {
            int colNum = getColumnIndex(columnName);
            return getCellData(rowNum, colNum);
        } catch (Exception e) {
            logger.error("Failed to read cell data at row {} column {}: {}", rowNum, columnName, e.getMessage());
            return "";
        }
    }

    public void setCellData(int rowNum, int colNum, String value) {
        try {
            Row row = sheet.getRow(rowNum);
            if (row == null) {
                row = sheet.createRow(rowNum);
            }
            Cell cell = row.getCell(colNum);
            if (cell == null) {
                cell = row.createCell(colNum);
            }
            cell.setCellValue(value);
            saveWorkbook();
            logger.debug("Cell data updated at row {} col {}: {}", rowNum, colNum, value);
        } catch (Exception e) {
            logger.error("Failed to set cell data: {}", e.getMessage());
        }
    }

    public void setCellData(int rowNum, String columnName, String value) {
        try {
            int colNum = getColumnIndex(columnName);
            setCellData(rowNum, colNum, value);
        } catch (Exception e) {
            logger.error("Failed to set cell data at row {} column {}: {}", rowNum, columnName, e.getMessage());
        }
    }

    public int getRowCount() {
        return sheet.getLastRowNum() + 1;
    }

    public int getColumnCount() {
        return sheet.getRow(0).getLastCellNum();
    }

    public int getColumnIndex(String columnName) {
        Row headerRow = sheet.getRow(0);
        for (int i = 0; i < headerRow.getLastCellNum(); i++) {
            if (getCellValueAsString(headerRow.getCell(i)).equalsIgnoreCase(columnName)) {
                return i;
            }
        }
        throw new RuntimeException("Column '" + columnName + "' not found");
    }

    public List<Map<String, String>> getAllData() {
        List<Map<String, String>> dataList = new ArrayList<>();
        Row headerRow = sheet.getRow(0);
        int rowCount = getRowCount();

        for (int i = 1; i < rowCount; i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            Map<String, String> rowData = new HashMap<>();
            for (int j = 0; j < headerRow.getLastCellNum(); j++) {
                String columnName = getCellValueAsString(headerRow.getCell(j));
                String cellValue = getCellValueAsString(row.getCell(j));
                rowData.put(columnName, cellValue);
            }
            dataList.add(rowData);
        }

        logger.info("Retrieved {} rows from Excel", dataList.size());
        return dataList;
    }

    public Map<String, String> getRowData(int rowNum) {
        Map<String, String> rowData = new HashMap<>();
        Row headerRow = sheet.getRow(0);
        Row dataRow = sheet.getRow(rowNum);

        if (dataRow == null) {
            logger.warn("Row {} is empty", rowNum);
            return rowData;
        }

        for (int i = 0; i < headerRow.getLastCellNum(); i++) {
            String columnName = getCellValueAsString(headerRow.getCell(i));
            String cellValue = getCellValueAsString(dataRow.getCell(i));
            rowData.put(columnName, cellValue);
        }

        return rowData;
    }

    private String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return "";
        }

        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    return String.valueOf((long) cell.getNumericCellValue());
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            case BLANK:
                return "";
            default:
                return "";
        }
    }

    private void saveWorkbook() {
        try (FileOutputStream fos = new FileOutputStream(filePath)) {
            workbook.write(fos);
        } catch (IOException e) {
            logger.error("Failed to save workbook: {}", e.getMessage());
        }
    }

    public void close() {
        try {
            if (workbook != null) {
                workbook.close();
                logger.info("Excel workbook closed");
            }
        } catch (IOException e) {
            logger.error("Failed to close workbook: {}", e.getMessage());
        }
    }
}
