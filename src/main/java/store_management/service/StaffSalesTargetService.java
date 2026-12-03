package store_management.service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import store_management.entity.StaffSalesTarget;
import store_management.exception.BusinessRuleException;
import store_management.exception.ResourceNotFoundException;
import store_management.repository.StaffSalesTargetRepository;

// スタッフ個人の売上目標に関する処理を担当するService
@Service
public class StaffSalesTargetService {

	// スタッフ個人目標のデータベース操作を担当するRepository
	private final StaffSalesTargetRepository staffSalesTargetRepository;

	// 必要なRepositoryを受け取るコンストラクタ
	public StaffSalesTargetService(
			StaffSalesTargetRepository staffSalesTargetRepository) {
		this.staffSalesTargetRepository = staffSalesTargetRepository;
	}

	// 目標金額が1以上であることを検証する
	private void validateTargetAmount(Long targetAmount) {
		if (targetAmount == null || targetAmount <= 0) {
			throw new BusinessRuleException(
					"目標金額は1円以上を指定してください");
		}
	}

	// 個人目標を登録する
	@Transactional
	public void register(Long staffId, YearMonth targetMonth,
			Long targetAmount) {

		// 目標金額が正しいことを確認する
		validateTargetAmount(targetAmount);

		// 年月を月初の日付に変換する
		LocalDate date = targetMonth.atDay(1);

		// 同じスタッフ・同じ月の目標が既に登録されていないか確認する
		if (staffSalesTargetRepository.findByStaffIdAndTargetMonth(staffId, date)
				.isPresent()) {
			throw new BusinessRuleException(
					"この月の目標は既に登録されています");
		}

		// 新しい個人目標を生成する
		StaffSalesTarget target = new StaffSalesTarget();
		target.setStaffId(staffId);
		target.setTargetMonth(date);
		target.setTargetAmount(targetAmount);

		// 個人目標をデータベースに保存する
		staffSalesTargetRepository.save(target);
	}

	// 登録済みの個人目標を更新する
	@Transactional
	public void update(Long staffId, YearMonth targetMonth,
			Long targetAmount) {

		// 目標金額が正しいことを確認する
		validateTargetAmount(targetAmount);

		// 年月を月初の日付に変換する
		LocalDate date = targetMonth.atDay(1);

		// 指定された月の目標を取得する
		StaffSalesTarget target = staffSalesTargetRepository
				.findByStaffIdAndTargetMonth(staffId, date)
				.orElseThrow(() -> new ResourceNotFoundException(
						"指定された月の目標が存在しません"));

		// 目標金額を更新する
		target.setTargetAmount(targetAmount);

		// 更新内容をデータベースに保存する
		staffSalesTargetRepository.save(target);
	}

	// 指定された月の個人目標を取得する（未設定なら空）
	@Transactional(readOnly = true)
	public Optional<StaffSalesTarget> getTarget(
			Long staffId, YearMonth targetMonth) {

		return staffSalesTargetRepository.findByStaffIdAndTargetMonth(
				staffId, targetMonth.atDay(1));
	}

	// 指定された月の個人目標を削除する
	@Transactional
	public void delete(Long staffId, YearMonth targetMonth) {

		// 指定された月の目標を取得する
		StaffSalesTarget target = staffSalesTargetRepository
				.findByStaffIdAndTargetMonth(
						staffId, targetMonth.atDay(1))
				.orElseThrow(() -> new ResourceNotFoundException(
						"指定された月の目標が存在しません"));

		// 個人目標をデータベースから削除する
		staffSalesTargetRepository.delete(target);
	}

	// 指定されたスタッフの目標一覧を新しい月から順に取得する
	@Transactional(readOnly = true)
	public List<StaffSalesTarget> getTargets(Long staffId) {
		return staffSalesTargetRepository
				.findAllByStaffIdOrderByTargetMonthDesc(staffId);
	}
}