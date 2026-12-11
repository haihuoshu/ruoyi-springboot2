package com.ruoyi.common.utils.poi;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.annotation.Excel.ColumnType;
import com.ruoyi.common.annotation.Excel.Type;
import com.ruoyi.common.annotation.Excels;
import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.text.Convert;
import com.ruoyi.common.exception.UtilException;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.DictUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.file.FileTypeUtils;
import com.ruoyi.common.utils.file.FileUtils;
import com.ruoyi.common.utils.file.ImageUtils;
import com.ruoyi.common.utils.reflect.ReflectUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.RegExUtils;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.apache.fesod.sheet.ExcelWriter;
import org.apache.fesod.sheet.FesodSheet;
import org.apache.fesod.sheet.enums.HeaderMergeStrategy;
import org.apache.fesod.sheet.write.handler.CellWriteHandler;
import org.apache.fesod.sheet.write.handler.RowWriteHandler;
import org.apache.fesod.sheet.write.handler.SheetWriteHandler;
import org.apache.fesod.sheet.write.handler.context.CellWriteHandlerContext;
import org.apache.fesod.sheet.write.handler.context.RowWriteHandlerContext;
import org.apache.fesod.sheet.write.handler.context.SheetWriteHandlerContext;
import org.apache.fesod.sheet.write.metadata.WriteSheet;
import org.apache.poi.hssf.usermodel.*;
import org.apache.poi.ooxml.POIXMLDocumentPart;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.CellRangeAddressList;
import org.apache.poi.util.IOUtils;
import org.apache.poi.xssf.usermodel.*;
import org.openxmlformats.schemas.drawingml.x2006.spreadsheetDrawing.CTMarker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Excel相关处理
 * <p>
 * 导出入参保持不变，内部使用 Apache Fesod 流式写出；导入仍使用 Apache POI 解析。
 *
 * @author ruoyi
 */
public class ExcelUtil<T>
{
    private static final Logger log = LoggerFactory.getLogger(ExcelUtil.class);

    public static final String SEPARATOR = ",";

    public static final String FORMULA_REGEX_STR = "=|-|\\+|@";

    public static final String[] FORMULA_STR = { "=", "-", "+", "@" };

    /**
     * 用于dictCategory属性数据存储，避免重复查缓存
     */
    public Map<String, String> sysDictMap = new HashMap<>();

    /**
     * 导出样式缓存（按工作簿懒加载）
     */
    private Map<String, CellStyle> styles = new HashMap<>();

    /**
     * 导出样式所属工作簿
     */
    private Workbook styleWorkbook;

    /**
     * Excel sheet最大行数，默认65536
     */
    public static final int sheetSize = 65536;

    /**
     * 工作表名称
     */
    private String sheetName;

    /**
     * 导出类型（EXPORT:导出数据；IMPORT：导入模板）
     */
    private Type type;

    /**
     * 导入工作簿对象（导入链路使用）
     */
    private Workbook wb;

    /**
     * 导入导出数据列表
     */
    private List<T> list;

    /**
     * 注解列表
     */
    private List<Object[]> fields;

    /**
     * 标题
     */
    private String title;

    /**
     * 最大高度
     */
    private short maxHeight;

    /**
     * 对象的子列表方法
     */
    private Map<String, Method> subMethods;

    /**
     * 对象的子列表属性
     */
    private Map<String, List<Field>> subFieldsMap;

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

    public ExcelUtil(Class<T> clazz)
    {
        this.clazz = clazz;
    }

    /**
     * 仅在Excel中显示列属性
     *
     * @param fields 列属性名 示例[单个"name"/多个"id","name"]
     */
    public void showColumn(String... fields)
    {
        this.includeFields = fields;
    }

    /**
     * 隐藏Excel中列属性
     *
     * @param fields 列属性名 示例[单个"name"/多个"id","name"]
     */
    public void hideColumn(String... fields)
    {
        this.excludeFields = fields;
    }

