package store_management.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import store_management.entity.Product;
import store_management.exception.BusinessRuleException;
import store_management.exception.ResourceNotFoundException;
import store_management.repository.ProductRepository;

// 商品情報の管理処理を検証する単体テスト
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

	// DB操作を代替するモックRepository
	@Mock
	private ProductRepository productRepository;

	// テスト対象のService
	@InjectMocks
	private ProductService productService;

	@Test
	@DisplayName("商品を販売中の状態で新規登録できる")
	void register_success() {

		// 商品の登録処理を実行する
		productService.register("テスト商品", 5000L);

		// Repositoryに渡された商品情報を取得する
		ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);

		verify(productRepository).save(captor.capture());

		Product product = captor.getValue();

		// 登録内容が正しく設定されていることを検証する
		assertEquals("テスト商品", product.getName());
		assertEquals(5000L, product.getPrice());
		assertEquals("ACTIVE", product.getStatus());
	}

	@Test
	@DisplayName("商品名の前後の空白が除去される")
	void register_trimName() {

		productService.register("  テスト商品  ", 5000L);

		ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);

		verify(productRepository).save(captor.capture());

		// 前後の空白が除去されていることを検証する
		assertEquals("テスト商品", captor.getValue().getName());
	}

	@Test
	@DisplayName("商品名が未入力または空白の場合は登録できない")
	void register_blankName() {

		// 未入力・空文字・空白のみの入力を検証する
		assertThrows(
				BusinessRuleException.class,
				() -> productService.register(null, 5000L));

		assertThrows(
				BusinessRuleException.class,
				() -> productService.register("", 5000L));

		assertThrows(
				BusinessRuleException.class,
				() -> productService.register("   ", 5000L));

		// 不正な商品情報が保存されていないことを検証する
		verify(productRepository, never()).save(any(Product.class));
	}

	@Test
	@DisplayName("商品名が100文字の場合は登録できる")
	void register_nameBoundary() {

		String name = "あ".repeat(100);

		// 商品名の最大文字数で登録できることを検証する
		assertDoesNotThrow(
				() -> productService.register(name, 5000L));

		verify(productRepository).save(any(Product.class));
	}

	@Test
	@DisplayName("商品名が101文字の場合は登録できない")
	void register_nameTooLong() {

		String name = "あ".repeat(101);

		BusinessRuleException exception = assertThrows(
				BusinessRuleException.class,
				() -> productService.register(name, 5000L));

		assertEquals(
				"商品名は100文字以内で入力してください",
				exception.getMessage());

		verify(productRepository, never()).save(any(Product.class));
	}

	@Test
	@DisplayName("商品価格が1円の場合は登録できる")
	void register_priceBoundary() {

		// 商品価格の最小値で登録できることを検証する
		assertDoesNotThrow(
				() -> productService.register("テスト商品", 1L));

		verify(productRepository).save(any(Product.class));
	}

	@Test
	@DisplayName("商品価格が未入力または0円以下の場合は登録できない")
	void register_invalidPrice() {

		// 未入力・0円・負数の価格を検証する
		assertThrows(
				BusinessRuleException.class,
				() -> productService.register("テスト商品", null));

		assertThrows(
				BusinessRuleException.class,
				() -> productService.register("テスト商品", 0L));

		assertThrows(
				BusinessRuleException.class,
				() -> productService.register("テスト商品", -1L));

		verify(productRepository, never()).save(any(Product.class));
	}

	@Test
	@DisplayName("存在しない商品を取得すると例外が発生する")
	void getById_notFound() {

		// 指定された商品が存在しない状態を再現する
		when(productRepository.findById(1L))
				.thenReturn(Optional.empty());

		ResourceNotFoundException exception = assertThrows(
				ResourceNotFoundException.class,
				() -> productService.getById(1L));

		assertEquals(
				"指定された商品は存在しません",
				exception.getMessage());
	}

	@Test
	@DisplayName("商品情報を正常に更新できる")
	void update_success() {

		// 更新前の商品情報を作成する
		Product product = new Product();
		product.setId(1L);
		product.setName("変更前の商品");
		product.setPrice(5000L);
		product.setStatus("ACTIVE");

		when(productRepository.findById(1L))
				.thenReturn(Optional.of(product));

		// 商品情報の更新処理を実行する
		productService.update(1L, "変更後の商品", 8000L);

		// 更新内容と既存の販売状態を検証する
		assertEquals("変更後の商品", product.getName());
		assertEquals(8000L, product.getPrice());
		assertEquals("ACTIVE", product.getStatus());

		verify(productRepository).save(product);
	}

	@Test
	@DisplayName("商品を販売停止にできる")
	void inactive_success() {

		Product product = new Product();
		product.setId(1L);
		product.setStatus("ACTIVE");

		when(productRepository.findById(1L))
				.thenReturn(Optional.of(product));

		productService.inactive(1L);

		// 削除ではなく販売状態が変更されることを検証する
		assertEquals("INACTIVE", product.getStatus());

		verify(productRepository).save(product);
		verify(productRepository, never()).delete(any(Product.class));
		verify(productRepository, never()).deleteById(anyLong());
	}

	@Test
	@DisplayName("すでに販売停止されている商品は販売停止にできない")
	void inactive_alreadyInactive() {

		Product product = new Product();
		product.setId(1L);
		product.setStatus("INACTIVE");

		when(productRepository.findById(1L))
				.thenReturn(Optional.of(product));

		// 二重に販売停止する操作が拒否されることを検証する
		BusinessRuleException exception = assertThrows(
				BusinessRuleException.class,
				() -> productService.inactive(1L));

		assertEquals(
				"この商品はすでに販売停止されています",
				exception.getMessage());

		verify(productRepository, never()).save(any(Product.class));
	}

	@Test
	@DisplayName("販売停止中の商品を販売再開できる")
	void active_success() {

		Product product = new Product();
		product.setId(1L);
		product.setStatus("INACTIVE");

		when(productRepository.findById(1L))
				.thenReturn(Optional.of(product));

		productService.active(1L);

		// 販売中の状態に戻ることを検証する
		assertEquals("ACTIVE", product.getStatus());

		verify(productRepository).save(product);
	}
}