
package store_management.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import store_management.dto.PasswordResetResult;
import store_management.dto.UserEditForm;
import store_management.dto.UserForm;
import store_management.dto.UserRegistrationResult;
import store_management.entity.User;
import store_management.service.StaffService;
import store_management.service.UserService;

// ユーザー登録画面とユーザー一覧画面を担当するController
@Controller
@RequestMapping("/users")
public class UserController {

	// ユーザー登録に関する処理を担当するService
	private final UserService userService;

	// スタッフ情報の取得を担当するService
	private final StaffService staffService;

	// 必要なServiceを受け取るコンストラクタ
	public UserController(UserService userService, StaffService staffService) {
		this.userService = userService;
		this.staffService = staffService;
	}

	// ユーザー一覧画面を表示する
	@GetMapping("/user-list")
	public String showUserList(Model model) {

		// ユーザー一覧を取得して画面に渡す
		model.addAttribute("userList", userService.getUserList());

		return "user/user-list";
	}

	// ユーザー登録フォームを表示する
	@GetMapping("/user-form")
	public String showUserForm(Model model) {

		// 入力フォーム用のDTOを生成
		UserForm userForm = new UserForm();

		// フォームとスタッフ一覧を画面に渡す
		model.addAttribute("userForm", userForm);
		model.addAttribute("staffList", staffService.getActiveStaff());

		return "user/user-form";
	}

	// ユーザー登録完了画面を表示する
	@GetMapping("/user-complete")
	public String showUserComplete() {
		return "user/user-complete";
	}

	// 入力された情報を検証し、ユーザーを登録する
	@PostMapping("/user-form")
	public String registerUser(
			@ModelAttribute @Validated UserForm userForm,
			BindingResult bindingResult,
			RedirectAttributes redirectAttributes,
			Model model) {

		// ADMINの場合は管理者名の入力を必須にする
		if ("ADMIN".equals(userForm.getRole())
				&& (userForm.getName() == null
						|| userForm.getName().isBlank())) {

			bindingResult.rejectValue(
					"name",
					"NotBlank",
					"管理者名を入力してください");
		}

		// USERの場合はスタッフの選択を必須にする
		if ("USER".equals(userForm.getRole())
				&& userForm.getStaffId() == null) {

			bindingResult.rejectValue(
					"staffId",
					"NotNull",
					"スタッフを選択してください");
		}

		// 入力エラーがある場合はフォームを再表示する
		if (bindingResult.hasErrors()) {

			// 再表示に必要なスタッフ一覧を取得
			model.addAttribute("staffList", staffService.getActiveStaff());

			return "user/user-form";
		}

		// 入力内容をもとにユーザーを登録する
		UserRegistrationResult result = userService.registerUser(userForm);

		// 登録成功メッセージと登録情報をリダイレクト先に引き継ぐ
		redirectAttributes.addFlashAttribute(
				"successMsg", "ユーザーを登録しました");

		redirectAttributes.addFlashAttribute(
				"username", result.getUsername());

		// 初期パスワードを完了画面で一度だけ表示する
		redirectAttributes.addFlashAttribute(
				"initialPassword", result.getInitialPassword());

		// 登録完了画面へリダイレクトする
		return "redirect:/users/user-complete";
	}

	// ユーザー編集画面を表示する
	@GetMapping("/user-edit/{id}")
	public String showUserEditForm(
			@PathVariable Long id,
			Model model) {

		// 編集対象のユーザーを取得する
		User user = userService.getUserById(id);

		// 編集フォーム用のDTOを生成する
		UserEditForm userEditForm = new UserEditForm();

		// 現在のユーザー情報をフォームに設定する
		userEditForm.setName(user.getName());
		userEditForm.setRole(user.getRole());
		userEditForm.setStaffId(user.getStaffId());

		// 画面に必要な情報を渡す
		model.addAttribute("user", user);
		model.addAttribute("userEditForm", userEditForm);
		model.addAttribute("staffList", staffService.getActiveStaff());

		return "user/user-edit";
	}

	// 入力内容を検証し、ユーザー情報を更新する
	@PostMapping("/user-edit/{id}")
	public String updateUser(
			@PathVariable Long id,
			@ModelAttribute @Validated UserEditForm userEditForm,
			BindingResult bindingResult,
			RedirectAttributes redirectAttributes,
			Model model) {

		// ADMINの場合は名前の入力を必須にする
		if ("ADMIN".equals(userEditForm.getRole())
				&& (userEditForm.getName() == null
						|| userEditForm.getName().isBlank())) {

			bindingResult.rejectValue(
					"name",
					"NotBlank",
					"管理者名を入力してください");
		}

		// USERの場合はスタッフの選択を必須にする
		if ("USER".equals(userEditForm.getRole())
				&& userEditForm.getStaffId() == null) {

			bindingResult.rejectValue(
					"staffId",
					"NotNull",
					"スタッフを選択してください");
		}

		// 入力エラーがある場合は編集画面を再表示する
		if (bindingResult.hasErrors()) {

			// 編集対象のユーザー情報を再取得する
			model.addAttribute("user", userService.getUserById(id));

			// 再表示に必要なスタッフ一覧を取得する
			model.addAttribute("staffList", staffService.getActiveStaff());

			return "user/user-edit";
		}

		// 入力内容をもとにユーザー情報を更新する
		userService.updateUser(id, userEditForm);

		// 更新成功メッセージを設定する
		redirectAttributes.addFlashAttribute(
				"successMsg", "ユーザー情報を更新しました");

		// ユーザー一覧画面へ戻る
		return "redirect:/users/user-list";
	}

	// ユーザーのパスワード再発行を実行する
	@PostMapping("/password-reset/{id}")
	public String resetPassword(
			@PathVariable Long id,
			RedirectAttributes redirectAttributes) {

		// Serviceにパスワード再発行処理を依頼する
		PasswordResetResult result = userService.resetPassword(id);

		// 再発行成功メッセージを設定する
		redirectAttributes.addFlashAttribute(
				"successMsg", "パスワードを再発行しました");

		// 対象ユーザーのログインIDを渡す
		redirectAttributes.addFlashAttribute(
				"username", result.getUsername());

		// 新しい初期パスワードを一度だけ表示する
		redirectAttributes.addFlashAttribute(
				"initialPassword", result.getInitialPassword());

		// パスワード再発行完了画面へ遷移する
		return "redirect:/users/password-reset-complete";
	}

	// パスワード再発行完了画面を表示する
	@GetMapping("/password-reset-complete")
	public String showPasswordResetComplete(Model model) {

		// 再発行直後でなければユーザー一覧へ戻す
		if (!model.containsAttribute("initialPassword")) {
			return "redirect:/users/user-list";
		}

		return "user/password-reset-complete";
	}
}
