package store_management.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import store_management.entity.Product;

// 商品情報のDB操作を担当するRepository
public interface ProductRepository extends JpaRepository<Product, Long> {

	// 商品の販売状態を指定して商品一覧を取得する
	List<Product> findByStatus(String status);
}