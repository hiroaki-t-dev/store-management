package store_management.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import store_management.dto.SalesForm;
import store_management.dto.SalesItemForm;
import store_management.entity.Product;
import store_management.entity.Sales;
import store_management.entity.SalesDetail;
import store_management.entity.Staff;
import store_management.entity.User;
import store_management.exception.BusinessRuleException;
import store_management.exception.ResourceNotFoundException;
import store_management.repository.ProductRepository;
import store_management.repository.SalesDetailRepository;
import store_management.repository.SalesRepository;
import store_management.repository.StaffRepository;
import store_management.security.CustomUserDetails;

// 売上情報の管理処理を検証する単体テスト
@ExtendWith(MockitoExtension.class)
class SalesServiceTest {

	// 売上情報のDB操作を代替するモックRepository
	@Mock
	private SalesRepository salesRepository;

	// スタッフ情報のDB操作を代替するモックRepository
	@Mock
	private StaffRepository staffRepository;

	// 売上明細のDB操作を代替するモックRepository
	@Mock
	private SalesDetailRepository salesDetailRepository;

	// 商品情報のDB操作を代替するモックRepository
	@Mock
	private ProductRepository productRepository;

	// 操作履歴の記録を代替するモックService
	@Mock
	private AuditLogService auditLogService;

	// テスト対象のService
	@InjectMocks
	private SalesService salesService;

	// 保存された売上明細を取得するCaptor
	@Captor
	private ArgumentCaptor<List<SalesDetail>> detailsCaptor;

	// テストで使用する固定の売上日時
	private static final LocalDateTime SALE_DATE = LocalDateTime.of(2026, 12, 1, 18, 0);

	// 各テストの実行前に管理者の認証情報を設定する
	@BeforeEach
	void setUp() {
		setLoginUser("ADMIN", null);
	}

	// 各テストの実行後に認証情報を削除する
	@AfterEach
	void tearDown() {
		SecurityContextHolder.clearContext();
	}

	@Test
	@DisplayName("複数商品の売上金額を正しく計算して登録できる")
	void registerSale_success() {

		mockStaff("ACTIVE");
		mockSalesSave();

		Product product1 = createProduct(1L, "商品A", 5000L, "ACTIVE");

		Product product2 = createProduct(2L, "商品B", 3000L, "ACTIVE");

		when(productRepository.findById(1L))
				.thenReturn(Optional.of(product1));

		when(productRepository.findById(2L))
				.thenReturn(Optional.of(product2));

		SalesForm form = createSalesForm(
				createItem(1L, 2),
				createItem(2L, 3));

		// 売上登録処理を実行する
		salesService.registerSale(form);

		// 保存された売上情報を取得する
		ArgumentCaptor<Sales> captor = ArgumentCaptor.forClass(Sales.class);

		verify(salesRepository).save(captor.capture());

		Sales sale = captor.getValue();

		// 売上合計金額と登録者を検証する
		assertEquals(19000L, sale.getAmount());
		assertEquals(1L, sale.getStaffId());
		assertEquals(SALE_DATE, sale.getSaleDate());
		assertEquals("複数商品", sale.getItemName());
		assertEquals(1L, sale.getCreatedBy());
		assertEquals(1L, sale.getUpdatedBy());

		// 保存された売上明細を検証する
		verify(salesDetailRepository)
				.saveAll(detailsCaptor.capture());

		List<SalesDetail> details = detailsCaptor.getValue();

		assertEquals(2, details.size());
		assertEquals(10000L, details.get(0).getSubtotal());
		assertEquals(9000L, details.get(1).getSubtotal());
		assertEquals(100L, details.get(0).getSalesId());
		assertEquals(100L, details.get(1).getSalesId());

		// 売上登録の操作履歴が記録されることを検証する
		verify(auditLogService).saveLog(
				eq("SALES"),
				eq(100L),
				eq("CREATE"),
				eq(1L),
				isNull(),
				argThat(values -> Long.valueOf(19000L)
						.equals(values.get("amount"))));
	}

	@Test
	@DisplayName("同じ商品の数量を合算して登録できる")
	void registerSale_mergeSameProduct() {

		mockStaff("ACTIVE");
		mockSalesSave();

		Product product = createProduct(1L, "商品A", 5000L, "ACTIVE");

		when(productRepository.findById(1L))
				.thenReturn(Optional.of(product));

		SalesForm form = createSalesForm(
				createItem(1L, 2),
				createItem(1L, 3));

		salesService.registerSale(form);

		verify(salesDetailRepository)
				.saveAll(detailsCaptor.capture());

		List<SalesDetail> details = detailsCaptor.getValue();

		// 同一商品が1件の明細にまとめられることを検証する
		assertEquals(1, details.size());
		assertEquals(5, details.get(0).getQuantity());
		assertEquals(25000L, details.get(0).getSubtotal());
	}

