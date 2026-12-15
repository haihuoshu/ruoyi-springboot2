package com.ruoyi.common.utils.poi;

import com.ruoyi.common.annotation.ExcelDict;
import com.ruoyi.common.annotation.ExcelPrompt;
import com.ruoyi.common.annotation.ExcelReadConverter;
import com.ruoyi.common.annotation.ExcelValueFormat;
import com.ruoyi.common.core.text.Convert;
import com.ruoyi.common.exception.UtilException;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.spring.SpringUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.RegExUtils;
import org.apache.fesod.sheet.ExcelWriter;
import org.apache.fesod.sheet.FesodSheet;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.apache.fesod.sheet.annotation.format.DateTimeFormat;
import org.apache.fesod.sheet.annotation.format.NumberFormat;
import org.apache.fesod.sheet.annotation.write.style.ColumnWidth;
import org.apache.fesod.sheet.annotation.write.style.ContentStyle;
import org.apache.fesod.sheet.enums.CellDataTypeEnum;
import org.apache.fesod.sheet.enums.HeaderMergeStrategy;
import org.apache.fesod.sheet.metadata.Head;
import org.apache.fesod.sheet.metadata.data.WriteCellData;
import org.apache.fesod.sheet.read.builder.ExcelReaderBuilder;
import org.apache.fesod.sheet.write.builder.ExcelWriterSheetBuilder;
import org.apache.fesod.sheet.write.handler.CellWriteHandler;
import org.apache.fesod.sheet.write.handler.RowWriteHandler;
import org.apache.fesod.sheet.write.handler.SheetWriteHandler;
import org.apache.fesod.sheet.write.handler.context.CellWriteHandlerContext;
import org.apache.fesod.sheet.write.handler.context.RowWriteHandlerContext;
import org.apache.fesod.sheet.write.handler.context.SheetWriteHandlerContext;
import org.apache.fesod.sheet.write.metadata.WriteSheet;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.xssf.usermodel.XSSFDataValidation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.http.HttpServletResponse;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Excel 导出与导入工具
 * <p>
 * 导出与导入均基于 Apache Fesod：模型字段通过 {@code @ExcelProperty} 描述列名与列序，
 * 日期、数字与文本格式使用 Fesod 自带的 {@code @DateTimeFormat}、{@code @NumberFormat}、
 * {@code @ContentStyle}；字典翻译、值表达式、后缀/默认值与导入模板提示采用本项目的极简注解扩展。
 *
 * @author ruoyi
 */
public class ExcelUtil<T>
{
    private static final Logger log = LoggerFactory.getLogger(ExcelUtil.class);

    /**
     * 分隔符
     */
    public static final String SEPARATOR = ",";

    /**
     * 公式触发字符正则
     */
    public static final String FORMULA_REGEX_STR = "=|-|\\+|@";

    /**
     * 公式触发字符
     */
    public static final String[] FORMULA_STR = { "=", "-", "+", "@" };

    /**
     * 字典缓存
     */
    public Map<String, String> sysDictMap = new HashMap<>();

    /**
     * 实体对象
     */
    public Class<T> clazz;

    /**
     * 需要显示列属性
     */
    public String[] includeFields;

    /**
     * 需要排除列属性
     */
    public String[] excludeFields;

    /**
     * 导出数据列表
     */
    private List<T> list;

    /**
     * 工作表名称
     */
    private String sheetName;

    /**
     * 标题
     */
    private String title;

    /**
     * 单个 Sheet 最大行数
     */
    public static final int sheetSize = 65536;

    /**
     * 样式缓存
     */
    private Workbook styleWorkbook;

    private Map<String, CellStyle> styles = new HashMap<>();

    public ExcelUtil(Class<T> clazz)
    {
        this.clazz = clazz;
    }

    /**
     * 初始化导出数据
     *
     * @param list 导出数据集合
     * @param sheetName 工作表名称
     * @param title 标题
     */
    public void init(List<T> list, String sheetName, String title)
    {
        this.list = list == null ? new ArrayList<>() : list;
        this.sheetName = sheetName;
        this.title = title;
    }

    /**
     * 初始化导入模板
     */
    private void initTemplate(String sheetName, String title)
    {
        this.list = new ArrayList<>();
        this.sheetName = sheetName;
        this.title = title;
    }

    /**
     * 对excel表单默认第一个索引名转换成list
     *
     * @param is 输入流
     * @return 转换后集合
     */
    public List<T> importExcel(InputStream is)
    {
        return importExcel(is, 0);
    }

