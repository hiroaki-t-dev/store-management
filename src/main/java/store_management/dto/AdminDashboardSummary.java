package store_management.dto;

// 管理者ダッシュボードに表示する集計情報を保持するDTO
public class AdminDashboardSummary {

	// 今月の売上合計
	private Long monthlySalesAmount;

	// 今月の売上目標
	private Long monthlyTargetAmount;

	// 今月の目標達成率
	private Double achievementRate;

	// 在籍スタッフ数
	private int activeStaffCount;

	public Long getMonthlySalesAmount() {
		return monthlySalesAmount;
	}

	public void setMonthlySalesAmount(Long monthlySalesAmount) {
		this.monthlySalesAmount = monthlySalesAmount;
	}

	public Long getMonthlyTargetAmount() {
		return monthlyTargetAmount;
	}

	public void setMonthlyTargetAmount(Long monthlyTargetAmount) {
		this.monthlyTargetAmount = monthlyTargetAmount;
	}

	public Double getAchievementRate() {
		return achievementRate;
	}

	public void setAchievementRate(Double achievementRate) {
		this.achievementRate = achievementRate;
	}

	public int getActiveStaffCount() {
		return activeStaffCount;
	}

	public void setActiveStaffCount(int activeStaffCount) {
		this.activeStaffCount = activeStaffCount;
	}
}