	@Test
	@DisplayName("商品マスターを使用せず手入力商品を登録できる")
	void registerSale_manualItem() {

		mockStaff("ACTIVE");
		mockSalesSave();

		SalesForm form = createSalesForm(
				createManualItem("手入力商品", 2000L, 3));

		salesService.registerSale(form);

		verify(salesDetailRepository)
				.saveAll(detailsCaptor.capture());

		SalesDetail detail = detailsCaptor.getValue().get(0);

		// 手入力商品の明細情報を検証する
		assertNull(detail.getProductId());
		assertEquals("手入力商品", detail.getProductName());
		assertEquals(2000L, detail.getUnitPrice());
		assertEquals(3, detail.getQuantity());
		assertEquals(6000L, detail.getSubtotal());

		// 商品マスターへの問い合わせがないことを検証する
		verifyNoInteractions(productRepository);
	}

	@Test
	@DisplayName("スタッフ権限では売上を登録できない")
	void registerSale_notAdmin() {

		setLoginUser("USER", 1L);

		SalesForm form = createSalesForm(
				createItem(1L, 1));

		BusinessRuleException exception = assertThrows(
				BusinessRuleException.class,
				() -> salesService.registerSale(form));

		assertEquals(
				"売上を登録する権限がありません",
				exception.getMessage());

		// 権限違反時にDB操作や操作履歴の記録が行われないことを検証する
		verifyNoInteractions(
				salesRepository,
				staffRepository,
				productRepository,
				salesDetailRepository,
				auditLogService);
	}

	@Test
	@DisplayName("退職済みスタッフには売上を登録できない")
	void registerSale_inactiveStaff() {

		mockStaff("INACTIVE");

		SalesForm form = createSalesForm(
				createItem(1L, 1));

		BusinessRuleException exception = assertThrows(
				BusinessRuleException.class,
				() -> salesService.registerSale(form));

		assertEquals(
				"退職済みスタッフには売上を登録できません",
				exception.getMessage());

		verifyNoSalesRegistration();
	}

	@Test
	@DisplayName("販売停止中の商品は売上登録できない")
	void registerSale_inactiveProduct() {

		mockStaff("ACTIVE");

		Product product = createProduct(1L, "販売停止商品", 5000L, "INACTIVE");

		when(productRepository.findById(1L))
				.thenReturn(Optional.of(product));

		SalesForm form = createSalesForm(
				createItem(1L, 1));

		BusinessRuleException exception = assertThrows(
				BusinessRuleException.class,
				() -> salesService.registerSale(form));

		assertEquals(
				"販売停止中の商品は登録できません",
				exception.getMessage());

		verifyNoSalesRegistration();
	}

	@Test
	@DisplayName("商品が未入力の場合は売上登録できない")
	void registerSale_emptyItems() {

		mockStaff("ACTIVE");

		SalesForm form = createSalesForm();

		BusinessRuleException exception = assertThrows(
				BusinessRuleException.class,
				() -> salesService.registerSale(form));

		assertEquals(
				"商品を1件以上入力してください",
				exception.getMessage());

		verifyNoSalesRegistration();
	}

	@Test
	@DisplayName("商品の数量が0の場合は売上登録できない")
	void registerSale_invalidQuantity() {

		mockStaff("ACTIVE");

		SalesForm form = createSalesForm(
				createItem(1L, 0));

		BusinessRuleException exception = assertThrows(
				BusinessRuleException.class,
				() -> salesService.registerSale(form));

		assertEquals(
				"数量は1以上を入力してください",
				exception.getMessage());

		verifyNoSalesRegistration();
	}

	@Test
	@DisplayName("売上金額がLong型の上限を超える場合は登録できない")
	void registerSale_amountOverflow() {

		mockStaff("ACTIVE");

		SalesForm form = createSalesForm(
				createManualItem(
						"テスト商品", Long.MAX_VALUE, 2));

		// 金額計算時のオーバーフローを検証する
		BusinessRuleException exception = assertThrows(
				BusinessRuleException.class,
				() -> salesService.registerSale(form));

		assertEquals(
				"売上金額が大きすぎます",
				exception.getMessage());

		verifyNoSalesRegistration();
	}