    public void init(List<T> list, String sheetName, String title, Type type)
    {
        if (list == null)
        {
            list = new ArrayList<T>();
        }
        this.list = list;
        this.sheetName = sheetName;
        this.type = type;
        this.title = title;
        createExcelField();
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
        List<T> list = null;
        try
        {
            list = importExcel(StringUtils.EMPTY, is, titleNum);
        }
        catch (Exception e)
        {
            log.error("导入Excel异常{}", e.getMessage());
            throw new UtilException(e.getMessage());
        }
        finally
        {
            IOUtils.closeQuietly(is);
        }
        return list;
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
        this.type = Type.IMPORT;
        this.wb = WorkbookFactory.create(is);
        List<T> list = new ArrayList<T>();
        // 如果指定sheet名,则取指定sheet中的内容 否则默认指向第1个sheet
        Sheet sheet = StringUtils.isNotEmpty(sheetName) ? wb.getSheet(sheetName) : wb.getSheetAt(0);
        if (sheet == null)
        {
            throw new IOException("文件sheet不存在");
        }
        boolean isXSSFWorkbook = !(wb instanceof HSSFWorkbook);
        Map<String, List<PictureData>> pictures = null;
        if (isXSSFWorkbook)
        {
            pictures = getSheetPictures07((XSSFSheet) sheet, (XSSFWorkbook) wb);
        }
        else
        {
            pictures = getSheetPictures03((HSSFSheet) sheet, (HSSFWorkbook) wb);
        }
        // 获取最后一个非空行的行下标，比如总行数为n，则返回的为n-1
        int rows = sheet.getLastRowNum();
        if (rows > 0)
        {
            // 定义一个map用于存放excel列的序号和field.
            Map<String, Integer> cellMap = new HashMap<String, Integer>();
            // 获取表头
            Row heard = sheet.getRow(titleNum);
            if (heard == null)
            {
                throw new UtilException("文件标题行为空，请检查Excel文件格式");
            }
            for (int i = 0; i < heard.getLastCellNum(); i++)
            {
                Cell cell = heard.getCell(i);
                if (StringUtils.isNotNull(cell))
                {
                    String value = this.getCellValue(heard, i).toString();
                    cellMap.put(value, i);
                }
            }
            // 有数据时才处理 得到类的所有field.
            List<Object[]> fields = this.getFields();
            Map<Integer, Object[]> fieldsMap = new HashMap<Integer, Object[]>();
            for (Object[] objects : fields)
            {
                Excel attr = (Excel) objects[1];
                Integer column = cellMap.get(attr.name());
                if (column != null)
                {
                    fieldsMap.put(column, objects);
                }
            }
            for (int i = titleNum + 1; i <= rows; i++)
            {
                // 从第2行开始取数据,默认第一行是表头.
                Row row = sheet.getRow(i);
                // 判断当前行是否是空行
                if (isRowEmpty(row))
                {
                    continue;
                }
                T entity = null;
                for (Map.Entry<Integer, Object[]> entry : fieldsMap.entrySet())
                {
                    Object val = this.getCellValue(row, entry.getKey());

                    // 如果不存在实例则新建.
                    entity = (entity == null ? clazz.newInstance() : entity);
                    // 从map中得到对应列的field.
                    Field field = (Field) entry.getValue()[0];
                    Excel attr = (Excel) entry.getValue()[1];
                    // 取得类型,并根据对象类型设置值.
                    Class<?> fieldType = field.getType();
                    if (String.class == fieldType)
                    {
                        String s = Convert.toStr(val);
                        if (s.matches("^\\d+\\.0$"))
                        {
                            val = StringUtils.substringBefore(s, ".0");
                        }
                        else
                        {
                            String dateFormat = field.getAnnotation(Excel.class).dateFormat();
                            if (StringUtils.isNotEmpty(dateFormat))
                            {
                                val = parseDateToStr(dateFormat, val);
                            }
                            else
                            {
                                val = Convert.toStr(val);
                            }
                        }
                    }
                    else if ((Integer.TYPE == fieldType || Integer.class == fieldType) && StringUtils.isNumeric(Convert.toStr(val)))
                    {
                        val = Convert.toInt(val);
                    }
                    else if ((Long.TYPE == fieldType || Long.class == fieldType) && StringUtils.isNumeric(Convert.toStr(val)))
                    {
                        val = Convert.toLong(val);
                    }
                    else if (Double.TYPE == fieldType || Double.class == fieldType)
                    {
                        val = Convert.toDouble(val);
                    }
                    else if (Float.TYPE == fieldType || Float.class == fieldType)
                    {
                        val = Convert.toFloat(val);
                    }
                    else if (BigDecimal.class == fieldType)
                    {
                        val = Convert.toBigDecimal(val);
                    }
                    else if (Date.class == fieldType)
                    {
                        if (val instanceof String)
                        {
                            val = DateUtils.parseDate(val);
                        }
                        else if (val instanceof Double)
                        {
                            val = DateUtil.getJavaDate((Double) val);
                        }
                    }
                    else if (Boolean.TYPE == fieldType || Boolean.class == fieldType)
                    {
                        val = Convert.toBool(val, false);
                    }
                    if (StringUtils.isNotNull(fieldType))
                    {
                        String propertyName = field.getName();
                        if (StringUtils.isNotEmpty(attr.targetAttr()))
                        {
                            propertyName = field.getName() + "." + attr.targetAttr();
                        }
                        if (StringUtils.isNotEmpty(attr.readConverterExp()))
                        {
                            val = reverseByExp(Convert.toStr(val), attr.readConverterExp(), attr.separator());
                        } else if (StringUtils.isNotEmpty(attr.dictCategory()))
                        {
                            if (!sysDictMap.containsKey(attr.dictCategory() + val))
                            {
                                String dictValue = reverseDictByExp(Convert.toStr(val), attr.dictCategory(), attr.separator());
                                sysDictMap.put(attr.dictCategory() + val, dictValue);
                            }
                            val = sysDictMap.get(attr.dictCategory() + val);
                        }
                        else if (!attr.handler().equals(ExcelHandlerAdapter.class))
                        {
                            val = dataFormatHandlerAdapter(val, attr, null);
                        }
                        else if (ColumnType.IMAGE == attr.cellType() && StringUtils.isNotEmpty(pictures))
                        {
                            StringBuilder propertyString = new StringBuilder();
                            List<PictureData> images = pictures.get(row.getRowNum() + "_" + entry.getKey());
                            for (PictureData picture : images)
                            {
                                byte[] data = picture.getData();
                                String fileName = FileUtils.writeImportBytes(data);
                                propertyString.append(fileName).append(SEPARATOR);
                            }
                            val = StringUtils.stripEnd(propertyString.toString(), SEPARATOR);
                        }
                        ReflectUtils.invokeSetter(entity, propertyName, val);
                    }
                }
                list.add(entity);
            }
        }
        return list;
    }

    /**
     * 对list数据源将其里面的数据导入到excel表单
     *
     * @param list 导出数据集合
     * @param sheetName 工作表的名称
     * @return 结果
     */
    public AjaxResult exportExcel(List<T> list, String sheetName)
    {
        return exportExcel(list, sheetName, StringUtils.EMPTY);
    }

    /**
     * 对list数据源将其里面的数据导入到excel表单
     *
     * @param list 导出数据集合
     * @param sheetName 工作表的名称
     * @param title 标题
     * @return 结果
     */
    public AjaxResult exportExcel(List<T> list, String sheetName, String title)
    {
        this.init(list, sheetName, title, Type.EXPORT);
        return exportExcel();
    }

    /**
     * 对list数据源将其里面的数据导入到excel表单
     *
     * @param response 返回数据
     * @param list 导出数据集合
     * @param sheetName 工作表的名称
     * @return 结果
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
     * @return 结果
     */
    public void exportExcel(HttpServletResponse response, List<T> list, String sheetName, String title)
    {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        this.init(list, sheetName, title, Type.EXPORT);
        exportExcel(response);
    }

    /**
     * 多 Sheet 导出 —— 将多个不同类型的数据集合写入同一 Excel，直接输出到 HttpServletResponse
     *
     * @param response HTTP 响应
     * @param sheets   Sheet 描述列表
     */
    public static void exportMultiSheet(HttpServletResponse response, List<ExcelSheet<?>> sheets)
    {
        if (sheets == null || sheets.isEmpty())
        {
            return;
        }
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        try {
            ExcelWriter writer = FesodSheet.write(response.getOutputStream())
                    .useDefaultStyle(false)
                    .autoCloseStream(false)
                    .build();
            try {
                writeMultiSheet(writer, sheets);
                writer.finish();
            } catch (Exception e) {
                log.error("多Sheet导出Excel异常{}", e.getMessage());
            }
        }
        catch (Exception e)
        {
            log.error("多Sheet导出Excel异常{}", e.getMessage());
        }
    }

    /**
     * 多 Sheet 导出 —— 将多个不同类型的数据集合写入同一 Excel，生成文件并返回下载地址
     *
     * @param sheets Sheet 描述列表
     * @return AjaxResult（含文件下载地址）
     */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static AjaxResult exportMultiSheet(List<ExcelSheet<?>> sheets)
    {
        if (sheets == null || sheets.isEmpty())
        {
            return AjaxResult.error("导出数据不能为空");
        }
        OutputStream out = null;
        try
        {
            ExcelUtil firstUtil = new ExcelUtil(sheets.get(0).getClazz());
            String filename = firstUtil.encodingFilename(sheets.get(0).getSheetName());
            out = new FileOutputStream(firstUtil.getAbsoluteFile(filename));
            ExcelWriter writer = FesodSheet.write(out)
                    .useDefaultStyle(false)
                    .autoCloseStream(false)
                    .build();
            writeMultiSheet(writer, sheets);
            writer.finish();
            return AjaxResult.success(filename);
        }
        catch (Exception e)
        {
            log.error("多Sheet导出Excel异常{}", e.getMessage());
            throw new UtilException("导出Excel失败，请联系网站管理员！");
        }
        finally
        {
            IOUtils.closeQuietly(out);
        }
    }

    /**
     * 使用同一个 Fesod 写出器输出多个 Sheet 的数据
     */
    @SuppressWarnings({ "rawtypes", "unchecked" })
    private static void writeMultiSheet(ExcelWriter writer, List<ExcelSheet<?>> sheets)
    {
        for (ExcelSheet<?> excelSheet : sheets)
        {
            ExcelUtil util = new ExcelUtil(excelSheet.getClazz());
            util.init(excelSheet.getList(), excelSheet.getSheetName(), excelSheet.getTitle(), Type.EXPORT);
            util.writeSheets(writer);
        }
    }

