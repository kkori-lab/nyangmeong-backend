package com.nyangmeong.expense.dto;

import java.util.List;

/**
 * [가계부 월 통계]
 * - mmExpndLimAmt가 null이면 한도 미설정
 * - lastMonthTotalExpndAmt는 이 달 이전 지출이 없으면(첫 달) null
 * - 공용 지출은 pets에 안 넣고 commonTotalExpndAmt로 따로
 */
public record ExpenseStatisticsResponse(
        Long totalExpndAmt,
        Long mmExpndLimAmt,
        Long lastMonthTotalExpndAmt,
        List<ExpenseStatisticsDayItem> days,
        List<ExpenseStatisticsCategoryItem> categories,
        List<ExpenseStatisticsPetItem> pets,
        Long commonTotalExpndAmt,
        List<ExpenseSummary> topExpenses) {
}