	@Test
	@DisplayName("売上情報と売上明細を正常に更新できる")
	void updateSale_success() {

		mockStaff("ACTIVE");

		Sales sale = createSale(100L, 1L, 5000L);

		when(salesRepository.findById(100L))
				.thenReturn(Optional.of(sale));

		when(salesDetailRepository.findBySalesId(100L))
				.thenReturn(List.of());

		when(salesRepository.save(any(Sales.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));

		SalesForm form = createSalesForm(
				createManualItem("変更後の商品", 8000L, 2));

		form.setId(100L);

		salesService.updateSale(form);

		// 更新後の売上情報を検証する
		assertEquals(16000L, sale.getAmount());
		assertEquals("変更後の商品", sale.getItemName());
		assertEquals(1L, sale.getUpdatedBy());

		// 古い明細が削除され、新しい明細が保存されることを検証する
		verify(salesDetailRepository).deleteBySalesId(100L);

		verify(salesDetailRepository)
				.saveAll(detailsCaptor.capture());

		SalesDetail detail = detailsCaptor.getValue().get(0);

		assertEquals(100L, detail.getSalesId());
		assertEquals(16000L, detail.getSubtotal());

		verify(salesRepository).save(sale);

		// 変更前後の売上金額が操作履歴に記録されることを検証する
		verify(auditLogService).saveLog(
				eq("SALES"),
				eq(100L),
				eq("UPDATE"),
				eq(1L),
				argThat(values -> Long.valueOf(5000L)
						.equals(values.get("amount"))),
				argThat(values -> Long.valueOf(16000L)
						.equals(values.get("amount"))));
	}

	@Test
	@DisplayName("売上情報を削除し操作履歴を記録できる")
	void deleteSale_success() {

		Sales sale = createSale(100L, 1L, 5000L);

		when(salesRepository.findById(100L))
				.thenReturn(Optional.of(sale));

		salesService.deleteSale(100L);

		// 指定された売上情報が削除されることを検証する
		verify(salesRepository).delete(sale);

		// 削除前の売上情報が操作履歴に記録されることを検証する
		verify(auditLogService).saveLog(
				eq("SALES"),
				eq(100L),
				eq("DELETE"),
				eq(1L),
				argThat(values -> Long.valueOf(5000L)
						.equals(values.get("amount"))),
				isNull());
	}

	@Test
	@DisplayName("スタッフは自身の売上情報を取得できる")
	void getSale_ownSales() {

		setLoginUser("USER", 1L);

		Sales sale = createSale(100L, 1L, 5000L);

		when(salesRepository.findById(100L))
				.thenReturn(Optional.of(sale));

		Sales result = salesService.getSale(100L);

		// 本人の売上情報が取得できることを検証する
		assertSame(sale, result);
	}

	@Test
	@DisplayName("スタッフは他のスタッフの売上情報を取得できない")
	void getSale_otherStaffSales() {

		setLoginUser("USER", 1L);

		Sales sale = createSale(100L, 2L, 5000L);

		when(salesRepository.findById(100L))
				.thenReturn(Optional.of(sale));

		ResourceNotFoundException exception = assertThrows(
				ResourceNotFoundException.class,
				() -> salesService.getSale(100L));

		assertEquals(
				"指定された売上データは存在しません",
				exception.getMessage());
	}

	// 指定された権限を持つログインユーザーを設定する
	private void setLoginUser(String role, Long staffId) {

		User user = new User();
		user.setId(1L);
		user.setUsername("test-user");
		user.setRole(role);
		user.setStaffId(staffId);

		CustomUserDetails userDetails = new CustomUserDetails(user);

		UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
				userDetails,
				null,
				userDetails.getAuthorities());

		SecurityContextHolder.getContext()
				.setAuthentication(authentication);
	}

	// 指定されたステータスのスタッフが存在する状態を再現する
	private void mockStaff(String status) {

		Staff staff = new Staff();
		staff.setId(1L);
		staff.setName("テストスタッフ");
		staff.setStatus(status);

		when(staffRepository.findById(1L))
				.thenReturn(Optional.of(staff));
	}

	// 売上保存時にDBからIDが採番される処理を再現する
	private void mockSalesSave() {

		when(salesRepository.save(any(Sales.class)))
				.thenAnswer(invocation -> {

					Sales sale = invocation.getArgument(0);
					sale.setId(100L);

					return sale;
				});
	}

	// テスト用の商品情報を作成する
	private Product createProduct(
			Long id, String name, Long price, String status) {

		Product product = new Product();
		product.setId(id);
		product.setName(name);
		product.setPrice(price);
		product.setStatus(status);

		return product;
	}

	// 商品マスターから選択した商品の入力情報を作成する
	private SalesItemForm createItem(
			Long productId, Integer quantity) {

		SalesItemForm item = new SalesItemForm();
		item.setProductId(productId);
		item.setQuantity(quantity);
		item.setManualEntry(false);

		return item;
	}

	// 手入力商品の入力情報を作成する
	private SalesItemForm createManualItem(
			String name, Long unitPrice, Integer quantity) {

		SalesItemForm item = new SalesItemForm();
		item.setProductName(name);
		item.setUnitPrice(unitPrice);
		item.setQuantity(quantity);
		item.setManualEntry(true);

		return item;
	}

	// 売上登録・更新用の入力情報を作成する
	private SalesForm createSalesForm(SalesItemForm... items) {

		SalesForm form = new SalesForm();
		form.setStaffId(1L);
		form.setSaleDate(SALE_DATE);
		form.setItems(List.of(items));

		return form;
	}

	// テスト用の既存売上情報を作成する
	private Sales createSale(
			Long id, Long staffId, Long amount) {

		Sales sale = new Sales();
		sale.setId(id);
		sale.setStaffId(staffId);
		sale.setSaleDate(SALE_DATE);
		sale.setItemName("テスト商品");
		sale.setAmount(amount);

		return sale;
	}

	// 不正な売上情報や操作履歴が保存されていないことを検証する
	private void verifyNoSalesRegistration() {

		verifyNoInteractions(
				salesRepository,
				salesDetailRepository,
				auditLogService);
	}
}