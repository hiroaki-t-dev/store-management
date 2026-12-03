
package store_management.controller;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;

import jakarta.servlet.http.HttpSession;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import store_management.dto.MyDashboardDto;
import store_management.exception.BusinessRuleException;
import store_management.security.CustomUserDetails;
import store_management.service.SalesService;
import store_management.service.StaffSalesTargetService;

// USER向けダッシュボードの表示を担当するController
@Controller
public class MyDashboardController {

	// 売上情報の取得を担当するService
	private final SalesService salesService;

	// スタッフ個人の売上目標の取得を担当するService
	private final StaffSalesTargetService staffSalesTargetService;

	// 必要なServiceを受け取るコンストラクタ
	public MyDashboardController(
			SalesService salesService,
			StaffSalesTargetService staffSalesTargetService) {
		this.salesService = salesService;
		this.staffSalesTargetService = staffSalesTargetService;
	}

	// ログイン中のスタッフ専用ダッシュボードを表示する
	@GetMapping("/my")
	public String showDashboard(
			@AuthenticationPrincipal CustomUserDetails userDetails,
			Model model,
			HttpSession session) {

		// ログイン成功メッセージを取得する
		Object successMsg = session.getAttribute("successMsg");

		if (successMsg != null) {
			model.addAttribute("successMsg", successMsg);
			session.removeAttribute("successMsg");
		}

		// ログインユーザーに紐付くスタッフIDを取得する
		Long staffId = userDetails.getStaffId();

		// USERにスタッフIDが紐付いていることを確認する
		if (staffId == null) {
			throw new BusinessRuleException(
					"ログインユーザーにスタッフが紐付いていません");
		}

		// 現在の年月を取得する
		YearMonth currentMonth = YearMonth.now();

		// ログイン中のスタッフの今月の売上合計を取得する
		Long monthlySalesAmount = salesService.getMonthlySalesAmount(staffId, currentMonth);

		// ログイン中のスタッフの今月の個人目標を取得する
		Long targetAmount = staffSalesTargetService
				.getTarget(staffId, currentMonth)
				.map(target -> target.getTargetAmount())
				.orElse(null);

		// 目標達成率を初期化する
		BigDecimal achievementRate = null;

		// 個人目標が設定されている場合のみ達成率を計算する
		if (targetAmount != null && targetAmount > 0) {
			achievementRate = BigDecimal.valueOf(monthlySalesAmount)
					.multiply(BigDecimal.valueOf(100))
					.divide(
							BigDecimal.valueOf(targetAmount),
							2,
							RoundingMode.HALF_UP);
		}

		// ダッシュボードに表示する情報をDTOにまとめる
		MyDashboardDto dashboard = new MyDashboardDto(
				currentMonth,
				monthlySalesAmount,
				targetAmount,
				achievementRate);

		// ダッシュボード情報を画面に渡す
		model.addAttribute("dashboard", dashboard);

		return "my/dashboard";
	}
}
