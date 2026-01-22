package com.sky.service.impl;

import com.sky.entity.Orders;
import com.sky.exception.BaseException;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.ReportService;
import com.sky.service.WorkspaceService;
import com.sky.vo.*;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author xvhaiyang
 * @version 1.0
 * {@code @description:}
 * @since 2026-01-22
 */
@Service
public class ReportServiceImpl implements ReportService {
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private WorkspaceService workspaceService;

    /**
     * 营业额统计
     *
     * @param beginTime
     * @param endTime
     * @return
     */
    @Override
    public TurnoverReportVO turnoverStatistics(LocalDate beginTime, LocalDate endTime) {
        // 添加参数验证
        if (beginTime == null || endTime == null) {
            throw new BaseException("起始时间或结束时间不能为空");
        }

        // 如果开始时间大于结束时间，则交换它们
        if (beginTime.isAfter(endTime)) {
            LocalDate temp = beginTime;
            beginTime = endTime;
            endTime = temp;
        }

        List<LocalDate> dateList = new ArrayList<>();
        dateList.add(beginTime);
        LocalDate currentDate = beginTime; // 使用临时变量避免修改原始值
        while (!currentDate.equals(endTime)) {
            currentDate = currentDate.plusDays(1);
            dateList.add(currentDate);
        }
        List<Double> turnoverList = new ArrayList<>();
        for (LocalDate date : dateList) {
            LocalDateTime begin = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime end = LocalDateTime.of(date, LocalTime.MAX);
            Map<String, Object> map = new HashMap<>();
            map.put("beginTime", begin);  // 修改参数名为 beginTime，与XML中的参数名匹配
            map.put("endTime", end);      // 修改参数名为 endTime，与XML中的参数名匹配
            map.put("status", Orders.COMPLETED); // 使用 COMPLETED 状态
            Double turnover = orderMapper.sumByMap(map);
            turnover = turnover == null ? 0.0 : turnover;
            turnoverList.add(turnover);
        }
        String dateListString = String.join(",", dateList.stream().map(LocalDate::toString).toArray(String[]::new));
        String turnoverListString = String.join(",", turnoverList.stream().map(String::valueOf).toArray(String[]::new));
        return TurnoverReportVO.builder()
                .dateList(dateListString)
                .turnoverList(turnoverListString)
                .build();
    }

    /**
     * 用户统计
     *
     * @param beginTime
     * @param endTime
     * @return
     */
    @Override
    public UserReportVO userStatistics(LocalDate beginTime, LocalDate endTime) {
        // 添加参数验证
        if (beginTime == null || endTime == null) {
            throw new BaseException("起始时间或结束时间不能为空");
        }

        // 如果开始时间大于结束时间，则交换它们
        if (beginTime.isAfter(endTime)) {
            LocalDate temp = beginTime;
            beginTime = endTime;
            endTime = temp;
        }

        List<LocalDate> dateList = new ArrayList<>();
        dateList.add(beginTime);
        LocalDate currentDate = beginTime; // 使用临时变量避免修改原始值
        while (!currentDate.equals(endTime)) {
            currentDate = currentDate.plusDays(1);
            dateList.add(currentDate);
        }
        List<Integer> totalUserList = new ArrayList<>();
        List<Integer> newUserList = new ArrayList<>();
        for (LocalDate date : dateList) {
            LocalDateTime begin = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime end = LocalDateTime.of(date, LocalTime.MAX);
            Map<String, Object> map = new HashMap<>();
            map.put("beginTime", begin);  // 修改参数名为 beginTime，与XML中的参数名匹配
            map.put("endTime", end);      // 修改参数名为 endTime，与XML中的参数名匹配
            Integer totalUser = userMapper.countTotal(map);
            Integer newUser = userMapper.countNewUser(map);
            newUser = newUser == null ? 0 : newUser;
            totalUser = totalUser == null ? 0 : totalUser;
            totalUserList.add(totalUser);
            newUserList.add(newUser);
        }
        String dateListString = String.join(",", dateList.stream().map(LocalDate::toString).toArray(String[]::new));
        String totalUserListString = String.join(",", totalUserList.stream().map(String::valueOf).toArray(String[]::new));
        String newUserListString = String.join(",", newUserList.stream().map(String::valueOf).toArray(String[]::new));
        return UserReportVO.builder()
                .dateList(dateListString)
                .totalUserList(totalUserListString)
                .newUserList(newUserListString)
                .build();
    }

