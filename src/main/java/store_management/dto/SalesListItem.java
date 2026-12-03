package store_management.dto;

import java.time.LocalDateTime;

// 売上一覧画面に表示する情報を取得するためのProjection
public interface SalesListItem {

	// 売上ID
	Long getId();

	// 担当スタッフID
	Long getStaffId();

	// 担当スタッフ名
	String getStaffName();

	// 売上日時
	LocalDateTime getSaleDate();

	// 商品名
	String getItemName();

	// 売上金額
	Long getAmount();
}