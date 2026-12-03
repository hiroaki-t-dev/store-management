
package store_management.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import store_management.dto.AuditLogDto;
import store_management.entity.AuditLog;
import store_management.repository.AuditLogRepository;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

// 監査ログの取得・保存を管理するService
@Service
public class AuditLogService {

	// 監査ログを操作するRepository
	private final AuditLogRepository auditLogRepository;

	// JavaオブジェクトとJSON文字列を変換するObjectMapper
	private final ObjectMapper objectMapper;

	// 必要な依存関係を受け取るコンストラクタ
	public AuditLogService(
			AuditLogRepository auditLogRepository,
			ObjectMapper objectMapper) {
		this.auditLogRepository = auditLogRepository;
		this.objectMapper = objectMapper;
	}

	// 監査ログを取得し、実行者名と合わせて一覧表示用DTOで返す
	public List<AuditLogDto> getAuditLogs() {
		return auditLogRepository.findAuditLogsWithActorName();
	}

	// 操作対象・操作内容・変更前後のデータを監査ログに保存する
	@Transactional
	public void saveLog(
			String entityType,
			Long entityId,
			String action,
			Long actorUserId,
			Map<String, Object> oldValues,
			Map<String, Object> newValues) {

		try {
			// 監査ログEntityを生成
			AuditLog auditLog = new AuditLog();

			// 操作対象の種類・ID・操作内容・実行者を設定
			auditLog.setEntityType(entityType);
			auditLog.setEntityId(entityId);
			auditLog.setAction(action);
			auditLog.setActorUserId(actorUserId);

			// 変更前のデータをJSON文字列に変換
			String oldValue = oldValues == null ? null
					: objectMapper.writeValueAsString(oldValues);

			// 変更後のデータをJSON文字列に変換
			String newValue = newValues == null ? null
					: objectMapper.writeValueAsString(newValues);

			// 変更前後のデータを設定
			auditLog.setOldValues(oldValue);
			auditLog.setNewValues(newValue);

			// 監査ログをデータベースに保存
			auditLogRepository.save(auditLog);

		} catch (JacksonException e) {
			// JSON変換に失敗した場合は例外を発生させる
			throw new RuntimeException(
					"監査ログのJSON変換に失敗しました", e);
		}
	}
}