    /**
     * 对list数据源将其里面的数据导入到excel表单
     *
     * @param sheetName 工作表的名称
     * @return 结果
     */
    public AjaxResult importTemplateExcel(String sheetName)
    {
        return importTemplateExcel(sheetName, StringUtils.EMPTY);
    }

    /**
     * 对list数据源将其里面的数据导入到excel表单
     *
     * @param sheetName 工作表的名称
     * @param title 标题
     * @return 结果
     */
    public AjaxResult importTemplateExcel(String sheetName, String title)
    {
        this.init(null, sheetName, title, Type.IMPORT);
        return exportExcel();
    }

    /**
     * 对list数据源将其里面的数据导入到excel表单
     *
     * @param sheetName 工作表的名称
     * @return 结果
     */
    public void importTemplateExcel(HttpServletResponse response, String sheetName)
    {
        importTemplateExcel(response, sheetName, StringUtils.EMPTY);
    }

    /**
     * 对list数据源将其里面的数据导入到excel表单
     *
     * @param sheetName 工作表的名称
     * @param title 标题
     * @return 结果
     */
    public void importTemplateExcel(HttpServletResponse response, String sheetName, String title)
    {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        this.init(null, sheetName, title, Type.IMPORT);
        exportExcel(response);
    }

    /**
     * 对list数据源将其里面的数据导入到excel表单
     *
     * @return 结果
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
            log.error("导出Excel异常{}", e.getMessage());
        }
    }

    /**
     * 对list数据源将其里面的数据导入到excel表单
     *
     * @return 结果
     */
    public AjaxResult exportExcel()
    {
        OutputStream out = null;
        try
        {
            String filename = encodingFilename(sheetName);
            out = new FileOutputStream(getAbsoluteFile(filename));
            ExcelWriter writer = FesodSheet.write(out)
                    .useDefaultStyle(false)
                    .autoCloseStream(false)
                    .build();
            writeSheets(writer);
            writer.finish();
            return AjaxResult.success(filename);
        }
        catch (Exception e)
        {
            log.error("导出Excel异常{}", e.getMessage());
            throw new UtilException("导出Excel失败，请联系网站管理员！");
        }
        finally
        {
            IOUtils.closeQuietly(out);
        }
    }

    /**
     * 写出所有 Sheet（按 65536 行分页）
     *
     * @param writer Fesod 写出器
     */
    private void writeSheets(ExcelWriter writer)
    {
        int sheetNo = Math.max(1, (int) Math.ceil(list.size() * 1.0 / sheetSize));
        for (int index = 0; index < sheetNo; index++)
        {
            String currentSheetName = index == 0 ? sheetName : sheetName + index;
            if (StringUtils.isEmpty(currentSheetName)) {
                currentSheetName = index == 0 ? "Sheet" : "Sheet" + index;
            }
            SheetState state = buildSheetState();
            WriteSheet writeSheet = FesodSheet.writerSheet(currentSheetName).build();
            writeSheet.setHead(buildHead(state));
            writeSheet.setRelativeHeadRowIndex(StringUtils.isNotEmpty(title) ? 1 : 0);
            writeSheet.setHeaderMergeStrategy(HeaderMergeStrategy.NONE);
            writeSheet.getCustomWriteHandlerList().add(new ExportWriteHandler(this, state));
            writer.write(buildDataRows(index, state), writeSheet);
        }
    }

    /**
     * 构建 Fesod 动态表头（列优先）
     */
    private List<List<String>> buildHead(SheetState state) {
        List<List<String>> head = new ArrayList<List<String>>();
        for (ColumnMeta column : state.columns) {
            head.add(new ArrayList<String>(column.headNames));
        }
        return head;
    }

    /**
     * 构建当前 Sheet 的列、表头样式及合并信息
     */
    private SheetState buildSheetState() {
        SheetState state = new SheetState();
        state.subList = isSubList();
        state.title = title;
        state.maxHeight = maxHeight;
        state.headRowCount = state.subList ? 2 : 1;
        state.dataStartRow = (StringUtils.isNotEmpty(title) ? 1 : 0) + state.headRowCount;
        for (int i = 0; i < state.headRowCount; i++) {
            state.headAttrs.add(new ArrayList<Excel>());
        }
        int headStartRow = StringUtils.isNotEmpty(title) ? 1 : 0;
        if (state.subList) {
            for (Object[] os : fields)
            {
                Field field = (Field) os[0];
                Excel attr = (Excel) os[1];
                if (Collection.class.isAssignableFrom(field.getType()))
                {
                    List<Field> subFields = subFieldsMap.get(field.getName());
                    if (subFields == null) {
                        subFields = Collections.emptyList();
                    }
                    int startColumn = state.columns.size();
                    for (Field subField : subFields)
                    {
                        Excel subExcel = subField.getAnnotation(Excel.class);
                        ColumnMeta column = new ColumnMeta();
                        column.attr = subExcel;
                        column.field = subField;
                        column.headNames.add(attr.name());
                        column.headNames.add(subExcel.name());
                        state.columns.add(column);
                        state.headAttrs.get(0).add(attr);
                        state.headAttrs.get(1).add(subExcel);
                    }
                    if (subFields.size() > 1) {
                        state.mergedRegions.add(new CellRangeAddress(headStartRow, headStartRow, startColumn,
                                startColumn + subFields.size() - 1));
                    }
                }
                else
                {
                    addPlainColumn(state, field, attr, headStartRow);
                }
            }
        } else {
            for (Object[] os : fields) {
                Field field = (Field) os[0];
                Excel attr = (Excel) os[1];
                ColumnMeta column = new ColumnMeta();
                column.attr = attr;
                column.field = field;
                column.headNames.add(attr.name());
                state.columns.add(column);
                state.headAttrs.get(0).add(attr);
            }
        }
        return state;
    }

    /**
     * 子列表场景下添加普通字段列（两行表头，必要时纵向合并）
     */
    private void addPlainColumn(SheetState state, Field field, Excel attr, int headStartRow) {
        ColumnMeta column = new ColumnMeta();
        column.attr = attr;
        column.field = field;
        column.headNames.add(attr.name());
        column.headNames.add(attr.name());
        int columnIndex = state.columns.size();
        state.columns.add(column);
        state.headAttrs.get(0).add(attr);
        state.headAttrs.get(1).add(attr);
        if (attr.needMerge()) {
            state.mergedRegions.add(new CellRangeAddress(headStartRow, headStartRow + 1, columnIndex, columnIndex));
        }
    }

