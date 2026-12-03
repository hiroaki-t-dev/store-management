package store_management.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import store_management.service.SalesService;

// ログイン中のスタッフの月別売上履歴を表示するController
@Controller
public class MySalesHistoryController {

	// 売上情報の取得を担当するService
	private final SalesService salesService;

	// 必要なServiceを受け取るコンストラクタ
	public MySalesHistoryController(SalesService salesService) {
		this.salesService = salesService;
	}

	// ログイン中のスタッフの月別売上履歴画面を表示する
	@GetMapping("/my/sales-history")
	public String showSalesHistory(Model model) {

		// ログイン中のスタッフの月別売上情報を取得して画面に渡す
		model.addAttribute(
				"monthlySalesList",
				salesService.getMyMonthlySales());

		return "my/sales-history";
	}
}