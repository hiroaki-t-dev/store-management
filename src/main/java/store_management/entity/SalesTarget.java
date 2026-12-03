package store_management.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.Getter;
import lombok.Setter;

// 月ごとの売上目標を管理するEntity
@Entity
@Table(name = "sales_targets", uniqueConstraints = {
		@UniqueConstraint(name = "uk_sales_targets_target_month", columnNames = "target_month")
})
@Getter
@Setter
public class SalesTarget {

	// 主キー：売上目標ID（データベースで自動採番）
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// 売上目標の対象月
	// 同じ月の目標が重複して登録されないようにする
	@Column(name = "target_month", nullable = false)
	private LocalDate targetMonth;

	// 対象月の売上目標金額
	@Column(name = "target_amount", nullable = false)
	private Long targetAmount;

	// レコード作成日時（DB側で自動設定）
	@Column(name = "created_at", nullable = false, insertable = false, updatable = false)
	private LocalDateTime createdAt;

	// レコード更新日時（DB側で自動設定）
	@Column(name = "updated_at", nullable = false, insertable = false, updatable = false)
	private LocalDateTime updatedAt;
}