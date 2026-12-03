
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

// 商品情報を管理するEntity
@Entity
@Table(name = "products")
@Getter
@Setter
public class Product {

	// 商品ID（主キー）
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// 商品名
	@Column(nullable = false, length = 100)
	private String name;

	// 商品マスターに登録されている現在の販売価格
	@Column(nullable = false)
	private Long price;

	// 商品の販売状態（ACTIVE：販売中、INACTIVE：販売停止）
	@Column(nullable = false, length = 20)
	private String status;

	// 登録日時（データベース側で自動設定）
	@Column(name = "created_at", nullable = false, insertable = false, updatable = false)
	private LocalDateTime createdAt;

	// 更新日時（データベース側で自動更新）
	@Column(name = "updated_at", nullable = false, insertable = false, updatable = false)
	private LocalDateTime updatedAt;
}
