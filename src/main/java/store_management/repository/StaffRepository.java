package store_management.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import store_management.entity.Staff;

// スタッフ情報のデータベース操作を担当するRepository
public interface StaffRepository extends JpaRepository<Staff, Long> {

	// 指定したステータスのスタッフを取得する
	public List<Staff> findByStatus(String status);
}
