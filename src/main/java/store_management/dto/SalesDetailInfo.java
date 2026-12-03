
package store_management.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;

// 売上詳細画面に表示する売上情報を保持するDTO
@Getter
@AllArgsConstructor
public class SalesDetailInfo {

	// 売上ID
	private Long id;

	// 担当スタッフID
	private Long staffId;

	// 担当スタッフ名
	private String staffName;

	// 売上日時
	private LocalDateTime saleDate;

	// 売上合計金額
	private Long amount;
}
