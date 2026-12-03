
package store_management.dto;

import java.math.BigDecimal;

// 月別売上集計の結果を受け取るProjection
public interface MonthlySalesSummary {

	// 売上対象月
	String getSalesMonth();

	// 月間売上合計
	Long getTotalAmount();

	// 月間売上目標
	Long getTargetAmount();

	// 目標達成率
	BigDecimal getAchievementRate();

}
