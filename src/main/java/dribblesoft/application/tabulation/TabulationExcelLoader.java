package dribblesoft.application.tabulation;

import dribblesoft.application.dialogBoxes.HororaErrorAlert;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

public class TabulationExcelLoader<T> {
    private final Tabulation<T> tabulation;

    public TabulationExcelLoader(Tabulation<T> tabulation) {
        this.tabulation = tabulation;
    }

    public void loadFromExcel(File file, BiFunction<List<String>, RowData, T> rowMapper) throws IOException {
        try (FileInputStream fis = new FileInputStream(file);
             XSSFWorkbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            List<String> headers = new ArrayList<>();
            boolean firstRow = true;

            for (Row row : sheet) {
                RowData rowData = new RowData();

                for (Cell cell : row) {
                    cell.setCellType(CellType.STRING);
                    rowData.addCell(cell.getStringCellValue());
                }

                if (firstRow) {
                    headers.addAll(rowData.getCells());
                    firstRow = false;
                    continue;
                }

                T object = rowMapper.apply(headers, rowData);
                if (object != null) {
                    tabulation.addRow(object);
                }
            }
        }
    }

    public void promptAndLoad(Window owner, BiFunction<List<String>, RowData, T> rowMapper) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choisir un fichier Excel");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Fichiers Excel (*.xlsx)", "*.xlsx")
        );

        File file = chooser.showOpenDialog(owner);
        if (file != null) {
            try {
                loadFromExcel(file, rowMapper);
            }  catch (IOException e) {
                HororaErrorAlert.showError(HororaErrorAlert.HororaErrorType.GENERIC, e);
            }
        }
    }

    public static class RowData {
        private final List<String> cells = new ArrayList<>();

        public void addCell(String value) {
            cells.add(value);
        }

        public String getCell(int index) {
            return (index >= 0 && index < cells.size()) ? cells.get(index) : "";
        }

        public List<String> getCells() {
            return cells;
        }

        public int size() {
            return cells.size();
        }
    }
}