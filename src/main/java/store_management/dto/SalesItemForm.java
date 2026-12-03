
package store_management.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

// 売上登録・編集時の商品ごとの入力情報を保持するDTO
@Getter
@Setter
public class SalesItemForm {

	// 商品マスターの商品ID（手入力商品の場合はnull）
	private Long productId;

	// 手入力商品かどうか
	private boolean manualEntry;

	// 実際に販売した商品名
	@NotBlank(message = "商品名を入力してください")
	@Size(max = 100, message = "商品名は100文字以内で入力してください")
	private String productName;

	// 実際に販売した単価
	@NotNull(message = "単価を入力してください")
	@Positive(message = "単価は1円以上を入力してください")
	private Long unitPrice;

	// 商品の販売数量
	@NotNull(message = "数量を入力してください")
	@Positive(message = "数量は1以上を入力してください")
	private Integer quantity;
}
