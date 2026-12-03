
package store_management.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

// 売上詳細画面に表示する商品内訳を保持するDTO
@Getter
@AllArgsConstructor
public class SalesDetailItem {

	// 商品名（売上登録時点の名称）
	private String productName;

	// 商品単価（売上登録時点の価格）
	private Long unitPrice;

	// 販売数量
	private Integer quantity;

	// 商品ごとの小計
	private Long subtotal;
}