    /**
     * 对excel表单默认第一个索引名转换成list
     *
     * @param is 输入流
     * @param titleNum 标题占用行数
     * @return 转换后集合
     */
    public List<T> importExcel(InputStream is, int titleNum)
    {
        try
        {
            return importExcel(StringUtils.EMPTY, is, titleNum);
        } catch (UtilException e) {
            log.error("导入Excel异常：{}", e.getMessage(), e);
            throw e;
        }
        catch (Exception e)
        {
            log.error("导入Excel异常：{}", e.getMessage(), e);
            throw new UtilException("导入Excel失败：" + messageOf(e), e);
        }
        finally
        {
            IOUtils.closeQuietly(is);
        }
    }

    /**
     * 对excel表单指定表格索引名转换成list
     *
     * @param sheetName 表格索引名
     * @param titleNum 标题占用行数
     * @param is 输入流
     * @return 转换后集合
     */
    public List<T> importExcel(String sheetName, InputStream is, int titleNum) throws Exception
    {
        if (is == null) {
            throw new UtilException("导入Excel输入流不能为空");
        }
        InputStream excelStream = is.markSupported() ? is : new BufferedInputStream(is);
        List<Map<Integer, String>> rows;
        try
        {
            if (!isExcelStream(excelStream)) {
                throw new UtilException("文件格式错误，仅支持 .xls 或 .xlsx 格式的 Excel 文件");
            }
            ExcelReaderBuilder builder = FesodSheet.read(excelStream)
                    .autoCloseStream(false)
                    .ignoreEmptyRow(true)
                    .headRowNumber(0);
            rows = StringUtils.isNotEmpty(sheetName) ? builder.sheet(sheetName).doReadSync() : builder.sheet().doReadSync();
        } catch (UtilException e) {
            throw e;
        } catch (Exception e)
        {
            throw new UtilException("文件sheet不存在或格式错误：" + messageOf(e), e);
        }
        List<T> result = new ArrayList<>();
        if (rows == null || rows.isEmpty() || titleNum >= rows.size())
        {
            return result;
        }
        // 表头行
        Map<Integer, String> headRow = rows.get(titleNum);
        if (headRow == null || headRow.isEmpty()) {
            throw new UtilException("文件标题行为空，请检查Excel文件格式");
        }
        Map<String, Integer> cellMap = new HashMap<>();
        for (Map.Entry<Integer, String> entry : headRow.entrySet()) {
            if (StringUtils.isNotEmpty(entry.getValue())) {
                cellMap.put(entry.getValue(), entry.getKey());
            }
        }
        // 注解字段按列名映射，未在表头出现的列忽略
        Map<Integer, Field> fieldsMap = new TreeMap<>();
        for (Field field : getAnnotationFields()) {
            ExcelProperty excelProperty = field.getAnnotation(ExcelProperty.class);
            String name = getHeadName(excelProperty, field);
            Integer column = cellMap.get(name);
            if (column != null) {
                fieldsMap.put(column, field);
            }
        }
        // 数据行
        for (int i = titleNum + 1; i < rows.size(); i++) {
            Map<Integer, String> row = rows.get(i);
            if (row == null || row.isEmpty()) {
                continue;
            }
            T entity = clazz.getDeclaredConstructor().newInstance();
            for (Map.Entry<Integer, Field> entry : fieldsMap.entrySet()) {
                Field field = entry.getValue();
                String cellValue = row.get(entry.getKey());
                Object value = convertImportValue(field, cellValue);
                if (value != null) {
                    field.setAccessible(true);
                    field.set(entity, value);
                }
            }
            result.add(entity);
        }
        return result;
    }

    /**
     * 对list数据源将其里面的数据导入到excel表单
     *
     * @param response 返回数据
     * @param list 导出数据集合
     * @param sheetName 工作表的名称
     */
    public void exportExcel(HttpServletResponse response, List<T> list, String sheetName)
    {
        exportExcel(response, list, sheetName, StringUtils.EMPTY);
    }

    /**
     * 对list数据源将其里面的数据导入到excel表单
     *
     * @param response 返回数据
     * @param list 导出数据集合
     * @param sheetName 工作表的名称
     * @param title 标题
     */
    public void exportExcel(HttpServletResponse response, List<T> list, String sheetName, String title)
    {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        this.init(list, sheetName, title);
        exportExcel(response);
    }

    /**
     * 对list数据源将其里面的数据导入到excel表单
     *
     * @param response 返回数据
     * @param sheetName 工作表的名称
     */
    public void importTemplateExcel(HttpServletResponse response, String sheetName)
    {
        importTemplateExcel(response, sheetName, StringUtils.EMPTY);
    }

    /**
     * 对list数据源将其里面的数据导入到excel表单
     *
     * @param response 返回数据
     * @param sheetName 工作表的名称
     * @param title 标题
     */
    public void importTemplateExcel(HttpServletResponse response, String sheetName, String title)
    {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        this.initTemplate(sheetName, title);
        exportExcel(response);
    }