    /**
     * 构建当前分页的数据行（含子列表展开、统计行）
     */
    private List<List<Object>> buildDataRows(int index, SheetState state)
    {
        int startNo = index * sheetSize;
        int endNo = Math.min(startNo + sheetSize, list.size());
        int columnCount = state.columns.size();
        List<List<Object>> data = new ArrayList<List<Object>>();
        int currentRowNum = state.dataStartRow;
        for (int i = startNo; i < endNo; i++)
        {
            T vo = list.get(i);
            int maxSubListSize = getCurrentMaxSubListSize(vo);
            List<List<Object>> block = new ArrayList<List<Object>>(maxSubListSize);
            for (int subIndex = 0; subIndex < maxSubListSize; subIndex++) {
                block.add(new ArrayList<Object>(Collections.nCopies(columnCount, null)));
            }
            int column = 0;
            for (Object[] os : fields)
            {
                Field field = (Field) os[0];
                Excel excel = (Excel) os[1];
                if (Collection.class.isAssignableFrom(field.getType()))
                {
                    List<Field> currentSubFields = subFieldsMap.get(field.getName());
                    if (currentSubFields == null) {
                        currentSubFields = Collections.emptyList();
                    }
                    try
                    {
                        Collection<?> subList = (Collection<?>) getTargetValue(vo, field, excel);
                        if (subList != null && !subList.isEmpty())
                        {
                            int subIndex = 0;
                            for (Object subVo : subList)
                            {
                                int subColumn = column;
                                for (Field subField : currentSubFields)
                                {
                                    Excel subExcel = subField.getAnnotation(Excel.class);
                                    if (subExcel.isExport()) {
                                        try {
                                            Object value = getTargetValue(subVo, subField, subExcel);
                                            block.get(subIndex).set(subColumn, toExportCellValue(value, subExcel,
                                                    currentRowNum + subIndex, subColumn, state));
                                            addStatisticsData(state, subColumn, value, subExcel);
                                        } catch (Exception e) {
                                            log.error("导出Excel失败{}", e);
                                        }
                                    }
                                    subColumn++;
                                }
                                subIndex++;
                            }
                        }
                    }
                    catch (Exception e)
                    {
                        log.error("填充集合数据失败", e);
                    }
                    column += currentSubFields.size();
                }
                else
                {
                    if (excel.isExport()) {
                        try {
                            Object value = getTargetValue(vo, field, excel);
                            block.get(0).set(column, toExportCellValue(value, excel, currentRowNum, column, state));
                            addStatisticsData(state, column, value, excel);
                            if (maxSubListSize > 1 && excel.needMerge()) {
                                state.mergedRegions.add(new CellRangeAddress(currentRowNum,
                                        currentRowNum + maxSubListSize - 1, column, column));
                            }
                        } catch (Exception e) {
                            log.error("导出Excel失败{}", e);
                        }
                    }
                    column++;
                }
            }
            data.addAll(block);
            currentRowNum += maxSubListSize;
        }
        if (!state.statistics.isEmpty() && columnCount > 0) {
            state.statsRowIndex = currentRowNum;
            List<Object> statisticsRow = new ArrayList<Object>(Collections.nCopies(columnCount, null));
            statisticsRow.set(0, "合计");
            for (Map.Entry<Integer, Double> entry : state.statistics.entrySet()) {
                if (entry.getKey() < columnCount) {
                    statisticsRow.set(entry.getKey(), entry.getValue());
                }
            }
            data.add(statisticsRow);
        }
        return data;
    }

    /**
     * 按既有导出语义计算单元格写入值（日期格式、翻译表达式、字典、BigDecimal、处理器、文本/数字/图片）
     */
    private Object toExportCellValue(Object value, Excel attr, int rowIndex, int columnIndex, SheetState state)
    {
        try {
            String dateFormat = attr.dateFormat();
            String readConverterExp = attr.readConverterExp();
            String separator = attr.separator();
            String dictCategory = attr.dictCategory();
            if (StringUtils.isNotEmpty(dateFormat) && StringUtils.isNotNull(value)) {
                return parseDateToStr(dateFormat, value);
            } else if (StringUtils.isNotEmpty(readConverterExp) && StringUtils.isNotNull(value)) {
                return convertByExp(Convert.toStr(value), readConverterExp, separator);
            } else if (StringUtils.isNotEmpty(dictCategory) && StringUtils.isNotNull(value))
            {
                if (!sysDictMap.containsKey(dictCategory + value))
                {
                    String label = convertDictByExp(Convert.toStr(value), dictCategory, separator);
                    sysDictMap.put(dictCategory + value, label);
                }
                return sysDictMap.get(dictCategory + value);
            } else if (value instanceof BigDecimal && -1 != attr.scale())
            {
                return ((BigDecimal) value).setScale(attr.scale(), attr.roundingMode()).doubleValue();
            } else if (!attr.handler().equals(ExcelHandlerAdapter.class))
            {
                state.handlerValues.put(handlerKey(rowIndex, columnIndex), value);
                return null;
            } else if (ColumnType.STRING == attr.cellType() || ColumnType.TEXT == attr.cellType()) {
                String cellValue = Convert.toStr(value);
                // 对于任何以表达式触发字符 =-+@开头的单元格，直接使用tab字符作为前缀，防止CSV注入。
                if (StringUtils.startsWithAny(cellValue, FORMULA_STR)) {
                    cellValue = RegExUtils.replaceFirst(cellValue, FORMULA_REGEX_STR, "\t$0");
                }
                if (value instanceof Collection && StringUtils.equals("[]", cellValue)) {
                    cellValue = StringUtils.EMPTY;
                }
                return StringUtils.isNull(cellValue) ? attr.defaultValue() : cellValue + attr.suffix();
            } else if (ColumnType.NUMERIC == attr.cellType()) {
                if (StringUtils.isNotNull(value)) {
                    return StringUtils.contains(Convert.toStr(value), ".") ? (Object) Convert.toDouble(value)
                            : (Object) Convert.toInt(value);
                }
            } else if (ColumnType.IMAGE == attr.cellType()) {
                state.handlerValues.put(handlerKey(rowIndex, columnIndex), value);
            }
        }
        catch (Exception e)
        {
            log.error("导出Excel失败{}", e);
        }
        return null;
    }

    /**
     * 合计统计信息
     */
    private void addStatisticsData(SheetState state, Integer index, Object value, Excel entity) {
        if (entity != null && entity.isStatistics()) {
            double temp = 0D;
            try {
                temp = Double.valueOf(Convert.toStr(value));
            } catch (NumberFormatException e) {
            }
            Double current = state.statistics.get(index);
            state.statistics.put(index, (current == null ? 0D : current) + temp);
        }
    }

