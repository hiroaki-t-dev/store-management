
package store_management.controller;

import java.time.Year;
import java.time.YearMonth;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import store_management.entity.Staff;
import store_management.service.SalesService;
import store_management.service.StaffService;

// 管理者が指定スタッフの売上実績を確認するController
@Controller
public class AdminStaffSalesController {

	private final SalesService salesService;
	private final StaffService staffService;

	public AdminStaffSalesController(
			SalesService salesService,
			StaffService staffService) {
		this.salesService = salesService;
		this.staffService = staffService;
	}

	// 指定スタッフの今月・年間売上実績を表示する
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/admin/staff/{id}/sales")
	public String showStaffSales(
			@PathVariable Long id,
			Model model) {

		// 指定されたスタッフ情報を取得する
		Staff staff = staffService.getStaff(id);

		// 今月と今年を取得する
		YearMonth currentMonth = YearMonth.now();
		Year currentYear = Year.now();

		// 指定スタッフの今月の売上を取得する
		Long monthlySalesAmount = salesService.getMonthlySalesAmount(id, currentMonth);

		// 指定スタッフの年間売上を取得する
		Long annualSalesAmount = salesService.getAnnualSalesAmount(id, currentYear);

		// 画面に表示する情報をModelに追加する
		model.addAttribute("staff", staff);
		model.addAttribute("currentMonth", currentMonth);
		model.addAttribute("currentYear", currentYear);
		model.addAttribute("monthlySalesAmount", monthlySalesAmount);
		model.addAttribute("annualSalesAmount", annualSalesAmount);

		return "admin/staff-sales";
	}
}
