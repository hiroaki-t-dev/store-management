
package store_management.controller;

import java.util.List;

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

import store_management.dto.StaffForm;
import store_management.entity.Staff;
import store_management.service.StaffService;

// スタッフの一覧表示・登録・更新・退職処理を担当するController
@Controller
public class StaffController {

	// スタッフに関する処理を行うService
	private final StaffService staffService;

	public StaffController(StaffService staffService) {
		this.staffService = staffService;
	}

	// スタッフ一覧を取得して表示する
	@GetMapping("/staff")
	public String showStaff(Model model) {
		List<Staff> staffList = staffService.getAllStaff();
		model.addAttribute("staffList", staffList);
		return "staff/staff";
	}

	// スタッフの新規登録画面を表示する
	@GetMapping("/staff/add")
	public String showStaffForm(Model model) {
		model.addAttribute("staffForm", new StaffForm());
		return "staff/staff-form";
	}

	// 指定したスタッフの情報を取得して編集画面に表示する
	@GetMapping("/staff/edit/{id}")
	public String editStaff(@PathVariable Long id, Model model) {

		Staff staff = staffService.getStaff(id);

		// Entityの情報をフォーム用DTOに詰め替える
		StaffForm staffForm = new StaffForm();
		staffForm.setId(staff.getId());
		staffForm.setName(staff.getName());
		staffForm.setHireDate(staff.getHireDate());

		model.addAttribute("staffForm", staffForm);

		return "staff/staff-edit";
	}

	// 入力内容を検証してスタッフを登録する
	@PostMapping("/staff/add")
	public String addStaff(
			@Valid @ModelAttribute StaffForm staffForm,
			BindingResult bindingResult,
			RedirectAttributes redirectAttributes) {

		// 入力エラーがある場合は登録画面に戻す
		if (bindingResult.hasErrors()) {
			return "staff/staff-form";
		}

		staffService.registerStaff(staffForm);

		redirectAttributes.addFlashAttribute(
				"successMsg", "スタッフを登録しました");

		return "redirect:/staff";
	}

	// 入力内容を検証してスタッフ情報を更新する
	@PostMapping("/staff/update")
	public String updateStaff(
			@Valid @ModelAttribute StaffForm staffForm,
			BindingResult bindingResult,
			RedirectAttributes redirectAttributes) {

		// 入力エラーがある場合は編集画面に戻す
		if (bindingResult.hasErrors()) {
			return "staff/staff-edit";
		}

		staffService.updateStaff(staffForm);

		redirectAttributes.addFlashAttribute(
				"successMsg", "スタッフ情報を更新しました");

		return "redirect:/staff";
	}

	// 指定したスタッフのステータスを退職に変更する
	@PostMapping("/staff/retire")
	public String retireStaff(
			@RequestParam Long id,
			RedirectAttributes redirectAttributes) {

		staffService.retireStaff(id);

		redirectAttributes.addFlashAttribute(
				"successMsg", "ステータスを退職に変更しました");

		return "redirect:/staff";
	}

	// 指定したスタッフのステータスを在籍に戻す
	@PostMapping("/staff/activate")
	public String activateStaff(
			@RequestParam Long id,
			RedirectAttributes redirectAttributes) {

		staffService.activateStaff(id);

		redirectAttributes.addFlashAttribute(
				"successMsg", "スタッフを在籍に戻しました");

		return "redirect:/staff";
	}

}
