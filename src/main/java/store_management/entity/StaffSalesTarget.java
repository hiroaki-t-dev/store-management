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

// スタッフ個人の売上目標を管理するEntity
@Entity
@Table(name = "staff_sales_targets", uniqueConstraints = {
		@UniqueConstraint(name = "uq_staff_sales_target_month", columnNames = { "staff_id", "target_month" })
})
@Getter
@Setter
public class StaffSalesTarget {

	// 個人目標ID（主キー・自動採番）
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// 目標を設定したスタッフのID
	@Column(name = "staff_id", nullable = false)
	private Long staffId;

	// 目標の対象月（月初の日付で管理する）
	@Column(name = "target_month", nullable = false)
	private LocalDate targetMonth;

	// 設定された売上目標金額
	@Column(name = "target_amount", nullable = false)
	private Long targetAmount;

	// 登録日時（データベース側で自動設定）
	@Column(name = "created_at", nullable = false, insertable = false, updatable = false)
	private LocalDateTime createdAt;

	// 更新日時（データベース側で自動更新）
	@Column(name = "updated_at", nullable = false, insertable = false, updatable = false)
	private LocalDateTime updatedAt;
}