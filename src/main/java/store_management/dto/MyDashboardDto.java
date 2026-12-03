package store_management.dto;

import java.math.BigDecimal;
import java.time.YearMonth;

import lombok.AllArgsConstructor;
import lombok.Getter;

// USER向けダッシュボードに表示する情報をまとめるDTO
@Getter
@AllArgsConstructor
public class MyDashboardDto {

	// 集計対象の年月
	private YearMonth currentMonth;

	// 今月の売上合計
	private Long monthlySalesAmount;

	// 今月の個人売上目標（未設定の場合はnull）
	private Long targetAmount;

	// 目標達成率（目標未設定の場合はnull）
	private BigDecimal achievementRate;
}