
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

// 監査ログの情報をデータベースに保存するEntity
@Entity
@Getter
@Setter
@Table(name = "audit_logs")
public class AuditLog {

	// 監査ログID（データベースで自動採番）
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// 操作対象の種類（staff・sales・userなど）
	@Column(name = "entity_type", nullable = false)
	private String entityType;

	// 操作対象となったデータのID
	@Column(name = "entity_id", nullable = false)
	private Long entityId;

	// 実行された操作の種類（CREATE・UPDATE・DELETEなど）
	@Column(nullable = false)
	private String action;

	// 操作を実行したユーザーのID
	@Column(name = "actor_user_id", nullable = false)
	private Long actorUserId;

	// 操作前のデータをJSON形式で保存
	@Column(name = "old_values")
	private String oldValues;

	// 操作後のデータをJSON形式で保存
	@Column(name = "new_values")
	private String newValues;

	// 登録日時はデータベース側で自動管理する
	@Column(name = "created_at", nullable = false, insertable = false, updatable = false)
	private LocalDateTime createdAt;

	// JPAがEntityを生成する際に使用する引数なしコンストラクタ
	public AuditLog() {
	}
}
