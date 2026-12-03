
package store_management.service;

import java.time.LocalDateTime;
import java.time.YearMonth;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import store_management.dto.AdminDashboardSummary;
import store_management.entity.SalesTarget;
import store_management.repository.SalesRepository;
import store_management.repository.SalesTargetRepository;
import store_management.repository.StaffRepository;

// 管理者ダッシュボードに表示する情報を取得するService
@Service
public class AdminDashboardService {

	// 売上情報のDB操作を担当するRepository
	private final SalesRepository salesRepository;

	// 売上目標のDB操作を担当するRepository
	private final SalesTargetRepository salesTargetRepository;

	// スタッフ情報のDB操作を担当するRepository
	private final StaffRepository staffRepository;

	// 必要なRepositoryを受け取るコンストラクタ
	public AdminDashboardService(
			SalesRepository salesRepository,
			SalesTargetRepository salesTargetRepository,
			StaffRepository staffRepository) {
		this.salesRepository = salesRepository;
		this.salesTargetRepository = salesTargetRepository;
		this.staffRepository = staffRepository;
	}

	// 管理者ダッシュボードに表示する集計情報を取得する
	@Transactional(readOnly = true)
	public AdminDashboardSummary getDashboardSummary() {

		// 今月の開始日時と翌月の開始日時を取得する
		YearMonth currentMonth = YearMonth.now();
		LocalDateTime startDate = currentMonth.atDay(1).atStartOfDay();
		LocalDateTime endDate = currentMonth.plusMonths(1)
				.atDay(1)
				.atStartOfDay();

		// 今月の売上合計を取得する
		Long monthlySalesAmount = salesRepository.findTotalSalesAmountByPeriod(
				startDate, endDate);

		// 集計結果を格納するDTOを作成する
		AdminDashboardSummary summary = new AdminDashboardSummary();
		summary.setMonthlySalesAmount(monthlySalesAmount);

		// 今月の売上目標を取得する
		SalesTarget target = salesTargetRepository
				.findByTargetMonth(currentMonth.atDay(1))
				.orElse(null);

		// 目標が登録されている場合は金額と達成率を設定する
		if (target != null) {
			Long targetAmount = target.getTargetAmount();
			summary.setMonthlyTargetAmount(targetAmount);

			// 目標金額が0より大きい場合だけ達成率を計算する
			if (targetAmount != null && targetAmount > 0) {
				double achievementRate = monthlySalesAmount.doubleValue()
						/ targetAmount.doubleValue() * 100;

				summary.setAchievementRate(
						Math.round(achievementRate * 100.0) / 100.0);
			}
		}

		// 在籍中のスタッフ数を取得する
		summary.setActiveStaffCount(
				staffRepository.findByStatus("ACTIVE").size());

		return summary;
	}
}
