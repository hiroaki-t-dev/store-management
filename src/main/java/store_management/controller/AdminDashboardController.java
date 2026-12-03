
package store_management.controller;

import jakarta.servlet.http.HttpSession;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import store_management.service.AdminDashboardService;
import store_management.service.SalesService;

// 管理者ダッシュボードの画面表示を担当するController
@Controller
public class AdminDashboardController {

	// ダッシュボード用の集計情報を取得するService
	private final AdminDashboardService adminDashboardService;

	// スタッフ別売上情報を取得するService
	private final SalesService salesService;

	// 必要なServiceを受け取るコンストラクタ
	public AdminDashboardController(
			AdminDashboardService adminDashboardService,
			SalesService salesService) {
		this.adminDashboardService = adminDashboardService;
		this.salesService = salesService;
	}

	// 管理者ダッシュボードを表示する
	// ADMINのみアクセス可能
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/admin")
	public String showDashboard(
			Model model,
			HttpSession session) {

		// ログイン成功メッセージを取得する
		Object successMsg = session.getAttribute("successMsg");

		if (successMsg != null) {
			model.addAttribute("successMsg", successMsg);
			session.removeAttribute("successMsg");
		}

		// 今月の売上・目標・達成率・在籍スタッフ数を取得する
		model.addAttribute(
				"summary",
				adminDashboardService.getDashboardSummary());

		// 年間のスタッフ別売上ランキングを取得する
		model.addAttribute(
				"annualStaffSalesRanking",
				salesService.getAnnualStaffSalesSummary());

		// 今月のスタッフ別売上ランキングを取得する
		model.addAttribute(
				"monthlyStaffSalesRanking",
				salesService.getCurrentMonthStaffSalesSummary());

		return "admin/dashboard";
	}
}
