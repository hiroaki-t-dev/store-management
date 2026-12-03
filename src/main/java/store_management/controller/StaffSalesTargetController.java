package store_management.controller;

import java.time.YearMonth;
import java.time.format.DateTimeParseException;

import jakarta.validation.Valid;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import store_management.dto.StaffSalesTargetForm;
import store_management.entity.StaffSalesTarget;
import store_management.exception.BusinessRuleException;
import store_management.exception.ResourceNotFoundException;
import store_management.security.CustomUserDetails;
import store_management.service.StaffSalesTargetService;

// スタッフ個人の売上目標に関する画面表示と操作を担当するController
@Controller
public class StaffSalesTargetController {

	// スタッフ個人目標の処理を担当するService
	private final StaffSalesTargetService staffSalesTargetService;

	// 必要なServiceを受け取るコンストラクタ
	public StaffSalesTargetController(
			StaffSalesTargetService staffSalesTargetService) {
		this.staffSalesTargetService = staffSalesTargetService;
	}

	// ログイン中のスタッフの目標設定画面を表示する
	@GetMapping("/my/target")
	public String showTargetForm(
			@AuthenticationPrincipal CustomUserDetails userDetails,
			Model model) {

		// ログインユーザーに紐付くスタッフIDを取得する
		Long staffId = getStaffId(userDetails);

		// 入力フォーム用のDTOを生成する
		model.addAttribute(
				"staffSalesTargetForm",
				new StaffSalesTargetForm());

		// ログイン中のスタッフの目標一覧を画面に渡す
		model.addAttribute(
				"staffSalesTargets",
				staffSalesTargetService.getTargets(staffId));

		return "my/target-form";
	}

	// 個人目標を新規登録する
	@PostMapping("/my/target/add")
	public String addTarget(
			@Valid @ModelAttribute StaffSalesTargetForm staffSalesTargetForm,
			BindingResult bindingResult,
			@AuthenticationPrincipal CustomUserDetails userDetails,
			RedirectAttributes redirectAttributes,
			Model model) {

		// ログインユーザーに紐付くスタッフIDを取得する
		Long staffId = getStaffId(userDetails);

		// 入力エラーがある場合は目標設定画面を再表示する
		if (bindingResult.hasErrors()) {
			model.addAttribute(
					"staffSalesTargets",
					staffSalesTargetService.getTargets(staffId));

			return "my/target-form";
		}

		// 入力内容をもとに個人目標を登録する
		staffSalesTargetService.register(
				staffId,
				staffSalesTargetForm.getTargetMonth(),
				staffSalesTargetForm.getTargetAmount());

		// 登録成功メッセージをリダイレクト先に引き継ぐ
		redirectAttributes.addFlashAttribute(
				"successMsg", "個人目標を登録しました");

		return "redirect:/my/target";
	}

	// 登録済みの個人目標を更新する
	@PostMapping("/my/target/update")
	public String updateTarget(
			@Valid @ModelAttribute StaffSalesTargetForm staffSalesTargetForm,
			BindingResult bindingResult,
			@AuthenticationPrincipal CustomUserDetails userDetails,
			RedirectAttributes redirectAttributes,
			Model model) {

		// ログインユーザーに紐付くスタッフIDを取得する
		Long staffId = getStaffId(userDetails);

		// 入力エラーがある場合は編集画面を再表示する
		if (bindingResult.hasErrors()) {
			return "my/target-edit";
		}

		// 入力内容をもとに個人目標を更新する
		staffSalesTargetService.update(
				staffId,
				staffSalesTargetForm.getTargetMonth(),
				staffSalesTargetForm.getTargetAmount());

		// 更新成功メッセージをリダイレクト先に引き継ぐ
		redirectAttributes.addFlashAttribute(
				"successMsg", "個人目標を更新しました");

		return "redirect:/my/target";
	}

	// 指定された月の個人目標を削除する
	@PostMapping("/my/target/delete")
	public String deleteTarget(
			@ModelAttribute StaffSalesTargetForm staffSalesTargetForm,
			@AuthenticationPrincipal CustomUserDetails userDetails,
			RedirectAttributes redirectAttributes) {

		// ログインユーザーに紐付くスタッフIDを取得する
		Long staffId = getStaffId(userDetails);

		// 指定された月の個人目標を削除する
		staffSalesTargetService.delete(
				staffId,
				staffSalesTargetForm.getTargetMonth());

		// 削除成功メッセージをリダイレクト先に引き継ぐ
		redirectAttributes.addFlashAttribute(
				"successMsg", "個人目標を削除しました");

		return "redirect:/my/target";
	}

	// 指定された月の個人目標編集画面を表示する
	@GetMapping("/my/target/edit/{targetMonth}")
	public String showEditTargetForm(
			@PathVariable("targetMonth") String targetMonth,
			@AuthenticationPrincipal CustomUserDetails userDetails,
			Model model) {

		// ログインユーザーに紐付くスタッフIDを取得する
		Long staffId = getStaffId(userDetails);

		// URLから受け取った年月をYearMonthに変換する
		YearMonth yearMonth;

		try {
			yearMonth = YearMonth.parse(targetMonth);
		} catch (DateTimeParseException e) {
			throw new BusinessRuleException("指定された年月が不正です");
		}

		// 指定された月の個人目標を取得する
		StaffSalesTarget staffSalesTarget = staffSalesTargetService
				.getTarget(staffId, yearMonth)
				.orElseThrow(() -> new ResourceNotFoundException(
						"指定された月の目標が存在しません"));

		// 編集フォーム用のDTOを生成する
		StaffSalesTargetForm staffSalesTargetForm = new StaffSalesTargetForm();

		// 取得した目標情報をフォームに設定する
		staffSalesTargetForm.setTargetMonth(yearMonth);
		staffSalesTargetForm.setTargetAmount(
				staffSalesTarget.getTargetAmount());

		// 編集フォームに情報を渡す
		model.addAttribute("staffSalesTargetForm", staffSalesTargetForm);

		return "my/target-edit";
	}

	// ログインユーザーにスタッフIDが紐付いていることを確認する
	private Long getStaffId(CustomUserDetails userDetails) {
		if (userDetails == null || userDetails.getStaffId() == null) {
			throw new BusinessRuleException(
					"ログインユーザーにスタッフが紐付いていません");
		}

		return userDetails.getStaffId();
	}
}