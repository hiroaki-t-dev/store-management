
package store_management.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import store_management.dto.MonthlySalesSummary;
import store_management.dto.SalesForm;
import store_management.dto.SalesListItem;
import store_management.dto.StaffSalesSummary;
import store_management.entity.Sales;
import store_management.service.ProductService;
import store_management.service.SalesService;
import store_management.service.StaffService;

// 売上情報に関する画面表示・登録・更新・削除を管理するController
@Controller
public class SalesController {

	private final SalesService salesService;
	private final StaffService staffService;
	private final ProductService productService;

	// 必要なServiceをDIする
	public SalesController(
			SalesService salesService,
			StaffService staffService,
			ProductService productService) {
		this.salesService = salesService;
		this.staffService = staffService;
		this.productService = productService;
	}

	// 売上一覧画面を表示する
	@GetMapping({ "/", "/sales" })
	public String showSales(Model model) {

		// スタッフ名を含めた売上一覧を取得する
		List<SalesListItem> sales = salesService.getSalesList();
		model.addAttribute("sales", sales);

		return "sales/sales";
	}

	// スタッフ別売上集計画面を表示する
	// ADMINのみアクセス可能
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/sales/summary")
	public String showSalesSummary(Model model) {

		// 今月のスタッフ別売上集計を取得する
		List<StaffSalesSummary> monthlySummaries = salesService.getCurrentMonthStaffSalesSummary();

		// 年間のスタッフ別売上集計を取得する
		List<StaffSalesSummary> annualSummaries = salesService.getAnnualStaffSalesSummary();

		model.addAttribute("monthlySummaries", monthlySummaries);
		model.addAttribute("annualSummaries", annualSummaries);

		return "sales/sales-summary";
	}

	// 月別売上集計画面を表示する
	// ADMINのみアクセス可能
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/sales/monthly-sales")
	public String showMonthlySalesSummary(Model model) {

		List<MonthlySalesSummary> monthlySales = salesService.getMonthlySalesSummary();

		model.addAttribute("monthlySales", monthlySales);

		Long totalSalesAmount = salesService.getTotalSalesAmount();
		model.addAttribute("totalSalesAmount", totalSalesAmount);

		return "sales/monthly-sales";
	}

	// 売上登録画面を表示する
	// ADMINのみアクセス可能
	// 新規登録では在籍中のスタッフと販売中の商品だけを選択可能にする
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/sales/add")
	public String showSalesForm(Model model) {

		model.addAttribute("salesForm", new SalesForm());
		model.addAttribute("staffList", staffService.getActiveStaff());
		model.addAttribute("productList", productService.getByActive());

		return "sales/sales-form";
	}

	// 売上編集画面を表示する
	// ADMINのみアクセス可能
	// 過去の売上修正に備え、退職済みスタッフも含めて一覧を取得する
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/sales/edit/{id}")
	public String editSale(
			@PathVariable Long id,
			Model model) {

		Sales sale = salesService.getSale(id);

		// 既存の売上データをフォームに設定する
		SalesForm salesForm = new SalesForm();
		salesForm.setId(sale.getId());
		salesForm.setStaffId(sale.getStaffId());
		salesForm.setSaleDate(sale.getSaleDate());
		salesForm.setItems(salesService.getSalesEditItems(id));

		model.addAttribute("salesForm", salesForm);
		model.addAttribute("staffList", staffService.getAllStaff());
		model.addAttribute("productList", productService.getAll());

		return "sales/sales-edit";
	}

	// 入力内容を検証して売上を新規登録する
	// ADMINのみアクセス可能
	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping("/sales/add")
	public String addSale(
			@Valid @ModelAttribute SalesForm salesForm,
			BindingResult bindingResult,
			Model model,
			RedirectAttributes redirectAttributes) {

		// 入力エラーがある場合は登録画面を再表示する
		if (bindingResult.hasErrors()) {
			model.addAttribute("staffList", staffService.getActiveStaff());
			model.addAttribute("productList", productService.getByActive());
			return "sales/sales-form";
		}

		salesService.registerSale(salesForm);

		redirectAttributes.addFlashAttribute(
				"successMsg", "売上を登録しました");

		return "redirect:/sales";
	}

	// 入力内容を検証して売上情報を更新する
	// ADMINのみアクセス可能
	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping("/sales/update")
	public String updateSale(
			@Valid @ModelAttribute SalesForm salesForm,
			BindingResult bindingResult,
			Model model,
			RedirectAttributes redirectAttributes) {

		// 入力エラーがある場合は編集画面を再表示する
		if (bindingResult.hasErrors()) {
			model.addAttribute("staffList", staffService.getAllStaff());
			model.addAttribute("productList", productService.getAll());
			return "sales/sales-edit";
		}

		salesService.updateSale(salesForm);

		redirectAttributes.addFlashAttribute(
				"successMsg", "売上を更新しました");

		return "redirect:/sales";
	}

	// 指定された売上データを削除する
	// ADMINのみアクセス可能
	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping("/sales/delete/{id}")
	public String deleteSale(
			@PathVariable Long id,
			RedirectAttributes redirectAttributes) {

		salesService.deleteSale(id);

		redirectAttributes.addFlashAttribute(
				"successMsg", "売上を削除しました");

		return "redirect:/sales";
	}

	// 売上詳細画面を表示する
	@GetMapping("/sales/detail/{id}")
	public String showSalesDetail(
			@PathVariable Long id,
			Model model) {

		// 売上の基本情報を取得する
		model.addAttribute(
				"sale",
				salesService.getSalesDetailInfo(id));

		// 商品の内訳を取得する
		model.addAttribute(
				"details",
				salesService.getSalesDetailItems(id));

		return "sales/sales-detail";
	}
}
