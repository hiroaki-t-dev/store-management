
package store_management.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;

// 売上情報を管理するEntity
@Entity
@Table(name = "sales")
@Getter
@Setter
public class Sales {

	// 売上ID（主キー）
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// 売上を計上したスタッフのID
	@Column(name = "staff_id", nullable = false)
	private Long staffId;

	// 売上日時
	@Column(name = "sale_date", nullable = false)
	private LocalDateTime saleDate;

	// 商品名
	@Column(name = "item_name", nullable = false, length = 100)
	private String itemName;

	// 売上金額
	@Column(nullable = false)
	private Long amount;

	// 登録日時（データベース側で自動設定）
	@Column(name = "created_at", nullable = false, insertable = false, updatable = false)
	private LocalDateTime createdAt;

	// 更新日時（データベース側で自動更新）
	@Column(name = "updated_at", nullable = false, insertable = false, updatable = false)
	private LocalDateTime updatedAt;

	// 登録操作を行ったユーザーのID
	@Column(name = "created_by")
	private Long createdBy;

	// 最後に更新操作を行ったユーザーのID
	@Column(name = "updated_by")
	private Long updatedBy;
}