    /**
     * 订单统计
     *
     * @param beginTime
     * @param endTime
     * @return
     */
    @Override
    public OrderReportVO ordersStatistics(LocalDate beginTime, LocalDate endTime) {
        // 添加参数验证
        if (beginTime == null || endTime == null) {
            throw new BaseException("起始时间或结束时间不能为空");
        }

        // 如果开始时间大于结束时间，则交换它们
        if (beginTime.isAfter(endTime)) {
            LocalDate temp = beginTime;
            beginTime = endTime;
            endTime = temp;
        }

        List<LocalDate> dateList = new ArrayList<>();
        dateList.add(beginTime);
        LocalDate currentDate = beginTime; // 使用临时变量避免修改原始值
        while (!currentDate.equals(endTime)) {
            currentDate = currentDate.plusDays(1);
            dateList.add(currentDate);
        }
        List<Integer> orderCountList = new ArrayList<>();
        List<Integer> validOrderCountList = new ArrayList<>();
        for (LocalDate date : dateList) {
            LocalDateTime begin = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime end = LocalDateTime.of(date, LocalTime.MAX);

            // 查询总订单数
            Map<String, Object> totalMap = new HashMap<>();
            totalMap.put("beginTime", begin);
            totalMap.put("endTime", end);
            Integer totalOrderCount = orderMapper.countTotal(totalMap);

            // 查询有效订单数
            Map<String, Object> validMap = new HashMap<>();
            validMap.put("beginTime", begin);
            validMap.put("endTime", end);
            validMap.put("status", Orders.COMPLETED);
            Integer validOrderCount = orderMapper.countValid(validMap);
            orderCountList.add(totalOrderCount);
            validOrderCountList.add(validOrderCount);
        }
        String dateListString = String.join(",", dateList.stream().map(LocalDate::toString).toArray(String[]::new));
        String orderCountListString = String.join(",", orderCountList.stream().map(String::valueOf).toArray(String[]::new));
        String validOrderCountListString = String.join(",", validOrderCountList.stream().map(String::valueOf).toArray(String[]::new));

        // 计算总体订单完成率
        int totalOrderCountSum = orderCountList.stream().mapToInt(Integer::intValue).sum();
        int validOrderCountSum = validOrderCountList.stream().mapToInt(Integer::intValue).sum();
        double orderCompletionRate = (totalOrderCountSum > 0) ? (double) validOrderCountSum / totalOrderCountSum : 0.0;

        return OrderReportVO.builder()
                .dateList(dateListString)
                .orderCountList(orderCountListString)
                .validOrderCountList(validOrderCountListString)
                .totalOrderCount(totalOrderCountSum)
                .validOrderCount(validOrderCountSum)
                .orderCompletionRate(orderCompletionRate)
                .build();
    }

    /**
     * 销量排名
     * @param beginTime
     * @param endTime
     * @return
     */
    @Override
    public SalesTop10ReportVO top10(LocalDate beginTime, LocalDate endTime) {
        // 添加参数验证
        if (beginTime == null || endTime == null) {
            throw new BaseException("起始时间或结束时间不能为空");
        }

        // 如果开始时间大于结束时间，则交换它们
        if (beginTime.isAfter(endTime)) {
            LocalDate temp = beginTime;
            beginTime = endTime;
            endTime = temp;
        }

        Map<String, Object> map = new HashMap<>();
        map.put("beginTime", LocalDateTime.of(beginTime, LocalTime.MIN));
        map.put("endTime", LocalDateTime.of(endTime, LocalTime.MAX));
        map.put("status", Orders.COMPLETED);

        List<Map<String, Object>> top10List = orderMapper.getSalesTop10ByTime(map);

        List<String> nameList = new ArrayList<>();
        List<Integer> numberList = new ArrayList<>();

        for (Map<String, Object> item : top10List) {
            nameList.add((String) item.get("name"));
            numberList.add(((Number) item.get("number")).intValue());
        }

        String nameListString = String.join(",", nameList);
        String numberListString = String.join(",", numberList.stream().map(String::valueOf).toArray(String[]::new));
        return SalesTop10ReportVO.builder()
                .nameList(nameListString)
                .numberList(numberListString)
                .build();
    }

    @Override
    public void exportBusinessData(HttpServletResponse response) throws IOException {
        //查询数据库 获取近30天的运营数据
        LocalDate beginTime = LocalDate.now().minusDays(30);
        LocalDate endTime = LocalDate.now().minusDays(1);

        //查询概览数据
        BusinessDataVO businessDataVO = workspaceService.getBusinessData(LocalDateTime.of(beginTime, LocalTime.MIN), LocalDateTime.of(endTime, LocalTime.MAX));

        //通过POI 操作Excel
        InputStream in=this.getClass().getClassLoader().getResourceAsStream("template/运营数据报表模板.xlsx");
        //
        XSSFWorkbook workbook=new XSSFWorkbook(in);
        XSSFSheet sheet = workbook.getSheet("sheet1");
        XSSFRow row = sheet.getRow(3);
        row.getCell(2).setCellValue(businessDataVO.getTurnover());
        row.getCell(4).setCellValue(businessDataVO.getOrderCompletionRate() );
        row.getCell(6).setCellValue(businessDataVO.getNewUsers());
        row = sheet.getRow(4);
        row.getCell(2).setCellValue(businessDataVO.getValidOrderCount());
        row.getCell(4).setCellValue(businessDataVO.getUnitPrice());

        //填写详细数据
        for(int i=0;i<30;i++){
            LocalDateTime begin = LocalDateTime.of(beginTime.plusDays(i), LocalTime.MIN);
            LocalDateTime end = LocalDateTime.of(beginTime.plusDays(i), LocalTime.MAX);
            Map<String, Object> map = new HashMap<>();
            map.put("beginTime", begin);
            map.put("endTime", end);
            map.put("status", Orders.COMPLETED);
            LocalDate date = beginTime.plusDays(i);
            row = sheet.getRow(7+i);
            row.getCell(1).setCellValue(date.toString());
            row.getCell(2).setCellValue(businessDataVO.getTurnover());
            row.getCell(3).setCellValue(businessDataVO.getValidOrderCount());
            row.getCell(4).setCellValue(businessDataVO.getOrderCompletionRate());
            row.getCell(5).setCellValue(businessDataVO.getUnitPrice());
            row.getCell(6).setCellValue(businessDataVO.getNewUsers());
        }
        //通过输出流将数据写入到浏览器
        ServletOutputStream out = response.getOutputStream();
        workbook.write(out);

        //关闭
        out.close();
        workbook.close();
        in.close();
    }
}
