
package store_management.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import store_management.dto.AuditLogDto;
import store_management.entity.AuditLog;

// 監査ログのデータベース操作を担当するRepository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

	// 監査ログと実行者のユーザー名を結合し、一覧表示用DTOで取得する
	@Query("""
			SELECT new store_management.dto.AuditLogDto(
			    a.id,
			    a.actorUserId,
			    u.name,
			    a.entityId,
			    a.action,
			    a.oldValues,
			    a.newValues,
			    a.createdAt
			)
			FROM AuditLog a
			JOIN User u ON a.actorUserId = u.id
			ORDER BY a.createdAt DESC
			""")
	List<AuditLogDto> findAuditLogsWithActorName();
}
