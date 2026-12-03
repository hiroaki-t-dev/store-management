
package store_management.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import store_management.service.AuditLogService;

// 監査ログの画面表示を管理するController
@Controller
public class AuditLogController {

	// 監査ログを取得するService
	private final AuditLogService auditLogService;

	// 必要なServiceを受け取るコンストラクタ
	public AuditLogController(AuditLogService auditLogService) {
		this.auditLogService = auditLogService;
	}

	// 監査ログ一覧画面を表示する
	@GetMapping("/audit-logs")
	public String showAuditLogs(Model model) {

		// 監査ログを取得して画面に渡す
		model.addAttribute(
				"auditLogs",
				auditLogService.getAuditLogs());

		// 監査ログ一覧のテンプレートを表示
		return "audit-logs/audit-logs";
	}
}
