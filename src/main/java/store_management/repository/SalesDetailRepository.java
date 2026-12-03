
package store_management.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import store_management.entity.SalesDetail;

// 売上明細のDB操作を担当するRepository
public interface SalesDetailRepository
		extends JpaRepository<SalesDetail, Long> {

	// 指定された売上IDに紐付く明細一覧を取得する
	List<SalesDetail> findBySalesId(Long salesId);

	// 指定された売上IDに紐付く明細を削除する
	void deleteBySalesId(Long salesId);
}
