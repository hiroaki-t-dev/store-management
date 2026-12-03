
package store_management.dto;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

// 監査ログ一覧の表示に必要なデータを保持するDTO
@Getter
@Setter
public class AuditLogDto {

	// 監査ログID
	private Long id;

	// 操作を実行したユーザーのID
	private Long actorUserId;

	// 操作を実行したユーザーの名前
	private String actorName;

	// 操作対象となったデータのID
	private Long entityId;

	// 実行された操作の種類（CREATE・UPDATE・DELETEなど）
	private String action;

	// 操作前のデータをJSON形式で保持
	private String oldValues;

	// 操作後のデータをJSON形式で保持
	private String newValues;

	// 監査ログの作成日時
	private LocalDateTime createdAt;

	// Repositoryの検索結果から各フィールドに値を設定するコンストラクタ
	public AuditLogDto(
			Long id,
			Long actorUserId,
			String actorName,
			Long entityId,
			String action,
			String oldValues,
			String newValues,
			LocalDateTime createdAt) {

		this.id = id;
		this.actorUserId = actorUserId;
		this.actorName = actorName;
		this.entityId = entityId;
		this.action = action;
		this.oldValues = oldValues;
		this.newValues = newValues;
		this.createdAt = createdAt;
	}
}
