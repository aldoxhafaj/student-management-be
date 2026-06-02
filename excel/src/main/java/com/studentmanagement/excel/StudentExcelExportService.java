package com.studentmanagement.excel;

import com.studentmanagement.model.entity.Student;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

/**
 * Service for exporting student data to Excel (.xlsx) format.
 */
@Service
@Slf4j
public class StudentExcelExportService {

    private static final String SHEET_NAME = "Students";
    private static final String[] HEADERS = {
            "ID", "First Name", "Last Name", "Email", "Date of Birth", "Enrollment Date", "Active"
    };

    /**
     * Generates an Excel workbook containing all student data.
     *
     * @param students list of students to export
     * @return byte array of the .xlsx file
     */
    public byte[] exportStudentsToExcel(List<Student> students) throws IOException {
        log.info("Generating Excel export for {} students", students.size());

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet(SHEET_NAME);
            createHeaderRow(workbook, sheet);
            populateDataRows(sheet, students);
            autoSizeColumns(sheet);

            workbook.write(outputStream);
            log.info("Excel export generated successfully");
            return outputStream.toByteArray();
        }
    }

    private void createHeaderRow(Workbook workbook, Sheet sheet) {
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.WHITE.getIndex());
        headerStyle.setFont(headerFont);

        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < HEADERS.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(HEADERS[i]);
            cell.setCellStyle(headerStyle);
        }
    }

    private void populateDataRows(Sheet sheet, List<Student> students) {
        int rowIndex = 1;
        for (Student student : students) {
            Row row = sheet.createRow(rowIndex++);
            row.createCell(0).setCellValue(student.getId());
            row.createCell(1).setCellValue(student.getFirstName());
            row.createCell(2).setCellValue(student.getLastName());
            row.createCell(3).setCellValue(student.getEmail());
            row.createCell(4).setCellValue(
                    student.getDateOfBirth() != null ? student.getDateOfBirth().toString() : "");
            row.createCell(5).setCellValue(student.getEnrollmentDate().toString());
            row.createCell(6).setCellValue(student.getActive() ? "Yes" : "No");
        }
    }

    private void autoSizeColumns(Sheet sheet) {
        for (int i = 0; i < HEADERS.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }
}
