
package store_management.dto;

import lombok.Getter;
import lombok.Setter;

// 商品登録画面の入力情報を保持するForm
@Getter
@Setter
public class ProductForm {

	// 商品名
	private String name;

	// 商品価格
	private Long price;
}
