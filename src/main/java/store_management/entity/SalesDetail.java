
package store_management.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.Getter;
import lombok.Setter;

// 売上明細を管理するEntity
@Entity
@Table(name = "sales_details")
@Getter
@Setter
public class SalesDetail {

	// 売上明細ID（主キー）
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// この明細が属する売上ID
	@NotNull
	@Positive
	@Column(name = "sales_id", nullable = false)
	private Long salesId;

	// 販売した商品のID（手入力商品の場合はnull）
	@Column(name = "product_id")
	private Long productId;

	// 販売時点の商品名
	// 商品マスターの商品名が変更されても過去の情報を保持する
	@Column(name = "product_name", nullable = false, length = 100)
	private String productName;

	// 販売時点の商品の単価
	@Column(name = "unit_price", nullable = false)
	private Long unitPrice;

	// 販売数量
	@Column(nullable = false)
	private Integer quantity;

	// 単価と数量から算出した明細小計
	@Column(nullable = false)
	private Long subtotal;

	// 明細の登録日時（データベース側で自動設定）
	@Column(name = "created_at", nullable = false, insertable = false, updatable = false)
	private LocalDateTime createdAt;
}
