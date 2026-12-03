
package store_management.dto;

// スタッフ別の売上集計結果を受け取るProjection
public interface StaffSalesSummary {

	// スタッフID
	Long getStaffId();

	// スタッフ名
	String getStaffName();

	// スタッフごとの売上合計
	Long getTotalAmount();

}
