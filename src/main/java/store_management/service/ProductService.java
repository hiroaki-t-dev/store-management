
package store_management.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import store_management.entity.Product;
import store_management.exception.BusinessRuleException;
import store_management.exception.ResourceNotFoundException;
import store_management.repository.ProductRepository;

// 商品情報の取得・登録・販売停止を担当するService
@Service
public class ProductService {

	// 商品情報のDB操作を担当するRepository
	private final ProductRepository productRepository;

	// 商品Repositoryを受け取るコンストラクタ
	public ProductService(ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	// すべての商品情報を取得する
	@Transactional(readOnly = true)
	public List<Product> getAll() {
		return productRepository.findAll();
	}

	// 販売中の商品情報だけを取得する
	@Transactional(readOnly = true)
	public List<Product> getByActive() {
		return productRepository.findByStatus("ACTIVE");
	}

	// 商品IDを指定して商品情報を取得する
	@Transactional(readOnly = true)
	public Product getById(Long id) {

		// 指定された商品を取得する
		return productRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException(
						"指定された商品は存在しません"));
	}

	// 商品名と価格を検証し、新しい商品を登録する
	@Transactional
	public void register(String name, Long price) {

		// 商品名が未入力または空白だけの場合は登録させない
		if (name == null || name.isBlank()) {
			throw new BusinessRuleException("商品名を入力してください");
		}

		// 商品名が100文字を超えている場合は登録させない
		if (name.length() > 100) {
			throw new BusinessRuleException("商品名は100文字以内で入力してください");
		}

		// 商品価格は1円以上でなければならない
		if (price == null || price <= 0) {
			throw new BusinessRuleException("商品価格は1円以上で入力してください");
		}

		// 新しい商品情報を作成する
		Product product = new Product();
		product.setName(name.trim());
		product.setPrice(price);
		product.setStatus("ACTIVE");

		// 商品情報をDBに保存する
		productRepository.save(product);
	}

	// 商品情報を更新する
	@Transactional
	public void update(Long id, String name, Long price) {

		// 商品名の入力チェック
		if (name == null || name.isBlank()) {
			throw new BusinessRuleException("商品名を入力してください");
		}

		if (name.length() > 100) {
			throw new BusinessRuleException("商品名は100文字以内で入力してください");
		}

		// 商品価格の入力チェック
		if (price == null || price <= 0) {
			throw new BusinessRuleException("商品価格は1円以上で入力してください");
		}

		// 更新対象の商品を取得する
		Product product = productRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException(
						"指定された商品は存在しません"));

		// 商品情報を更新する
		product.setName(name.trim());
		product.setPrice(price);

		// 更新内容をデータベースに保存する
		productRepository.save(product);
	}

	// 指定された商品を販売停止にする
	@Transactional
	public void inactive(Long id) {

		// 販売停止対象の商品を取得する
		Product product = productRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException(
						"指定された商品は存在しません"));

		// すでに販売停止されている商品は処理しない
		if (!"ACTIVE".equals(product.getStatus())) {
			throw new BusinessRuleException("この商品はすでに販売停止されています");
		}

		// 商品の販売状態を停止に変更する
		product.setStatus("INACTIVE");

		// 更新した商品情報をDBに保存する
		productRepository.save(product);
	}

	// 商品の販売を再開する
	@Transactional
	public void active(Long id) {

		// 対象の商品を取得する
		Product product = productRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException(
						"指定された商品は存在しません"));

		// すでに販売中の場合はエラーにする
		if (!"INACTIVE".equals(product.getStatus())) {
			throw new BusinessRuleException("この商品はすでに販売中です");
		}

		// 商品の販売状態を販売中に変更する
		product.setStatus("ACTIVE");

		// 更新内容を保存する
		productRepository.save(product);
	}

}