    /**
     * 输出当前初始化的数据到响应流
     *
     * @param response 返回数据
     */
    public void exportExcel(HttpServletResponse response)
    {
        try
        {
            ExcelWriter writer = FesodSheet.write(response.getOutputStream())
                    .useDefaultStyle(false)
                    .autoCloseStream(false)
                    .build();
            writeSheets(writer);
            writer.finish();
        }
        catch (Exception e)
        {
            log.error("导出Excel异常：{}", e.getMessage(), e);
            resetResponseQuietly(response);
            throw new UtilException("导出Excel失败：" + messageOf(e), e);
        }
    }

    /**
     * 导出失败时清理尚未提交的响应，避免已设置的 Excel 响应头影响错误 JSON 输出
     *
     * @param response 响应对象
     */
    private void resetResponseQuietly(HttpServletResponse response) {
        if (response == null || response.isCommitted()) {
            return;
        }
        try {
            response.reset();
        } catch (IllegalStateException e) {
            log.warn("重置导出响应失败：{}", e.getMessage());
        }
    }

    /**
     * 校验输入流是否为 Excel 文件（.xls 的 OLE2 头或 .xlsx 的 ZIP 头）
     * <p>
     * Fesod 对非 Excel 内容可能按空文件处理而不抛异常，这里先做魔数校验，
     * 确保非法/损坏文件返回明确错误。校验后重置流位置，不影响后续读取。
     *
     * @param is 支持 mark/reset 的输入流
     * @return 是否为受支持的 Excel 文件
     * @throws IOException 读取流失败
     */
    private static boolean isExcelStream(InputStream is) throws IOException {
        byte[] header = new byte[8];
        is.mark(header.length);
        int read = 0;
        try {
            while (read < header.length) {
                int n = is.read(header, read, header.length - read);
                if (n < 0) {
                    break;
                }
                read += n;
            }
        } finally {
            is.reset();
        }
        if (read >= 8
                && (header[0] & 0xFF) == 0xD0 && (header[1] & 0xFF) == 0xCF
                && (header[2] & 0xFF) == 0x11 && (header[3] & 0xFF) == 0xE0
                && (header[4] & 0xFF) == 0xA1 && (header[5] & 0xFF) == 0xB1
                && (header[6] & 0xFF) == 0x1A && (header[7] & 0xFF) == 0xE1) {
            return true;
        }
        return read >= 4
                && (header[0] & 0xFF) == 0x50 && (header[1] & 0xFF) == 0x4B
                && (header[2] & 0xFF) == 0x03 && (header[3] & 0xFF) == 0x04;
    }

    /**
     * 获取异常提示信息（异常无 message 时回退为异常类名）
     */
    private static String messageOf(Throwable e) {
        if (e == null) {
            return "未知错误";
        }
        return StringUtils.isEmpty(e.getMessage()) ? e.getClass().getSimpleName() : e.getMessage();
    }

    /**
     * 写出所有 Sheet（按 65536 行分页）
     *
     * @param writer Fesod 写出器
     */
    private void writeSheets(ExcelWriter writer)
    {
        List<T> data = list == null ? Collections.emptyList() : list;
        int pages = Math.max(1, (data.size() + sheetSize - 1) / sheetSize);
        for (int page = 0; page < pages; page++)
        {
            String name = sheetName;
            if (pages > 1 && StringUtils.isNotEmpty(sheetName)) {
                name = sheetName + (page + 1);
            }
            int fromIndex = page * sheetSize;
            int toIndex = Math.min(data.size(), fromIndex + sheetSize);
            List<T> pageData = fromIndex < toIndex ? data.subList(fromIndex, toIndex) : new ArrayList<>();
            ExcelWriterSheetBuilder builder = FesodSheet.writerSheet(page, name)
                    .head(clazz)
                    .relativeHeadRowIndex(StringUtils.isNotEmpty(title) ? 1 : 0)
                    .headerMergeStrategy(HeaderMergeStrategy.NONE)
                    .registerWriteHandler(new ExportWriteHandler(this, title));
            if (includeFields != null && includeFields.length > 0) {
                builder.includeColumnFieldNames(Arrays.asList(includeFields));
            }
            if (excludeFields != null && excludeFields.length > 0) {
                builder.excludeColumnFieldNames(Arrays.asList(excludeFields));
            }
            WriteSheet writeSheet = builder.build();
            writer.write(pageData, writeSheet);
        }
    }