    /**
     * 处理器/图片单元格原始值缓存键
     */
    private static String handlerKey(int rowIndex, int columnIndex) {
        return rowIndex + "_" + columnIndex;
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
        StringBuilder propertyString = new StringBuilder();
        String[] convertSource = converterExp.split(SEPARATOR);
        for (String item : convertSource)
        {
            String[] itemArray = item.split("=");
            if (StringUtils.containsAny(propertyValue, separator))
            {
                for (String value : propertyValue.split(separator))
                {
                    if (itemArray[0].equals(value))
                    {
                        propertyString.append(itemArray[1] + separator);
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
        StringBuilder propertyString = new StringBuilder();
        String[] convertSource = converterExp.split(SEPARATOR);
        for (String item : convertSource)
        {
            String[] itemArray = item.split("=");
            if (StringUtils.containsAny(propertyValue, separator))
            {
                for (String value : propertyValue.split(separator))
                {
                    if (itemArray[1].equals(value))
                    {
                        propertyString.append(itemArray[0] + separator);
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
     * 解析字典值
     *
     * @param dictValue 字典值
     * @param dictCategory 字典类别
     * @param separator 分隔符
     * @return 字典标签
     */
    public static String convertDictByExp(String dictValue, String dictCategory, String separator)
    {
        return DictUtils.getDictLabel(dictCategory, dictValue, separator);
    }

    /**
     * 反向解析值字典值
     *
     * @param dictLabel 字典标签
     * @param dictCategory 字典类别
     * @param separator 分隔符
     * @return 字典值
     */
    public static String reverseDictByExp(String dictLabel, String dictCategory, String separator)
    {
        return DictUtils.getDictValue(dictCategory, dictLabel, separator);
    }

    /**
     * 数据处理器
     *
     * @param value 数据值
     * @param excel 数据注解
     * @return
     */
    public String dataFormatHandlerAdapter(Object value, Excel excel, Cell cell)
    {
        return dataFormatHandlerAdapter(value, excel, cell, this.wb);
    }

    /**
     * 数据处理器（指定工作簿，导出时由 Fesod 上下文提供）
     */
    private String dataFormatHandlerAdapter(Object value, Excel excel, Cell cell, Workbook workbook) {
        try
        {
            Object instance = excel.handler().newInstance();
            Method formatMethod = excel.handler().getMethod("format", Object.class, String[].class, Cell.class, Workbook.class);
            value = formatMethod.invoke(instance, value, excel.args(), cell, workbook);
        }
        catch (Exception e)
        {
            log.error("不能格式化数据 " + excel.handler(), e.getMessage());
        }
        return Convert.toStr(value);
    }

    /**
     * 编码文件名
     */
    public String encodingFilename(String filename)
    {
        return UUID.randomUUID() + "_" + filename + ".xlsx";
    }

    /**
     * 获取下载路径
     *
     * @param filename 文件名称
     */
    public String getAbsoluteFile(String filename)
    {
        String downloadPath = RuoYiConfig.getDownloadPath() + filename;
        File desc = new File(downloadPath);
        if (!desc.getParentFile().exists())
        {
            desc.getParentFile().mkdirs();
        }
        return downloadPath;
    }

    /**
     * 获取bean中的属性值
     *
     * @param vo 实体对象
     * @param field 字段
     * @param excel 注解
     * @return 最终的属性值
     * @throws Exception
     */
    private Object getTargetValue(Object vo, Field field, Excel excel) throws Exception
    {
        field.setAccessible(true);
        Object o = field.get(vo);
        if (StringUtils.isNotEmpty(excel.targetAttr()))
        {
            String target = excel.targetAttr();
            if (target.contains("."))
            {
                String[] targets = target.split("[.]");
                for (String name : targets)
                {
                    o = getValue(o, name);
                }
            }
            else
            {
                o = getValue(o, target);
            }
        }
        return o;
    }

    /**
     * 以类的属性的get方法方法形式获取值
     *
     * @param o
     * @param name
     * @return value
     * @throws Exception
     */
    private Object getValue(Object o, String name) throws Exception
    {
        if (StringUtils.isNotNull(o) && StringUtils.isNotEmpty(name))
        {
            Class<?> clazz = o.getClass();
            Field field = clazz.getDeclaredField(name);
            field.setAccessible(true);
            o = field.get(o);
        }
        return o;
    }

    /**
     * 得到所有定义字段
     */
    private void createExcelField()
    {
        this.fields = getFields();
        this.fields = this.fields.stream().sorted(Comparator.comparing(objects -> ((Excel) objects[1]).sort())).collect(Collectors.toList());
        this.maxHeight = getRowHeight();
    }

    /**
     * 获取字段注解信息
     */
    public List<Object[]> getFields()
    {
        List<Object[]> fields = new ArrayList<Object[]>();
        List<Field> tempFields = new ArrayList<>();
        subFieldsMap = new HashMap<>();
        subMethods = new HashMap<>();
        tempFields.addAll(Arrays.asList(clazz.getSuperclass().getDeclaredFields()));
        tempFields.addAll(Arrays.asList(clazz.getDeclaredFields()));
        if (StringUtils.isNotEmpty(includeFields))
        {
            for (Field field : tempFields)
            {
                if (ArrayUtils.contains(this.includeFields, field.getName()) || field.isAnnotationPresent(Excels.class))
                {
                    addField(fields, field);
                }
            }
        }
        else if (StringUtils.isNotEmpty(excludeFields))
        {
            for (Field field : tempFields)
            {
                if (!ArrayUtils.contains(this.excludeFields, field.getName()))
                {
                    addField(fields, field);
                }
            }
        }
        else
        {
            for (Field field : tempFields)
            {
                addField(fields, field);
            }
        }
        return fields;
    }

    /**
     * 添加字段信息
     */
    public void addField(List<Object[]> fields, Field field)
    {
        // 单注解
        if (field.isAnnotationPresent(Excel.class))
        {
            Excel attr = field.getAnnotation(Excel.class);
            if (attr != null && (attr.type() == Type.ALL || attr.type() == type))
            {
                fields.add(new Object[] { field, attr });
            }
            if (Collection.class.isAssignableFrom(field.getType()))
            {
                String fieldName = field.getName();
                subMethods.put(fieldName, getSubMethod(fieldName, clazz));
                ParameterizedType pt = (ParameterizedType) field.getGenericType();
                Class<?> subClass = (Class<?>) pt.getActualTypeArguments()[0];
                subFieldsMap.put(fieldName, FieldUtils.getFieldsListWithAnnotation(subClass, Excel.class));
            }
        }

        // 多注解
        if (field.isAnnotationPresent(Excels.class))
        {
            Excels attrs = field.getAnnotation(Excels.class);
            Excel[] excels = attrs.value();
            for (Excel attr : excels)
            {
                if (StringUtils.isNotEmpty(includeFields))
                {
                    if (ArrayUtils.contains(this.includeFields, field.getName() + "." + attr.targetAttr())
                            && (attr != null && (attr.type() == Type.ALL || attr.type() == type)))
                    {
                        fields.add(new Object[] { field, attr });
                    }
                }
                else
                {
                    if (!ArrayUtils.contains(this.excludeFields, field.getName() + "." + attr.targetAttr())
                            && (attr != null && (attr.type() == Type.ALL || attr.type() == type)))
                    {
                        fields.add(new Object[] { field, attr });
                    }
                }
            }
        }
    }

    /**
     * 根据注解获取最大行高
     */
    public short getRowHeight()
    {
        double maxHeight = 0;
        for (Object[] os : this.fields)
        {
            Excel excel = (Excel) os[1];
            maxHeight = Math.max(maxHeight, excel.height());
        }
        return (short) (maxHeight * 20);
    }

    /**
     * 获取单元格值
     *
     * @param row 获取的行
     * @param column 获取单元格列号
     * @return 单元格值
     */
    public Object getCellValue(Row row, int column)
    {
        if (row == null)
        {
            return row;
        }
        Object val = "";
        try
        {
            Cell cell = row.getCell(column);
            if (StringUtils.isNotNull(cell))
            {
                if (cell.getCellType() == CellType.NUMERIC || cell.getCellType() == CellType.FORMULA)
                {
                    val = cell.getNumericCellValue();
                    if (DateUtil.isCellDateFormatted(cell))
                    {
                        val = DateUtil.getJavaDate((Double) val); // POI Excel 日期格式转换
                    }
                    else
                    {
                        if ((Double) val % 1 != 0)
                        {
                            val = new BigDecimal(val.toString());
                        }
                        else
                        {
                            val = new DecimalFormat("0").format(val);
                        }
                    }
                }
                else if (cell.getCellType() == CellType.STRING)
                {
                    val = cell.getStringCellValue();
                }
                else if (cell.getCellType() == CellType.BOOLEAN)
                {
                    val = cell.getBooleanCellValue();
                }
                else if (cell.getCellType() == CellType.ERROR)
                {
                    val = cell.getErrorCellValue();
                }

            }
        }
        catch (Exception e)
        {
            return val;
        }
        return val;
    }

    /**
     * 判断是否是空行
     *
     * @param row 判断的行
     * @return
     */
    private boolean isRowEmpty(Row row)
    {
        if (row == null)
        {
            return true;
        }
        for (int i = row.getFirstCellNum(); i < row.getLastCellNum(); i++)
        {
            Cell cell = row.getCell(i);
            if (cell != null && cell.getCellType() != CellType.BLANK)
            {
                return false;
            }
        }
        return true;
    }

    /**
     * 获取Excel2003图片
     *
     * @param sheet 当前sheet对象
     * @param workbook 工作簿对象
     * @return Map key:图片单元格索引（1_1）String，value:图片流PictureData
     */
    public static Map<String, List<PictureData>> getSheetPictures03(HSSFSheet sheet, HSSFWorkbook workbook)
    {
        Map<String, List<PictureData>> sheetIndexPicMap = new HashMap<>();
        List<HSSFPictureData> pictures = workbook.getAllPictures();
        if (!pictures.isEmpty() && sheet.getDrawingPatriarch() != null)
        {
            for (HSSFShape shape : sheet.getDrawingPatriarch().getChildren())
            {
                if (shape instanceof HSSFPicture)
                {
                    HSSFPicture pic = (HSSFPicture) shape;
                    HSSFClientAnchor anchor = (HSSFClientAnchor) pic.getAnchor();
                    String picIndex = anchor.getRow1() + "_" + anchor.getCol1();
                    sheetIndexPicMap.computeIfAbsent(picIndex, k -> new ArrayList<>()).add(pic.getPictureData());
                }
            }
        }
        return sheetIndexPicMap;
    }

    /**
     * 获取Excel2007图片
     *
     * @param sheet 当前sheet对象
     * @param workbook 工作簿对象
     * @return Map key:图片单元格索引（1_1）String，value:图片流PictureData
     */
    public static Map<String, List<PictureData>> getSheetPictures07(XSSFSheet sheet, XSSFWorkbook workbook)
    {
        Map<String, List<PictureData>> sheetIndexPicMap = new HashMap<>();
        for (POIXMLDocumentPart dr : sheet.getRelations())
        {
            if (dr instanceof XSSFDrawing)
            {
                XSSFDrawing drawing = (XSSFDrawing) dr;
                for (XSSFShape shape : drawing.getShapes())
                {
                    if (shape instanceof XSSFPicture)
                    {
                        XSSFPicture pic = (XSSFPicture) shape;
                        XSSFClientAnchor anchor = pic.getPreferredSize();
                        CTMarker ctMarker = anchor.getFrom();
                        String picIndex = ctMarker.getRow() + "_" + ctMarker.getCol();
                        sheetIndexPicMap.computeIfAbsent(picIndex, k -> new ArrayList<>()).add(pic.getPictureData());
                    }
                }
            }
        }
        return sheetIndexPicMap;
    }

    /**
     * 格式化不同类型的日期对象
     *
     * @param dateFormat 日期格式
     * @param val 被格式化的日期对象
     * @return 格式化后的日期字符
     */
    public String parseDateToStr(String dateFormat, Object val)
    {
        if (val == null)
        {
            return "";
        }
        String str;
        if (val instanceof Date)
        {
            str = DateUtils.parseDateToStr(dateFormat, (Date) val);
        }
        else if (val instanceof LocalDateTime)
        {
            str = DateUtils.parseDateToStr(dateFormat, DateUtils.toDate((LocalDateTime) val));
        }
        else if (val instanceof LocalDate)
        {
            str = DateUtils.parseDateToStr(dateFormat, DateUtils.toDate((LocalDate) val));
        }
        else
        {
            str = val.toString();
        }
        return str;
    }

    /**
     * 是否有对象的子列表
     */
    public boolean isSubList()
    {
        return !StringUtils.isEmpty(subFieldsMap);
    }

    /**
     * 获取集合的值
     */
    public int getListCellValue(Object obj)
    {
        Collection<?> value;
        int max = 0;
        try
        {
            for (String s : subMethods.keySet())
            {
                value = (Collection<?>) subMethods.get(s).invoke(obj);
                if (value.size() > max)
                {
                    max = value.size();
                }
            }
        }
        catch (Exception e)
        {
            return 0;
        }
        return max;
    }

    /**
     * 获取子列表最大数
     */
    private int getCurrentMaxSubListSize(T vo) {
        int maxSubListSize = 1;
        for (Object[] os : fields) {
            Field field = (Field) os[0];
            if (Collection.class.isAssignableFrom(field.getType())) {
                try {
                    Collection<?> subList = (Collection<?>) getTargetValue(vo, field, (Excel) os[1]);
                    if (subList != null && !subList.isEmpty()) {
                        maxSubListSize = Math.max(maxSubListSize, subList.size());
                    }
                } catch (Exception e) {
                    log.error("获取集合大小失败", e);
                }
            }
        }
        return maxSubListSize;
    }

    /**
     * 获取对象的子列表方法
     *
     * @param name 名称
     * @param pojoClass 类对象
     * @return 子列表方法
     */
    public Method getSubMethod(String name, Class<?> pojoClass)
    {
        StringBuffer getMethodName = new StringBuffer("get");
        getMethodName.append(name.substring(0, 1).toUpperCase());
        getMethodName.append(name.substring(1));
        Method method = null;
        try
        {
            method = pojoClass.getMethod(getMethodName.toString());
        }
        catch (Exception e)
        {
            log.error("获取对象异常{}", e.getMessage());
        }
        return method;
    }

    /**
     * 获取图片类型,设置图片插入类型
     */
    public int getImageType(byte[] value) {
        String type = FileTypeUtils.getFileExtendName(value);
        if ("JPG".equalsIgnoreCase(type)) {
            return Workbook.PICTURE_TYPE_JPEG;
        } else if ("PNG".equalsIgnoreCase(type)) {
            return Workbook.PICTURE_TYPE_PNG;
        }
        return Workbook.PICTURE_TYPE_JPEG;
    }

    /**
     * 获取画布
     */
    public static Drawing<?> getDrawingPatriarch(Sheet sheet) {
        if (sheet.getDrawingPatriarch() == null) {
            sheet.createDrawingPatriarch();
        }
        return sheet.getDrawingPatriarch();
    }

    /**
     * 在单元格内绘制图片（图片地址以逗号分隔）
     */
    private void drawImage(Cell cell, Object value) {
        String propertyValue = Convert.toStr(value);
        if (StringUtils.isEmpty(propertyValue)) {
            return;
        }
        List<String> imagePaths = StringUtils.str2List(propertyValue, SEPARATOR);
        for (String imagePath : imagePaths) {
            byte[] data = ImageUtils.getImage(imagePath);
            if (data == null) {
                continue;
            }
            ClientAnchor anchor = new XSSFClientAnchor(0, 0, 0, 0, cell.getColumnIndex(), cell.getRowIndex(),
                    cell.getColumnIndex() + 1, cell.getRowIndex() + 1);
            getDrawingPatriarch(cell.getSheet()).createPicture(anchor,
                    cell.getSheet().getWorkbook().addPicture(data, getImageType(data)));
        }
    }

    /**
     * 按工作簿准备样式缓存
     */
    private void prepareStyles(Workbook workbook) {
        if (this.styleWorkbook != workbook) {
            this.styleWorkbook = workbook;
            this.styles = new HashMap<String, CellStyle>();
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
     * 合计行样式
     */
    private CellStyle totalStyle(Workbook workbook) {
        prepareStyles(workbook);
        CellStyle style = styles.get("total");
        if (style == null) {
            style = workbook.createCellStyle();
            style.setAlignment(HorizontalAlignment.CENTER);
            style.setVerticalAlignment(VerticalAlignment.CENTER);
            style.setDataFormat(workbook.createDataFormat().getFormat("######0.00"));
            Font totalFont = workbook.createFont();
            totalFont.setFontName("Arial");
            totalFont.setFontHeightInPoints((short) 10);
            style.setFont(totalFont);
            styles.put("total", style);
        }
        return style;
    }

    /**
     * 表头样式
     */
    private CellStyle headerStyle(Workbook workbook, Excel attr) {
        prepareStyles(workbook);
        String key = StringUtils.format("header_{}_{}", attr.headerColor(), attr.headerBackgroundColor());
        CellStyle style = styles.get(key);
        if (style == null) {
            style = workbook.createCellStyle();
            style.setAlignment(HorizontalAlignment.CENTER);
            style.setVerticalAlignment(VerticalAlignment.CENTER);
            setThinBorders(style);
            style.setFillForegroundColor(attr.headerBackgroundColor().index);
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            Font headerFont = workbook.createFont();
            headerFont.setFontName("Arial");
            headerFont.setFontHeightInPoints((short) 10);
            headerFont.setBold(true);
            headerFont.setColor(attr.headerColor().index);
            style.setFont(headerFont);
            // 设置表格头单元格文本形式
            style.setDataFormat(workbook.createDataFormat().getFormat("@"));
            styles.put(key, style);
        }
        return style;
    }

    /**
     * 数据样式键
     */
    private String dataStyleKey(Excel attr) {
        return StringUtils.format("data_{}_{}_{}_{}_{}", attr.align(), attr.color(), attr.backgroundColor(),
                attr.cellType(), attr.wrapText());
    }

    /**
     * 数据样式
     */
    private CellStyle dataStyle(Workbook workbook, Excel attr) {
        prepareStyles(workbook);
        String key = dataStyleKey(attr);
        CellStyle style = styles.get(key);
        if (style == null) {
            style = workbook.createCellStyle();
            style.setAlignment(attr.align());
            style.setVerticalAlignment(VerticalAlignment.CENTER);
            setThinBorders(style);
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            style.setFillForegroundColor(attr.backgroundColor().getIndex());
            style.setWrapText(attr.wrapText());
            Font dataFont = workbook.createFont();
            dataFont.setFontName("Arial");
            dataFont.setFontHeightInPoints((short) 10);
            dataFont.setColor(attr.color().index);
            style.setFont(dataFont);
            if (ColumnType.TEXT == attr.cellType()) {
                style.setDataFormat(workbook.createDataFormat().getFormat("@"));
            }
            styles.put(key, style);
        }
        return style;
    }

    /**
     * 日期格式数据样式（克隆基础数据样式并追加日期格式）
     */
    private CellStyle dateStyle(Workbook workbook, Excel attr) {
        prepareStyles(workbook);
        String key = dataStyleKey(attr) + "|" + attr.dateFormat();
        CellStyle style = styles.get(key);
        if (style == null) {
            style = workbook.createCellStyle();
            style.cloneStyleFrom(dataStyle(workbook, attr));
            style.setDataFormat(workbook.createDataFormat().getFormat(attr.dateFormat()));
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

    /**
     * 设置列宽与单元格提示/下拉框
     */
    private void applyColumnValidation(Workbook workbook, Sheet sheet, Excel attr, int column) {
        if (attr.name().indexOf("注：") >= 0) {
            sheet.setColumnWidth(column, 6000);
        } else {
            // 设置列宽
            sheet.setColumnWidth(column, (int) ((attr.width() + 0.72) * 256));
        }
        if (StringUtils.isNotEmpty(attr.prompt()) || attr.combo().length > 0 || attr.comboReadDict()) {
            String[] comboArray = attr.combo();
            if (attr.comboReadDict()) {
                if (!sysDictMap.containsKey("combo_" + attr.dictCategory())) {
                    String labels = DictUtils.getDictLabels(attr.dictCategory());
                    sysDictMap.put("combo_" + attr.dictCategory(), labels);
                }
                String val = sysDictMap.get("combo_" + attr.dictCategory());
                comboArray = StringUtils.split(val, DictUtils.SEPARATOR);
            }
            if (comboArray.length > 15 || StringUtils.join(comboArray).length() > 255) {
                // 如果下拉数大于15或字符串长度大于255，则使用一个新sheet存储，避免生成的模板下拉值获取不到
                setXSSFValidationWithHidden(workbook, sheet, comboArray, attr.prompt(), 1, 100, column, column);
            } else {
                // 提示信息或只能选择不能输入的列内容.
                setPromptOrValidation(sheet, comboArray, attr.prompt(), 1, 100, column, column);
            }
        }
    }

    /**
     * 设置 POI XSSFSheet 单元格提示或选择框
     *
     * @param sheet         表单
     * @param textlist      下拉框显示的内容
     * @param promptContent 提示内容
     * @param firstRow      开始行
     * @param endRow        结束行
     * @param firstCol      开始列
     * @param endCol        结束列
     */
    public void setPromptOrValidation(Sheet sheet, String[] textlist, String promptContent, int firstRow, int endRow,
                                      int firstCol, int endCol) {
        DataValidationHelper helper = sheet.getDataValidationHelper();
        DataValidationConstraint constraint = textlist.length > 0 ? helper.createExplicitListConstraint(textlist) : helper.createCustomConstraint("DD1");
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
     * 设置某些列的值只能输入预制的数据,显示下拉框（兼容超出一定数量的下拉框）.
     *
     * @param workbook      工作簿
     * @param sheet         要设置的sheet.
     * @param textlist      下拉框显示的内容
     * @param promptContent 提示内容
     * @param firstRow      开始行
     * @param endRow        结束行
     * @param firstCol      开始列
     * @param endCol        结束列
     */
    private void setXSSFValidationWithHidden(Workbook workbook, Sheet sheet, String[] textlist, String promptContent,
                                             int firstRow, int endRow, int firstCol, int endCol) {
        String hideSheetName = "combo_" + firstCol + "_" + endCol;
        String hideSheetDataName = hideSheetName + "_data";
        Sheet hideSheet = workbook.getSheet(hideSheetName);
        if (hideSheet == null) {
            hideSheet = workbook.createSheet(hideSheetName); // 用于存储 下拉菜单数据
            for (int i = 0; i < textlist.length; i++) {
                hideSheet.createRow(i).createCell(0).setCellValue(textlist[i]);
            }
            // 创建名称，可被其他单元格引用
            if (workbook.getName(hideSheetDataName) == null) {
                Name name = workbook.createName();
                name.setNameName(hideSheetDataName);
                name.setRefersToFormula(hideSheetName + "!$A$1:$A$" + textlist.length);
            }
        }

        DataValidationHelper helper = sheet.getDataValidationHelper();
        // 加载下拉列表内容
        DataValidationConstraint constraint = helper.createFormulaListConstraint(hideSheetDataName);
        // 设置数据有效性加载在哪个单元格上,四个参数分别是：起始行、终止行、起始列、终止列
        CellRangeAddressList regions = new CellRangeAddressList(firstRow, endRow, firstCol, endCol);
        // 数据有效性对象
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
        // 设置hiddenSheet隐藏
        workbook.setSheetHidden(workbook.getSheetIndex(hideSheet), true);
    }

    /**
     * 列描述
     */
    private static class ColumnMeta {
        /**
         * 注解
         */
        private Excel attr;

        /**
         * 字段（子列表列为子字段）
         */
        private Field field;

        /**
         * 表头名称（列优先，一行或两行）
         */
        private final List<String> headNames = new ArrayList<String>();
    }

    /**
     * 当前 Sheet 的导出状态
     */
    private static class SheetState {
        /**
         * 列信息
         */
        private final List<ColumnMeta> columns = new ArrayList<ColumnMeta>();

        /**
         * 每一行表头对应的注解
         */
        private final List<List<Excel>> headAttrs = new ArrayList<List<Excel>>();

        /**
         * 合并区域（表头合并与数据合并）
         */
        private final List<CellRangeAddress> mergedRegions = new ArrayList<CellRangeAddress>();

        /**
         * 处理器/图片单元格原始值（key: 行_列）
         */
        private final Map<String, Object> handlerValues = new HashMap<String, Object>();

        /**
         * 统计信息（列 -> 合计值）
         */
        private final Map<Integer, Double> statistics = new HashMap<Integer, Double>();

        /**
         * 是否为子列表导出
         */
        private boolean subList;

        /**
         * 标题
         */
        private String title;

        /**
         * 表头行数
         */
        private int headRowCount;

        /**
         * 数据起始行
         */
        private int dataStartRow;

        /**
         * 合计行行号（无合计时为-1）
         */
        private int statsRowIndex = -1;

        /**
         * 数据行高度
         */
        private short maxHeight;
    }

    /**
     * Fesod 写出处理器：负责标题、列宽、数据校验、合并区域、表头与数据样式、处理器与图片
     */
    private static class ExportWriteHandler implements SheetWriteHandler, RowWriteHandler, CellWriteHandler {
        private final ExcelUtil<?> util;

        private final SheetState state;

        private ExportWriteHandler(ExcelUtil<?> util, SheetState state) {
            this.util = util;
            this.state = state;
        }

        @Override
        public void afterSheetCreate(SheetWriteHandlerContext context) {
            Workbook workbook = context.getWriteWorkbookHolder().getWorkbook();
            Sheet sheet = context.getWriteSheetHolder().getSheet();
            util.prepareStyles(workbook);
            // 标题行
            if (StringUtils.isNotEmpty(state.title)) {
                Row titleRow = sheet.createRow(0);
                titleRow.setHeightInPoints(30);
                Cell titleCell = titleRow.createCell(0);
                titleCell.setCellStyle(util.titleStyle(workbook));
                titleCell.setCellValue(state.title);
            }
            // 列宽、提示/下拉框与子列表默认列样式
            for (int i = 0; i < state.columns.size(); i++) {
                ColumnMeta column = state.columns.get(i);
                util.applyColumnValidation(workbook, sheet, column.attr, i);
                if (state.subList) {
                    // 填充默认样式，防止合并单元格样式失效
                    sheet.setDefaultColumnStyle(i, util.dataStyle(workbook, column.attr));
                }
            }
            // 标题合并
            if (StringUtils.isNotEmpty(state.title) && !state.columns.isEmpty()) {
                sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, state.columns.size() - 1));
            }
            // 表头与数据合并
            for (CellRangeAddress region : state.mergedRegions) {
                sheet.addMergedRegion(region);
            }
        }

        @Override
        public void afterRowCreate(RowWriteHandlerContext context) {
            if (!Boolean.TRUE.equals(context.getHead())) {
                Integer rowIndex = context.getRowIndex();
                if (state.statsRowIndex < 0 || rowIndex == null || rowIndex.intValue() != state.statsRowIndex) {
                    context.getRow().setHeight(state.maxHeight);
                }
            }
        }

        @Override
        public void afterCellDispose(CellWriteHandlerContext context) {
            Cell cell = context.getCell();
            Integer rowIndex = context.getRowIndex();
            Integer columnIndex = context.getColumnIndex();
            if (cell == null || rowIndex == null || columnIndex == null) {
                return;
            }
            Workbook workbook = context.getWriteWorkbookHolder().getWorkbook();
            // 表头样式
            if (Boolean.TRUE.equals(context.getHead())) {
                Integer relativeRowIndex = context.getRelativeRowIndex();
                if (relativeRowIndex != null && relativeRowIndex < state.headAttrs.size()) {
                    List<Excel> attrs = state.headAttrs.get(relativeRowIndex);
                    if (columnIndex < attrs.size()) {
                        cell.setCellStyle(util.headerStyle(workbook, attrs.get(columnIndex)));
                    }
                }
                return;
            }
            if (columnIndex >= state.columns.size()) {
                return;
            }
            // 合计行样式
            if (state.statsRowIndex >= 0 && rowIndex.intValue() == state.statsRowIndex) {
                if (columnIndex == 0 || state.statistics.containsKey(columnIndex)) {
                    cell.setCellStyle(util.totalStyle(workbook));
                }
                return;
            }
            ColumnMeta column = state.columns.get(columnIndex);
            Excel attr = column.attr;
            if (!attr.isExport()) {
                return;
            }
            cell.setCellStyle(StringUtils.isNotEmpty(attr.dateFormat()) ? util.dateStyle(workbook, attr)
                    : util.dataStyle(workbook, attr));
            String key = handlerKey(rowIndex, columnIndex);
            if (ColumnType.IMAGE == attr.cellType()) {
                util.drawImage(cell, state.handlerValues.get(key));
            } else if (!attr.handler().equals(ExcelHandlerAdapter.class)) {
                String value = util.dataFormatHandlerAdapter(state.handlerValues.get(key), attr, cell, workbook);
                if (value != null) {
                    cell.setCellValue(value);
                }
            }
        }
    }
}
