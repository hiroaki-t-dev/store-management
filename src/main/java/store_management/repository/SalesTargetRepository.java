package store_management.repository;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import store_management.entity.SalesTarget;

// 売上目標データのDB操作を担当するRepository
public interface SalesTargetRepository extends JpaRepository<SalesTarget, Long> {

	// 対象月を指定して売上目標を検索する
	Optional<SalesTarget> findByTargetMonth(LocalDate targetMonth);

}