    /**
     * 获取模型上全部 @ExcelProperty 字段，按 order 升序
     */
    private List<Field> getAnnotationFields() {
        List<Field> fields = new ArrayList<>();
        for (Class<?> current = clazz; current != null && current != Object.class; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic()) {
                    continue;
                }
                if (field.getAnnotation(ExcelProperty.class) != null)
                {
                    fields.add(field);
                }
            }
        }
        fields.sort(Comparator.comparingInt((Field field) -> field.getAnnotation(ExcelProperty.class).order())
                .thenComparing(Field::getName));
        return fields;
    }

    /**
     * 获取注解表头名称
     */
    private static String getHeadName(ExcelProperty excelProperty, Field field) {
        String[] values = excelProperty.value();
        return values.length > 0 && StringUtils.isNotEmpty(values[0]) ? values[0] : field.getName();
    }

    /**
     * 导入单元格值转换为字段类型
     */
    private Object convertImportValue(Field field, String cellValue)
    {
        if (cellValue == null) {
            return null;
        }
        String value = cellValue;
        ExcelValueFormat valueFormat = field.getAnnotation(ExcelValueFormat.class);
        if (valueFormat != null && StringUtils.isNotEmpty(valueFormat.suffix()) && value.endsWith(valueFormat.suffix()))
        {
            value = value.substring(0, value.length() - valueFormat.suffix().length());
        }
        ExcelReadConverter readConverter = field.getAnnotation(ExcelReadConverter.class);
        ExcelDict excelDict = field.getAnnotation(ExcelDict.class);
        if (readConverter != null && StringUtils.isNotEmpty(value)) {
            value = reverseByExp(value, readConverter.value(), readConverter.separator());
        } else if (excelDict != null && StringUtils.isNotEmpty(value)) {
            value = reverseDictByExp(value, excelDict.dictCategory(), excelDict.separator());
        }
        Class<?> fieldType = field.getType();
        try {
            if (String.class == fieldType) {
                return value.matches("^\\d+\\.0$") ? StringUtils.substringBefore(value, ".0") : value;
            } else if (Integer.TYPE == fieldType || Integer.class == fieldType) {
                return Convert.toInt(value);
            } else if (Long.TYPE == fieldType || Long.class == fieldType) {
                return Convert.toLong(value);
            } else if (Double.TYPE == fieldType || Double.class == fieldType) {
                return Convert.toDouble(value);
            } else if (Float.TYPE == fieldType || Float.class == fieldType) {
                return Convert.toFloat(value);
            } else if (BigDecimal.class == fieldType) {
                return Convert.toBigDecimal(value);
            } else if (Boolean.TYPE == fieldType || Boolean.class == fieldType) {
                return Convert.toBool(value, false);
            } else if (LocalDateTime.class == fieldType) {
                return parseLocalDateTime(field, value);
            } else if (LocalDate.class == fieldType) {
                return parseLocalDate(field, value);
            } else if (Date.class == fieldType) {
                String pattern = getDateFormat(field);
                return StringUtils.isNotEmpty(pattern) ? new java.text.SimpleDateFormat(pattern).parse(value)
                        : DateUtils.parseDate(value);
            }
        } catch (Exception e) {
            throw new UtilException("导入Excel数据格式错误：" + field.getName() + "=" + value);
        }
        return value;
    }

    /**
     * 获取字段日期格式
     */
    private static String getDateFormat(Field field) {
        DateTimeFormat dateTimeFormat = field.getAnnotation(DateTimeFormat.class);
        return dateTimeFormat == null ? StringUtils.EMPTY : dateTimeFormat.value();
    }

    /**
     * 解析 LocalDateTime 单元格文本
     */
    private static LocalDateTime parseLocalDateTime(Field field, String value) {
        String pattern = getDateFormat(field);
        if (StringUtils.isNotEmpty(pattern)) {
            return LocalDateTime.parse(value, DateTimeFormatter.ofPattern(pattern));
        }
        try {
            return LocalDateTime.parse(value, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        } catch (Exception e) {
            Date date = DateUtils.parseDate(value);
            return LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        }
    }

    /**
     * 解析 LocalDate 单元格文本
     */
    private static LocalDate parseLocalDate(Field field, String value) {
        String pattern = getDateFormat(field);
        if (StringUtils.isNotEmpty(pattern)) {
            return LocalDate.parse(value, DateTimeFormatter.ofPattern(pattern));
        }
        try {
            return LocalDate.parse(value, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        }
        catch (Exception e)
        {
            Date date = DateUtils.parseDate(value);
            return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        }
    }

    /**
     * 解析导出值 0=男,1=女,2=未知
     *
     * @param propertyValue 参数值
     * @param converterExp 翻译注解
     * @param separator 分隔符
     * @return 解析后值
     */
    public static String convertByExp(String propertyValue, String converterExp, String separator)
    {
        if (propertyValue == null || StringUtils.isEmpty(converterExp)) {
            return StringUtils.EMPTY;
        }
        StringBuilder propertyString = new StringBuilder();
        String[] convertSource = converterExp.split(SEPARATOR);
        for (String item : convertSource)
        {
            String[] itemArray = item.split("=");
            if (itemArray.length < 2) {
                continue;
            }
            if (StringUtils.containsAny(propertyValue, separator))
            {
                for (String value : propertyValue.split(separator))
                {
                    if (itemArray[0].equals(value))
                    {
                        propertyString.append(itemArray[1]).append(separator);
                        break;
                    }
                }
            }
            else
            {
                if (itemArray[0].equals(propertyValue))
                {
                    return itemArray[1];
                }
            }
        }
        return StringUtils.stripEnd(propertyString.toString(), separator);
    }

    /**
     * 反向解析值 男=0,女=1,未知=2
     *
     * @param propertyValue 参数值
     * @param converterExp 翻译注解
     * @param separator 分隔符
     * @return 解析后值
     */
    public static String reverseByExp(String propertyValue, String converterExp, String separator)
    {
        if (propertyValue == null || StringUtils.isEmpty(converterExp)) {
            return StringUtils.EMPTY;
        }
        StringBuilder propertyString = new StringBuilder();
        String[] convertSource = converterExp.split(SEPARATOR);
        for (String item : convertSource)
        {
            String[] itemArray = item.split("=");
            if (itemArray.length < 2) {
                continue;
            }
            if (StringUtils.containsAny(propertyValue, separator))
            {
                for (String value : propertyValue.split(separator))
                {
                    if (itemArray[1].equals(value))
                    {
                        propertyString.append(itemArray[0]).append(separator);
                        break;
                    }
                }
            }
            else
            {
                if (itemArray[1].equals(propertyValue))
                {
                    return itemArray[0];
                }
            }
        }
        return StringUtils.stripEnd(propertyString.toString(), separator);
    }

    /**
     * 获取字典翻译扩展实现
     *
     * @return 字典翻译实现；运行期不可用时返回 null
     */
    private static ExcelDictTranslator getExcelDictTranslator() {
        return SpringUtils.getBeanOrNull(ExcelDictTranslator.class);
    }

    /**
     * 解析字典值
     */
    public static String convertDictByExp(String dictValue, String dictCategory, String separator)
    {
        ExcelDictTranslator translator = getExcelDictTranslator();
        if (translator == null) {
            log.warn("未找到 ExcelDictTranslator，字典[{}]导出翻译回退为原值", dictCategory);
            return dictValue;
        }
        return translator.toLabel(dictCategory, dictValue, separator);
    }

    /**
     * 反向解析值字典值
     */
    public static String reverseDictByExp(String dictLabel, String dictCategory, String separator)
    {
        ExcelDictTranslator translator = getExcelDictTranslator();
        if (translator == null) {
            log.warn("未找到 ExcelDictTranslator，字典[{}]导入翻译回退为原值", dictCategory);
            return dictLabel;
        }
        return translator.toValue(dictCategory, dictLabel, separator);
    }

    /**
     * 转义以公式触发字符开头的字符串，防止 CSV/Excel 公式注入
     */
    private static String escapeFormula(String value)
    {
        if (StringUtils.isEmpty(value))
        {
            return value;
        }
        if (StringUtils.startsWithAny(value, FORMULA_STR)) {
            return RegExUtils.replaceFirst(value, FORMULA_REGEX_STR, "\t$0");
        }
        return value;
    }

    // ---------------------------------------------------------------------
    // 样式
    // ---------------------------------------------------------------------

    /**
     * 按工作簿准备样式缓存
     */
    private void prepareStyles(Workbook workbook) {
        if (this.styleWorkbook != workbook) {
            this.styleWorkbook = workbook;
            this.styles = new HashMap<>();
        }
    }

    /**
     * 标题样式
     */
    private CellStyle titleStyle(Workbook workbook) {
        prepareStyles(workbook);
        CellStyle style = styles.get("title");
        if (style == null) {
            style = workbook.createCellStyle();
            style.setAlignment(HorizontalAlignment.CENTER);
            style.setVerticalAlignment(VerticalAlignment.CENTER);
            Font titleFont = workbook.createFont();
            titleFont.setFontName("Arial");
            titleFont.setFontHeightInPoints((short) 16);
            titleFont.setBold(true);
            style.setFont(titleFont);
            style.setDataFormat(workbook.createDataFormat().getFormat("@"));
            styles.put("title", style);
        }
        return style;
    }

    /**
     * 表头样式
     */
    private CellStyle headerStyle(Workbook workbook) {
        prepareStyles(workbook);
        CellStyle style = styles.get("header");
        if (style == null) {
            style = workbook.createCellStyle();
            style.setAlignment(HorizontalAlignment.CENTER);
            style.setVerticalAlignment(VerticalAlignment.CENTER);
            setThinBorders(style);
            style.setFillForegroundColor(IndexedColors.GREY_50_PERCENT.getIndex());
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            Font headerFont = workbook.createFont();
            headerFont.setFontName("Arial");
            headerFont.setFontHeightInPoints((short) 10);
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            style.setFont(headerFont);
            style.setDataFormat(workbook.createDataFormat().getFormat("@"));
            styles.put("header", style);
        }
        return style;
    }

    /**
     * 数据基础样式
     */
    private CellStyle baseDataStyle(Workbook workbook) {
        prepareStyles(workbook);
        CellStyle style = styles.get("data");
        if (style == null) {
            style = workbook.createCellStyle();
            style.setAlignment(HorizontalAlignment.CENTER);
            style.setVerticalAlignment(VerticalAlignment.CENTER);
            setThinBorders(style);
            style.setFillForegroundColor(IndexedColors.WHITE.getIndex());
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            style.setWrapText(false);
            Font dataFont = workbook.createFont();
            dataFont.setFontName("Arial");
            dataFont.setFontHeightInPoints((short) 10);
            dataFont.setColor(IndexedColors.BLACK.getIndex());
            style.setFont(dataFont);
            styles.put("data", style);
        }
        return style;
    }

    /**
     * 按字段选择数据样式（日期、数字格式、文本格式）
     */
    private CellStyle dataStyle(Workbook workbook, Field field) {
        String format = null;
        DateTimeFormat dateTimeFormat = field.getAnnotation(DateTimeFormat.class);
        NumberFormat numberFormat = field.getAnnotation(NumberFormat.class);
        ContentStyle contentStyle = field.getAnnotation(ContentStyle.class);
        if (dateTimeFormat != null && StringUtils.isNotEmpty(dateTimeFormat.value())) {
            format = dateTimeFormat.value();
        } else if (numberFormat != null && StringUtils.isNotEmpty(numberFormat.value())) {
            format = numberFormat.value();
        } else if (contentStyle != null && contentStyle.dataFormat() >= 0) {
            format = workbook.createDataFormat().getFormat(contentStyle.dataFormat());
        }
        if (StringUtils.isEmpty(format)) {
            return baseDataStyle(workbook);
        }
        String key = "data|" + format;
        CellStyle style = styles.get(key);
        if (style == null) {
            style = workbook.createCellStyle();
            style.cloneStyleFrom(baseDataStyle(workbook));
            style.setDataFormat(workbook.createDataFormat().getFormat(format));
            styles.put(key, style);
        }
        return style;
    }

    /**
     * 设置细灰色边框
     */
    private void setThinBorders(CellStyle style) {
        style.setBorderRight(BorderStyle.THIN);
        style.setRightBorderColor(IndexedColors.GREY_50_PERCENT.getIndex());
        style.setBorderLeft(BorderStyle.THIN);
        style.setLeftBorderColor(IndexedColors.GREY_50_PERCENT.getIndex());
        style.setBorderTop(BorderStyle.THIN);
        style.setTopBorderColor(IndexedColors.GREY_50_PERCENT.getIndex());
        style.setBorderBottom(BorderStyle.THIN);
        style.setBottomBorderColor(IndexedColors.GREY_50_PERCENT.getIndex());
    }

    // ---------------------------------------------------------------------
    // 导入模板提示/下拉
    // ---------------------------------------------------------------------

    /**
     * 设置列宽与单元格提示/下拉框
     */
    private void applyColumnValidation(Workbook workbook, Sheet sheet, ExcelPrompt prompt, int column) {
        String[] comboArray = prompt.combo();
        if (prompt.comboReadDict() && StringUtils.isNotEmpty(prompt.dictCategory())) {
            ExcelDictTranslator translator = getExcelDictTranslator();
            if (translator == null) {
                log.warn("未找到 ExcelDictTranslator，字典[{}]模板下拉不生成", prompt.dictCategory());
                return;
            }
            String comboKey = "combo_" + prompt.dictCategory();
            if (!sysDictMap.containsKey(comboKey)) {
                sysDictMap.put(comboKey, translator.getLabels(prompt.dictCategory()));
            }
            comboArray = StringUtils.split(sysDictMap.get(comboKey), SEPARATOR);
        }
        if (comboArray != null && (comboArray.length > 15 || StringUtils.join(comboArray).length() > 255)) {
            // 如果下拉数大于15或字符串长度大于255，则使用一个新sheet存储，避免生成的模板下拉值获取不到
            setXSSFValidationWithHidden(workbook, sheet, comboArray, prompt.prompt(), column, column);
        } else {
            // 提示信息或只能选择不能输入的列内容
            setPromptOrValidation(sheet, comboArray == null ? new String[0] : comboArray, prompt.prompt(), 1, 100, column,
                    column);
        }
    }

    /**
     * 设置 POI XSSFSheet 单元格提示或选择框
     */
    public void setPromptOrValidation(Sheet sheet, String[] textlist, String promptContent, int firstRow, int endRow,
                                      int firstCol, int endCol) {
        DataValidationHelper helper = sheet.getDataValidationHelper();
        DataValidationConstraint constraint = textlist.length > 0 ? helper.createExplicitListConstraint(textlist)
                : helper.createCustomConstraint("DD1");
        CellRangeAddressList regions = new CellRangeAddressList(firstRow, endRow, firstCol, endCol);
        DataValidation dataValidation = helper.createValidation(constraint, regions);
        if (StringUtils.isNotEmpty(promptContent)) {
            // 如果设置了提示信息则鼠标放上去提示
            dataValidation.createPromptBox("", promptContent);
            dataValidation.setShowPromptBox(true);
        }
        // 处理Excel兼容性问题
        if (dataValidation instanceof XSSFDataValidation) {
            dataValidation.setSuppressDropDownArrow(true);
            dataValidation.setShowErrorBox(true);
        } else {
            dataValidation.setSuppressDropDownArrow(false);
        }
        sheet.addValidationData(dataValidation);
    }

    /**
     * 设置某些列的值只能输入预制的数据,显示下拉框（兼容超出一定数量的下拉框）
     */
    private void setXSSFValidationWithHidden(Workbook workbook, Sheet sheet, String[] textlist, String promptContent,
                                             int firstCol, int endCol) {
        String hideSheetName = "combo_" + firstCol + "_" + endCol;
        String hideSheetDataName = hideSheetName + "_data";
        Sheet hideSheet = workbook.getSheet(hideSheetName);
        if (hideSheet == null) {
            hideSheet = workbook.createSheet(hideSheetName);
            for (int i = 0; i < textlist.length; i++) {
                hideSheet.createRow(i).createCell(0).setCellValue(textlist[i]);
            }
            if (workbook.getName(hideSheetDataName) == null) {
                Name name = workbook.createName();
                name.setNameName(hideSheetDataName);
                name.setRefersToFormula(hideSheetName + "!$A$1:$A$" + textlist.length);
            }
        }
        DataValidationHelper helper = sheet.getDataValidationHelper();
        DataValidationConstraint constraint = helper.createFormulaListConstraint(hideSheetDataName);
        CellRangeAddressList regions = new CellRangeAddressList(1, 100, firstCol, endCol);
        DataValidation dataValidation = helper.createValidation(constraint, regions);
        if (StringUtils.isNotEmpty(promptContent)) {
            dataValidation.createPromptBox("", promptContent);
            dataValidation.setShowPromptBox(true);
        }
        if (dataValidation instanceof XSSFDataValidation) {
            dataValidation.setSuppressDropDownArrow(true);
            dataValidation.setShowErrorBox(true);
        } else {
            dataValidation.setSuppressDropDownArrow(false);
        }
        sheet.addValidationData(dataValidation);
        workbook.setSheetHidden(workbook.getSheetIndex(hideSheet), true);
    }

    /**
     * Fesod 写出处理器：负责标题、列宽、模板提示、行高与表头/数据样式，并处理值转换。
     */
    private static class ExportWriteHandler implements SheetWriteHandler, RowWriteHandler, CellWriteHandler {
        private static final short DATA_ROW_HEIGHT = 280;

        private final ExcelUtil<?> util;

        private final String title;

        private final Map<Integer, Field> columnFields = new TreeMap<>();

        private Workbook workbook;

        private int lastColumnIndex = -1;

        private ExportWriteHandler(ExcelUtil<?> util, String title) {
            this.util = util;
            this.title = title;
        }

        @Override
        public int order() {
            return 60000;
        }

        @Override
        public void afterSheetCreate(SheetWriteHandlerContext context) {
            this.workbook = context.getWriteWorkbookHolder().getWorkbook();
            Sheet sheet = context.getWriteSheetHolder().getSheet();
            util.prepareStyles(workbook);
            // 列宽、字段信息与导入模板提示
            Map<Integer, Head> headMap = context.getWriteSheetHolder().excelWriteHeadProperty().getHeadMap();
            for (Map.Entry<Integer, Head> entry : headMap.entrySet()) {
                Integer columnIndex = entry.getKey();
                Field field = entry.getValue().getField();
                if (field == null) {
                    continue;
                }
                columnFields.put(columnIndex, field);
                lastColumnIndex = Math.max(lastColumnIndex, columnIndex);
                int width = 16;
                ColumnWidth columnWidth = field.getAnnotation(ColumnWidth.class);
                if (columnWidth != null && columnWidth.value() > 0) {
                    width = columnWidth.value();
                }
                sheet.setColumnWidth(columnIndex, (int) ((width + 0.72) * 256));
                ExcelPrompt prompt = field.getAnnotation(ExcelPrompt.class);
                if (prompt != null && (StringUtils.isNotEmpty(prompt.prompt()) || prompt.combo().length > 0
                        || prompt.comboReadDict())) {
                    util.applyColumnValidation(workbook, sheet, prompt, columnIndex);
                }
            }
            // 标题行
            if (StringUtils.isNotEmpty(title)) {
                Row titleRow = sheet.createRow(0);
                titleRow.setHeightInPoints(30);
                Cell titleCell = titleRow.createCell(0);
                titleCell.setCellStyle(util.titleStyle(workbook));
                titleCell.setCellValue(title);
                if (lastColumnIndex >= 0) {
                    sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, lastColumnIndex));
                }
            }
        }

        @Override
        public void afterRowCreate(RowWriteHandlerContext context) {
            if (!Boolean.TRUE.equals(context.getHead()) && context.getRow() != null) {
                context.getRow().setHeight(DATA_ROW_HEIGHT);
            }
        }

        @Override
        public void afterCellDataConverted(CellWriteHandlerContext context) {
            if (Boolean.TRUE.equals(context.getHead())) {
                return;
            }
            Field field = columnFields.get(context.getColumnIndex());
            WriteCellData<?> cellData = context.getFirstCellData();
            if (field == null || cellData == null) {
                return;
            }
            Object originalValue = context.getOriginalValue();
            ExcelReadConverter readConverter = field.getAnnotation(ExcelReadConverter.class);
            ExcelDict excelDict = field.getAnnotation(ExcelDict.class);
            ExcelValueFormat valueFormat = field.getAnnotation(ExcelValueFormat.class);
            String text = null;
            if (originalValue != null) {
                if (readConverter != null) {
                    text = convertByExp(Convert.toStr(originalValue), readConverter.value(), readConverter.separator());
                } else if (excelDict != null) {
                    text = convertDictByExp(Convert.toStr(originalValue), excelDict.dictCategory(),
                            excelDict.separator());
                } else if (valueFormat != null && StringUtils.isNotEmpty(valueFormat.suffix())) {
                    text = Convert.toStr(originalValue) + valueFormat.suffix();
                }
            } else if (valueFormat != null) {
                text = valueFormat.defaultValue();
            }
            if (text != null) {
                cellData.setType(CellDataTypeEnum.STRING);
                cellData.setStringValue(escapeFormula(text));
            } else if (CellDataTypeEnum.STRING == cellData.getType()
                    && StringUtils.isNotNull(cellData.getStringValue())) {
                cellData.setStringValue(escapeFormula(cellData.getStringValue()));
            }
        }

        @Override
        public void afterCellDispose(CellWriteHandlerContext context) {
            Cell cell = context.getCell();
            if (cell == null || workbook == null) {
                return;
            }
            if (Boolean.TRUE.equals(context.getHead())) {
                cell.setCellStyle(util.headerStyle(workbook));
                applyColumnWidth(cell);
                return;
            }
            Field field = columnFields.get(context.getColumnIndex());
            if (field == null) {
                return;
            }
            cell.setCellStyle(util.dataStyle(workbook, field));
            applyColumnWidth(cell);
        }

        /**
         * 按旧版规则（注解值加 0.72 内边距）设置列宽。
         * Fesod 的 @ColumnWidth 处理器按原始值设置列宽，且可能作用于数据单元格，这里最终覆盖为旧版宽度。
         */
        private void applyColumnWidth(Cell cell) {
            int columnIndex = cell.getColumnIndex();
            Field field = columnFields.get(columnIndex);
            int width = 16;
            ColumnWidth columnWidth = field == null ? null : field.getAnnotation(ColumnWidth.class);
            if (columnWidth != null && columnWidth.value() > 0) {
                width = columnWidth.value();
            }
            int target = (int) ((width + 0.72) * 256);
            if (cell.getSheet().getColumnWidth(columnIndex) != target) {
                cell.getSheet().setColumnWidth(columnIndex, target);
            }
        }
    }
}
