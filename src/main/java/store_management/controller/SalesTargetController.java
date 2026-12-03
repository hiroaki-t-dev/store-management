
package store_management.controller;

import java.time.YearMonth;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import store_management.dto.SalesTargetForm;
import store_management.service.SalesTargetService;

// 目標売上の画面表示・登録・更新・削除を担当するController
@Controller
public class SalesTargetController {

	// 目標売上に関する処理を行うService
	private final SalesTargetService salesTargetService;

	public SalesTargetController(SalesTargetService salesTargetService) {
		this.salesTargetService = salesTargetService;
	}

	// 目標売上の登録画面を表示する
	@GetMapping("/target/add")
	public String showSalesTargetForm(Model model) {
		model.addAttribute("salesTargetForm", new SalesTargetForm());
		return "target/target-form";
	}

	// 指定した月の目標売上を取得して編集画面を表示する
	@GetMapping("/target/edit/{salesMonth}")
	public String editTarget(
			@PathVariable("salesMonth") String salesMonth,
			Model model) {

		YearMonth targetMonth = YearMonth.parse(salesMonth);

		SalesTargetForm salesTargetForm = salesTargetService.getSalesTargetForm(targetMonth);

		model.addAttribute("salesTargetForm", salesTargetForm);

		return "target/target-edit";
	}

	// 入力内容を検証して目標売上を登録する
	@PostMapping("/target/add")
	public String addSalesTarget(
			@Valid @ModelAttribute SalesTargetForm salesTargetForm,
			BindingResult bindingResult,
			RedirectAttributes redirectAttributes) {

		// 入力エラーがある場合は登録画面に戻す
		if (bindingResult.hasErrors()) {
			return "target/target-form";
		}

		salesTargetService.registerSalesTarget(salesTargetForm);

		redirectAttributes.addFlashAttribute(
				"successMsg", "目標売上を登録しました");

		return "redirect:/sales/monthly-sales";
	}

	// 入力内容を検証して目標売上を更新する
	@PostMapping("/target/update")
	public String updateSalesTarget(
			@Valid @ModelAttribute SalesTargetForm salesTargetForm,
			BindingResult bindingResult,
			RedirectAttributes redirectAttributes) {

		// 入力エラーがある場合は編集画面に戻す
		if (bindingResult.hasErrors()) {
			return "target/target-edit";
		}

		salesTargetService.updateSalesTarget(salesTargetForm);

		redirectAttributes.addFlashAttribute(
				"successMsg", "目標売上を更新しました");

		return "redirect:/sales/monthly-sales";
	}

	// 指定した月の目標売上を削除する
	@PostMapping("/target/delete")
	public String deleteSalesTarget(
			@RequestParam YearMonth targetMonth,
			RedirectAttributes redirectAttributes) {

		salesTargetService.deleteSalesTarget(targetMonth);

		redirectAttributes.addFlashAttribute(
				"successMsg", "目標売上を削除しました");

		return "redirect:/sales/monthly-sales";
	}
}
