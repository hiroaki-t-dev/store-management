
package store_management.dto;

// スタッフ別の月間売上集計結果を受け取るProjection
public interface StaffMonthlySalesSummary {

	// 売上対象月
	String getSalesMonth();

	// 月間売上合計
	Long getTotalAmount();

}
