package store_management.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import store_management.entity.StaffSalesTarget;

// スタッフ個人の売上目標に関するデータベース操作を担当するRepository
public interface StaffSalesTargetRepository
		extends JpaRepository<StaffSalesTarget, Long> {

	// スタッフIDと対象月を指定して個人目標を取得する
	Optional<StaffSalesTarget> findByStaffIdAndTargetMonth(
			Long staffId, LocalDate targetMonth);

	// 指定したスタッフの目標一覧を対象月の降順で取得する
	List<StaffSalesTarget> findAllByStaffIdOrderByTargetMonthDesc(
			Long staffId);
}