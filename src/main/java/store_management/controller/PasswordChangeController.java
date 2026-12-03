
package store_management.controller;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import store_management.dto.PasswordChangeForm;
import store_management.entity.User;
import store_management.exception.BusinessRuleException;
import store_management.service.PasswordChangeService;

// ログインユーザーのパスワード変更画面と処理を担当するController
@Controller
@RequestMapping("/password")
public class PasswordChangeController {

	// パスワード変更処理を担当するService
	private final PasswordChangeService passwordChangeService;

	// PasswordChangeServiceを受け取るコンストラクタ
	public PasswordChangeController(PasswordChangeService passwordChangeService) {
		this.passwordChangeService = passwordChangeService;
	}

	// パスワード変更画面を表示する
	@GetMapping("/change")
	public String showPasswordChangeForm(Model model) {

		// 入力フォームを生成して画面に渡す
		PasswordChangeForm passwordChangeForm = new PasswordChangeForm();
		model.addAttribute("passwordChangeForm", passwordChangeForm);

		return "password/change";
	}

	// 入力内容を検証し、パスワード変更処理を実行する
	@PostMapping("/change")
	public String changePassword(
			@ModelAttribute @Valid PasswordChangeForm form,
			BindingResult bindingResult,
			Model model,
			RedirectAttributes redirectAttributes) {

		// 入力チェックでエラーがあれば変更処理を行わず画面を再表示する
		if (bindingResult.hasErrors()) {
			return "password/change";
		}

		try {
			// Serviceにパスワード変更処理を依頼する
			passwordChangeService.processPasswordChange(form);

		} catch (BusinessRuleException bre) {

			// 業務ルール違反の内容を画面に表示する
			model.addAttribute("errorMsg", bre.getMessage());

			// 入力内容を保持したまま画面を再表示する
			return "password/change";
		}

		// パスワード変更後のログインユーザー情報を取得する
		User user = passwordChangeService.getUser();

		// パスワード変更成功メッセージを設定する
		redirectAttributes.addFlashAttribute(
				"successMsg", "パスワードを変更しました");

		// ユーザー区分に応じて遷移先を切り替える
		if ("ADMIN".equals(user.getRole())) {
			return "redirect:/admin";
		}

		return "redirect:/my";
	}
}
