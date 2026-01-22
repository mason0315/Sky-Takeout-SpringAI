package com.sky.service;

import com.sky.vo.*;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;

/**
 * @author xvhaiyang
 * @version 1.0
 * {@code @description:}
 * @since 2026-01-22
 */
@Service
public interface ReportService {

   public TurnoverReportVO turnoverStatistics(LocalDate beginTime, LocalDate endTime);

   UserReportVO userStatistics(LocalDate begin, LocalDate end);

   OrderReportVO ordersStatistics(LocalDate begin, LocalDate end);

   SalesTop10ReportVO top10(LocalDate begin, LocalDate end);

   void exportBusinessData(HttpServletResponse response) throws IOException;
}
