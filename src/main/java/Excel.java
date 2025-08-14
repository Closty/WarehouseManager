import org.apache.poi.ss.formula.functions.Column;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.openxmlformats.schemas.spreadsheetml.x2006.main.STBorderStyle;
import org.openxmlformats.schemas.spreadsheetml.x2006.main.StyleSheetDocument;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

import static com.mongodb.client.model.Filters.eq;

public class Excel {
    private XSSFWorkbook workbook;
    private XSSFSheet sheet;
    private List<Thing> thingsList = MongoDb.SearchThingsByClassName(3);

    Set<String> class1List= new TreeSet<>();
    Set<String> class2List= new TreeSet<>();

    public Excel(List<Thing> thingsList) {
        Collections.sort(thingsList);
        this.thingsList = thingsList;
        workbook = new XSSFWorkbook();
    }


    public void countRow(List<Thing> thingsList){
        this.thingsList = thingsList;
        int forthRowNumber = thingsList.size();//第三列 和 第四列的

        for (Thing thing:thingsList) {
            String class1 = thing.name.substring(0, thing.name.indexOf("@"));
            String class2 = thing.name.substring(thing.name.indexOf("@") + 1, thing.name.lastIndexOf("@"));
            String class3 = thing.name.substring(thing.name.lastIndexOf("@") + 1);
            class1List.add(class1);
            class2List.add(class2);
            System.out.println("一级分类" + class1 + " 二级分类" +class2 + " 三级分类" + class3);
            System.out.println(class2List.size());
            System.out.println(class1List.size());
        }





    }


    private void createCell(Row row, int columnCount, Object value, CellStyle style){
        sheet.autoSizeColumn(columnCount);//linux中无法运行，不知道为什么
        Cell cell = row.createCell(columnCount);

        if (value instanceof Integer){
            cell.setCellValue((Integer) value);
        }else if (value instanceof Double){
            cell.setCellValue((Double) value);
        }else if (value instanceof Boolean){
            cell.setCellValue((Boolean) value);
        }else if (value instanceof Long){
            cell.setCellValue((Long) value);
        }else {
            cell.setCellValue((String) value);
        }
        cell.setCellStyle(style);
    }


    private void writeCustomerData() {
        System.out.println("制作表格");
        sheet = workbook.createSheet("MuaCha");
        System.out.println("制作mucha完成");
        int rowCount = 0;//第0行创建
        CellStyle style = workbook.createCellStyle();
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setWrapText(true);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
//        style.setFillForegroundColor(IndexedColors.RED.index);
//        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        String class2Name = "null";
        String class1Name = "null";
        int class1MergeRowStart = 0;
        int class2MergeRowStart = 0;
//        System.out.println("准备进入循环");
        for (Thing thing : thingsList) {
//            System.out.println("进入循环");
            Row row = sheet.createRow(rowCount);
//            row.setHeight((short) 35);
//            System.out.println("正在创建row"+ rowCount );


            System.out.println(thing.getClassRealName(0));

            int columnCount = 2;//TODO 从第三列创建
            System.out.println("111" + thing.getClassRealName(0));
            createCell(row, columnCount, thing.getClassRealName(0), style);
            System.out.println("创建完物品：第" + (rowCount + 1) + "行第" + (columnCount + 1) + "列为" + thing.getClassRealName(0));
            createCell(row, (columnCount + 1), thing.quantity, style);
            System.out.println("创建完数量：第" + (rowCount + 1) + "行第" + (columnCount + 2) + "列为" + thing.quantity);

            columnCount = 1;//TODO 第二列,二级分类只有一个物品会出现bug
            if (!class2Name.equals(thing.getClassRealName(2))) {//判断二级分类是否改变，如果改变则创建分类，如果行数大于1的话并合并上面的分类
                class2Name = thing.getClassRealName(2);
                createCell(row, columnCount, thing.getClassRealName(2), style);
                System.out.println("创建完二级分类：第" + (rowCount + 1) + "行第" + (columnCount + 1) + "列为" + thing.getClassRealName(2));
                if (rowCount > 1 && rowCount > class2MergeRowStart + 1) {
                    System.out.println("准备第二列的从第" + (class2MergeRowStart + 1) + "行到第" + (rowCount) + "行合并");
                    sheet.addMergedRegion(new CellRangeAddress(class2MergeRowStart, rowCount - 1, 1, 1));
                    System.out.println("第二列的从第" + (class2MergeRowStart + 1) + "行到第" + (rowCount) + "行合并成功");
                    class2MergeRowStart = rowCount;
                }

            } else {//如果不改变则
                System.out.println("该行二级分类仍是" + thing.getClassRealName(2));
                createCell(row, columnCount, thing.getClassRealName(2), style);
                if (rowCount == thingsList.size() - 1 && class2MergeRowStart < rowCount) {
                    System.out.println("准备第二列的从第" + (class2MergeRowStart + 1) + "行到第" + (rowCount + 1) + "行合并");
                    sheet.addMergedRegion(new CellRangeAddress(class2MergeRowStart, rowCount, 1, 1));
                    System.out.println("第二列的从第" + (class2MergeRowStart + 1) + "行到第" + (rowCount + 1) + "行合并成功");
                }
            }


            columnCount = 0;//TODO 第一列
            if (!class1Name.equals(thing.getClassRealName(1))) {//判断二级分类是否改变，如果改变则创建分类，如果行数大于1的话并合并上面的分类
                class1Name = thing.getClassRealName(1);
                createCell(row, columnCount, thing.getClassRealName(1), style);
                System.out.println("创建完一级分类：第" + (rowCount + 1) + "行第" + (columnCount + 1) + "列为" + thing.getClassRealName(1));
                if (rowCount > 1 && rowCount > class1MergeRowStart + 1) {
                    System.out.println("准备第一列的从第" + (class1MergeRowStart + 1) + "行到第" + (rowCount) + "行合并");
                    sheet.addMergedRegion(new CellRangeAddress(class1MergeRowStart, rowCount - 1, 0, 0));
                    System.out.println("第一列的从第" + (class1MergeRowStart + 1) + "行到第" + (rowCount) + "行合并成功");
                    class1MergeRowStart = rowCount;
                }

            } else {//如果不改变则
                System.out.println("该行一级分类仍是" + thing.getClassRealName(1));
                createCell(row, columnCount, thing.getClassRealName(1), style);
                if (rowCount == thingsList.size() - 1 && class1MergeRowStart < rowCount) {
                    System.out.println("准备第一列的从第" + (class1MergeRowStart + 1) + "行到第" + (rowCount + 1) + "行合并");
                    sheet.addMergedRegion(new CellRangeAddress(class1MergeRowStart, rowCount, 0, 0));
                    System.out.println("第一列的从第" + (class1MergeRowStart + 1) + "行到第" + (rowCount + 1) + "行合并成功");
                }
            }
            rowCount += 1;

        }
    }










    public File export(){
        Date date = new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMddHHmm");
        String fileName= dateFormat.format(date);
        writeCustomerData();
        System.out.println("准备创建文件");
        File outputFile =new File(fileName + ".xlsx");
        try (FileOutputStream fos = new FileOutputStream(outputFile)) {
            System.out.println("准备写入");
            workbook.write(fos);
            System.out.println("写入完成");
            workbook.close();
        } catch (IOException o){
            System.out.println("导出失败");
            System.out.println(o.getMessage());
        }

        return outputFile;
    }


}
