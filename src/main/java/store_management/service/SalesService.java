
package store_management.service;

import java.time.LocalDateTime;
import java.time.Year;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import store_management.dto.MonthlySalesSummary;
import store_management.dto.SalesDetailInfo;
import store_management.dto.SalesDetailItem;
import store_management.dto.SalesForm;
import store_management.dto.SalesItemForm;
import store_management.dto.SalesListItem;
import store_management.dto.StaffMonthlySalesSummary;
import store_management.dto.StaffSalesSummary;
import store_management.entity.Product;
import store_management.entity.Sales;
import store_management.entity.SalesDetail;
import store_management.entity.Staff;
import store_management.exception.BusinessRuleException;
import store_management.exception.ResourceNotFoundException;
import store_management.repository.ProductRepository;
import store_management.repository.SalesDetailRepository;
import store_management.repository.SalesRepository;
import store_management.repository.StaffRepository;
import store_management.security.CustomUserDetails;

// 売上情報の登録・更新・削除・取得を担当するService
@Service
public class SalesService {

	// 売上情報のDB操作を担当するRepository
	private final SalesRepository salesRepository;

	// スタッフ情報のDB操作を担当するRepository
	private final StaffRepository staffRepository;

	// 売上明細のDB操作を担当するRepository
	private final SalesDetailRepository salesDetailRepository;

	// 商品情報のDB操作を担当するRepository
	private final ProductRepository productRepository;

	// 操作履歴の記録を担当するService
	private final AuditLogService auditLogService;

	// 必要なRepositoryとServiceを受け取るコンストラクタ
	public SalesService(
			SalesRepository salesRepository,
			StaffRepository staffRepository,
			SalesDetailRepository salesDetailRepository,
			ProductRepository productRepository,
			AuditLogService auditLogService) {
		this.salesRepository = salesRepository;
		this.staffRepository = staffRepository;
		this.salesDetailRepository = salesDetailRepository;
		this.productRepository = productRepository;
		this.auditLogService = auditLogService;
	}

	// 権限に応じて売上一覧を取得する
	@Transactional(readOnly = true)
	public List<Sales> getSales() {
		CustomUserDetails userDetails = getCurrentUserDetails();

		// 管理者には全スタッフの売上一覧を返す
		if (isAdmin(userDetails)) {
			return salesRepository.findAllByOrderBySaleDateDesc();
		}

		// スタッフ本人の売上一覧だけを返す
		if (isUser(userDetails)) {
			return salesRepository.findByStaffIdOrderBySaleDateDesc(getStaffId());
		}

		throw new BusinessRuleException("売上一覧を取得する権限がありません");
	}

	// 権限に応じてスタッフ名を含めた売上一覧を取得する
	@Transactional(readOnly = true)
	public List<SalesListItem> getSalesList() {
		CustomUserDetails userDetails = getCurrentUserDetails();

		// 管理者には全スタッフの売上一覧を返す
		if (isAdmin(userDetails)) {
			return salesRepository.findAllSalesListItems();
		}

		// スタッフ本人には本人の売上一覧だけを返す
		if (isUser(userDetails)) {
			return salesRepository.findSalesListItemsByStaffId(getStaffId());
		}

		throw new BusinessRuleException("売上一覧を取得する権限がありません");
	}

	// 指定された売上情報を取得する
	// USERは本人の売上情報だけ取得できる
	@Transactional(readOnly = true)
	public Sales getSale(Long id) {
		CustomUserDetails userDetails = getCurrentUserDetails();

		Sales sale = salesRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException(
						"指定された売上データは存在しません"));

		// 管理者にはすべての売上情報の取得を許可する
		if (isAdmin(userDetails)) {
			return sale;
		}

		// スタッフには本人の売上情報だけを返す
		if (isUser(userDetails)
				&& sale.getStaffId().equals(getStaffId())) {
			return sale;
		}

		throw new ResourceNotFoundException("指定された売上データは存在しません");
	}

	// 売上詳細画面に表示する売上情報を取得する
	@Transactional(readOnly = true)
	public SalesDetailInfo getSalesDetailInfo(Long id) {

		// 権限を確認しながら売上情報を取得する
		Sales sale = getSale(id);

		// 売上を担当したスタッフ情報を取得する
		Staff staff = staffRepository.findById(sale.getStaffId())
				.orElseThrow(() -> new ResourceNotFoundException(
						"担当スタッフが存在しません"));

		// 売上詳細画面用のDTOを作成して返す
		return new SalesDetailInfo(
				sale.getId(),
				sale.getStaffId(),
				staff.getName(),
				sale.getSaleDate(),
				sale.getAmount());
	}

	// 指定された売上の商品の内訳を取得する
	@Transactional(readOnly = true)
	public List<SalesDetailItem> getSalesDetailItems(Long salesId) {

		// 売上情報を取得して閲覧権限を確認する
		getSale(salesId);

		// 売上IDに紐付く明細を取得する
		List<SalesDetail> details = salesDetailRepository.findBySalesId(salesId);

		// 画面表示用のDTOリストを作成する
		List<SalesDetailItem> items = new ArrayList<>();

		// 明細情報をDTOに変換する
		for (SalesDetail detail : details) {
			items.add(new SalesDetailItem(
					detail.getProductName(),
					detail.getUnitPrice(),
					detail.getQuantity(),
					detail.getSubtotal()));
		}

		return items;
	}

	// 売上編集画面に設定する商品IDと数量を取得する
	@Transactional(readOnly = true)
	public List<SalesItemForm> getSalesEditItems(Long salesId) {

		// 売上情報を取得して編集対象の存在と権限を確認する
		getSale(salesId);

		// 売上IDに紐付く明細を取得する
		List<SalesDetail> details = salesDetailRepository.findBySalesId(salesId);

		// 編集画面用の商品情報リストを作成する
		List<SalesItemForm> items = new ArrayList<>();

		// DBの明細情報から商品IDと数量を取り出す
		for (SalesDetail detail : details) {
			SalesItemForm item = new SalesItemForm();
			item.setProductId(detail.getProductId());
			item.setProductName(detail.getProductName());
			item.setQuantity(detail.getQuantity());
			item.setUnitPrice(detail.getUnitPrice());
			item.setManualEntry(detail.getProductId() == null);

			items.add(item);
		}

		return items;
	}

	// スタッフ別の全期間の売上集計を取得する
	@Transactional(readOnly = true)
	public List<StaffSalesSummary> getStaffSalesSummary() {
		return salesRepository.findStaffSalesSummary();
	}

	// 今年の1月1日から現在までのスタッフ別売上ランキングを取得する
	@Transactional(readOnly = true)
	public List<StaffSalesSummary> getAnnualStaffSalesSummary() {

		// 今年の1月1日を検索開始日時に設定する
		LocalDateTime startDate = Year.now()
				.atDay(1)
				.atStartOfDay();

		// 現在日時を検索終了日時に設定する
		LocalDateTime endDate = LocalDateTime.now();

		// 今年の売上をスタッフごとに集計する
		return salesRepository.findStaffSalesSummaryByPeriod(
				startDate,
				endDate);
	}

	// 今月1日から現在までのスタッフ別売上ランキングを取得する
	@Transactional(readOnly = true)
	public List<StaffSalesSummary> getCurrentMonthStaffSalesSummary() {

		// 今月の初日を検索開始日時に設定する
		LocalDateTime startDate = YearMonth.now()
				.atDay(1)
				.atStartOfDay();

		// 現在日時を検索終了日時に設定する
		LocalDateTime endDate = LocalDateTime.now();

		// 今月の売上をスタッフごとに集計する
		return salesRepository.findStaffSalesSummaryByPeriod(
				startDate,
				endDate);
	}

	// 月別の売上集計を取得する
	@Transactional(readOnly = true)
	public List<MonthlySalesSummary> getMonthlySalesSummary() {
		return salesRepository.findMonthlySalesSummary();
	}

	// 全売上金額の合計を取得する
	@Transactional(readOnly = true)
	public Long getTotalSalesAmount() {
		return salesRepository.findTotalSalesAmount();
	}

	// 売上情報を新規登録し、操作履歴を記録する
	@Transactional
	public void registerSale(SalesForm salesForm) {

		CustomUserDetails userDetails = getCurrentUserDetails();

		// 売上登録は管理者のみ許可する
		if (!isAdmin(userDetails)) {
			throw new BusinessRuleException("売上を登録する権限がありません");
		}

		// 登録対象のスタッフが存在することを確認する
		Staff staff = staffRepository.findById(salesForm.getStaffId())
				.orElseThrow(() -> new ResourceNotFoundException(
						"指定されたスタッフは存在しません"));

		// 退職済みスタッフへの売上登録を禁止する
		if (!"ACTIVE".equals(staff.getStatus())) {
			throw new BusinessRuleException("退職済みスタッフには売上を登録できません");
		}

		// 商品情報が入力されていることを確認する
		if (salesForm.getItems() == null || salesForm.getItems().isEmpty()) {
			throw new BusinessRuleException("商品を1件以上入力してください");
		}

		// 商品IDごとの売上明細を保持する
		Map<Long, SalesDetail> detailMap = new LinkedHashMap<>();

		// 商品マスターを使用しない手入力商品の明細
		List<SalesDetail> manualDetails = new ArrayList<>();

		for (SalesItemForm item : salesForm.getItems()) {

			// 数量が正しく入力されていることを確認する
			if (item.getQuantity() == null || item.getQuantity() <= 0) {
				throw new BusinessRuleException("数量は1以上を入力してください");
			}

			// 商品マスターから選択された商品か確認する
			if (item.getProductId() != null) {

				// 商品マスターから商品情報を取得する
				Product product = productRepository.findById(item.getProductId())
						.orElseThrow(() -> new ResourceNotFoundException(
								"指定された商品は存在しません"));

				// 販売停止中の商品は新規登録できない
				if (!"ACTIVE".equals(product.getStatus())) {
					throw new BusinessRuleException(
							"販売停止中の商品は登録できません");
				}

				// 商品マスターの情報を使って商品名と単価を決定する
				String productName = product.getName();
				Long unitPrice = product.getPrice();

				// 商品マスターの情報が正しいことを確認する
				if (productName == null || productName.isBlank()
						|| productName.length() > 100
						|| unitPrice == null || unitPrice <= 0) {
					throw new BusinessRuleException(
							"商品マスターの商品情報が正しくありません");
				}

				// 商品IDが既に登録されているか確認する
				SalesDetail existingDetail = detailMap.get(product.getId());

				if (existingDetail != null) {

					// 同じ商品の数量を合算する
					try {
						existingDetail.setQuantity(
								Math.addExact(
										existingDetail.getQuantity(),
										item.getQuantity()));
					} catch (ArithmeticException e) {
						throw new BusinessRuleException("商品の数量が大きすぎます");
					}

				} else {

					// 商品マスターの商品IDを持つ売上明細を作成する
					SalesDetail detail = new SalesDetail();
					detail.setProductId(product.getId());
					detail.setProductName(productName);
					detail.setUnitPrice(unitPrice);
					detail.setQuantity(item.getQuantity());

					detailMap.put(product.getId(), detail);
				}

			} else {

				// 手入力商品の商品名と単価を確認する
				if (item.getProductName() == null
						|| item.getProductName().isBlank()
						|| item.getProductName().length() > 100
						|| item.getUnitPrice() == null
						|| item.getUnitPrice() <= 0) {
					throw new BusinessRuleException(
							"商品名・単価を正しく入力してください");
				}

				// 商品マスターを使用しない手入力商品の明細を作成する
				SalesDetail detail = new SalesDetail();
				detail.setProductId(null);
				detail.setProductName(item.getProductName());
				detail.setUnitPrice(item.getUnitPrice());
				detail.setQuantity(item.getQuantity());

				manualDetails.add(detail);
			}
		}

		// 商品マスター商品と手入力商品の明細をまとめる
		List<SalesDetail> details = new ArrayList<>(detailMap.values());
		details.addAll(manualDetails);

		// 売上合計金額を計算する
		Long totalAmount = 0L;

		for (SalesDetail detail : details) {
			try {
				Long subtotal = Math.multiplyExact(
						detail.getUnitPrice(),
						detail.getQuantity().longValue());

				detail.setSubtotal(subtotal);
				totalAmount = Math.addExact(totalAmount, subtotal);

			} catch (ArithmeticException e) {
				throw new BusinessRuleException("売上金額が大きすぎます");
			}
		}

		// 売上情報を作成する
		Sales sale = new Sales();
		sale.setStaffId(staff.getId());
		sale.setSaleDate(salesForm.getSaleDate());

		// 既存DBとの互換性のため商品名を設定する
		sale.setItemName(
				details.size() == 1
						? details.get(0).getProductName()
						: "複数商品");

		sale.setAmount(totalAmount);
		sale.setCreatedBy(userDetails.getUserId());
		sale.setUpdatedBy(userDetails.getUserId());

		// 売上情報をDBに保存する
		sale = salesRepository.save(sale);

		// 保存した売上IDを各明細に設定する
		for (SalesDetail detail : details) {
			detail.setSalesId(sale.getId());
		}

		// 売上明細をDBに保存する
		salesDetailRepository.saveAll(details);

		// 操作履歴に記録する新しい売上情報を作成する
		Map<String, Object> newValues = new LinkedHashMap<>();
		newValues.put("staffId", sale.getStaffId());
		newValues.put("saleDate", sale.getSaleDate());
		newValues.put("itemName", sale.getItemName());
		newValues.put("amount", sale.getAmount());

		// 売上登録の操作履歴を保存する
		auditLogService.saveLog(
				"SALES",
				sale.getId(),
				"CREATE",
				userDetails.getUserId(),
				null,
				newValues);
	}

	// 売上情報を更新し、変更前後の内容を操作履歴に記録する
	@Transactional
	public void updateSale(SalesForm salesForm) {

		CustomUserDetails userDetails = getCurrentUserDetails();

		// 売上編集は管理者のみ許可する
		if (!isAdmin(userDetails)) {
			throw new BusinessRuleException("売上を編集する権限がありません");
		}

		// 変更先のスタッフが存在することを確認する
		staffRepository.findById(salesForm.getStaffId())
				.orElseThrow(() -> new ResourceNotFoundException(
						"指定されたスタッフは存在しません"));

		// 更新対象の売上情報を取得する
		Sales sale = getSale(salesForm.getId());

		// 商品情報が入力されていることを確認する
		if (salesForm.getItems() == null || salesForm.getItems().isEmpty()) {
			throw new BusinessRuleException("商品を1件以上入力してください");
		}

		// 更新前の商品明細を取得する
		List<SalesDetail> oldDetails = salesDetailRepository.findBySalesId(sale.getId());

		// 更新前の商品明細を操作履歴用に記録する
		List<Map<String, Object>> oldItems = new ArrayList<>();

		for (SalesDetail detail : oldDetails) {
			Map<String, Object> oldItem = new LinkedHashMap<>();
			oldItem.put("productId", detail.getProductId());
			oldItem.put("productName", detail.getProductName());
			oldItem.put("unitPrice", detail.getUnitPrice());
			oldItem.put("quantity", detail.getQuantity());
			oldItem.put("subtotal", detail.getSubtotal());
			oldItems.add(oldItem);
		}

		// 商品IDごとの売上明細を保持する
		Map<Long, SalesDetail> detailMap = new LinkedHashMap<>();

		// 商品マスターを使用しない手入力商品の明細
		List<SalesDetail> manualDetails = new ArrayList<>();

		for (SalesItemForm item : salesForm.getItems()) {

			// 数量が正しく入力されていることを確認する
			if (item.getQuantity() == null || item.getQuantity() <= 0) {
				throw new BusinessRuleException("数量は1以上を入力してください");
			}

			// 商品マスターから選択された商品か確認する
			if (item.getProductId() != null) {

				// 商品マスターに商品が存在することを確認する
				Product product = productRepository.findById(item.getProductId())
						.orElseThrow(() -> new ResourceNotFoundException(
								"指定された商品は存在しません"));

				// 商品マスターの商品名と単価を使用する
				String productName = product.getName();
				Long unitPrice = product.getPrice();

				// 商品マスターの情報が正しいことを確認する
				if (productName == null || productName.isBlank()
						|| productName.length() > 100
						|| unitPrice == null || unitPrice <= 0) {
					throw new BusinessRuleException(
							"商品マスターの商品情報が正しくありません");
				}

				// 商品IDが既に登録されているか確認する
				SalesDetail existingDetail = detailMap.get(product.getId());

				if (existingDetail != null) {

					// 同じ商品の数量を合算する
					try {
						existingDetail.setQuantity(
								Math.addExact(
										existingDetail.getQuantity(),
										item.getQuantity()));
					} catch (ArithmeticException e) {
						throw new BusinessRuleException("商品の数量が大きすぎます");
					}

				} else {

					// 商品マスターの商品IDを持つ売上明細を作成する
					SalesDetail detail = new SalesDetail();
					detail.setSalesId(sale.getId());
					detail.setProductId(product.getId());
					detail.setProductName(productName);
					detail.setUnitPrice(unitPrice);
					detail.setQuantity(item.getQuantity());

					detailMap.put(product.getId(), detail);
				}

			} else {

				// 手入力商品の商品名と単価を確認する
				if (item.getProductName() == null
						|| item.getProductName().isBlank()
						|| item.getProductName().length() > 100
						|| item.getUnitPrice() == null
						|| item.getUnitPrice() <= 0) {
					throw new BusinessRuleException(
							"商品名・単価を正しく入力してください");
				}

				// 商品マスターを使用しない手入力商品の明細を作成する
				SalesDetail detail = new SalesDetail();
				detail.setSalesId(sale.getId());
				detail.setProductId(null);
				detail.setProductName(item.getProductName());
				detail.setUnitPrice(item.getUnitPrice());
				detail.setQuantity(item.getQuantity());

				manualDetails.add(detail);
			}
		}

		// 商品マスター商品と手入力商品の明細をまとめる
		List<SalesDetail> newDetails = new ArrayList<>(detailMap.values());
		newDetails.addAll(manualDetails);

		// 売上合計金額を計算する
		Long totalAmount = 0L;

		for (SalesDetail detail : newDetails) {
			try {
				Long subtotal = Math.multiplyExact(
						detail.getUnitPrice(),
						detail.getQuantity().longValue());

				detail.setSubtotal(subtotal);
				totalAmount = Math.addExact(totalAmount, subtotal);

			} catch (ArithmeticException e) {
				throw new BusinessRuleException("売上金額が大きすぎます");
			}
		}

		// 更新前の売上情報を記録する
		Map<String, Object> oldValues = new LinkedHashMap<>();
		oldValues.put("staffId", sale.getStaffId());
		oldValues.put("saleDate", sale.getSaleDate());
		oldValues.put("itemName", sale.getItemName());
		oldValues.put("amount", sale.getAmount());
		oldValues.put("items", oldItems);

		// 売上情報を更新する
		sale.setStaffId(salesForm.getStaffId());
		sale.setSaleDate(salesForm.getSaleDate());

		// 既存DBとの互換性のため商品名を設定する
		sale.setItemName(
				newDetails.size() == 1
						? newDetails.get(0).getProductName()
						: "複数商品");

		sale.setAmount(totalAmount);
		sale.setUpdatedBy(userDetails.getUserId());

		// 古い明細を削除する
		salesDetailRepository.deleteBySalesId(sale.getId());

		// 新しい明細をDBに保存する
		salesDetailRepository.saveAll(newDetails);

		// 更新した売上情報をDBに保存する
		sale = salesRepository.save(sale);

		// 更新後の商品明細を操作履歴用に記録する
		List<Map<String, Object>> newItems = new ArrayList<>();

		for (SalesDetail detail : newDetails) {
			Map<String, Object> newItem = new LinkedHashMap<>();
			newItem.put("productId", detail.getProductId());
			newItem.put("productName", detail.getProductName());
			newItem.put("unitPrice", detail.getUnitPrice());
			newItem.put("quantity", detail.getQuantity());
			newItem.put("subtotal", detail.getSubtotal());
			newItems.add(newItem);
		}

		// 更新後の売上情報を記録する
		Map<String, Object> newValues = new LinkedHashMap<>();
		newValues.put("staffId", sale.getStaffId());
		newValues.put("saleDate", sale.getSaleDate());
		newValues.put("itemName", sale.getItemName());
		newValues.put("amount", sale.getAmount());
		newValues.put("items", newItems);

		// 売上更新の操作履歴を保存する
		auditLogService.saveLog(
				"SALES",
				sale.getId(),
				"UPDATE",
				userDetails.getUserId(),
				oldValues,
				newValues);
	}

	// 売上情報を削除し、削除前の内容を操作履歴に記録する
	@Transactional
	public void deleteSale(Long id) {
		CustomUserDetails userDetails = getCurrentUserDetails();

		// 売上削除は管理者のみ許可する
		if (!isAdmin(userDetails)) {
			throw new BusinessRuleException("売上を削除する権限がありません");
		}

		// 削除対象の売上情報を取得する
		Sales sale = getSale(id);

		// 削除前の売上情報を記録する
		Map<String, Object> oldValues = new LinkedHashMap<>();
		oldValues.put("staffId", sale.getStaffId());
		oldValues.put("saleDate", sale.getSaleDate());
		oldValues.put("itemName", sale.getItemName());
		oldValues.put("amount", sale.getAmount());

		// 売上削除の操作履歴を保存する
		auditLogService.saveLog(
				"SALES",
				sale.getId(),
				"DELETE",
				userDetails.getUserId(),
				oldValues,
				null);

		// 売上情報をDBから削除する
		salesRepository.delete(sale);
	}

	// ログイン中のユーザーに紐付くスタッフIDを取得する
	public Long getStaffId() {
		CustomUserDetails userDetails = getCurrentUserDetails();

		// スタッフIDが紐付いていない場合はエラーにする
		if (userDetails.getStaffId() == null) {
			throw new BusinessRuleException(
					"ログインユーザーにスタッフが紐付いていません");
		}

		return userDetails.getStaffId();
	}

	// 認証情報からログイン中のユーザー情報を取得する
	private CustomUserDetails getCurrentUserDetails() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		if (authentication == null
				|| !authentication.isAuthenticated()
				|| !(authentication.getPrincipal() instanceof CustomUserDetails userDetails)) {
			throw new BusinessRuleException("ログイン情報を取得できません");
		}

		return userDetails;
	}

	// 指定されたユーザーがADMIN権限を持っているか確認する
	private boolean isAdmin(CustomUserDetails userDetails) {
		return userDetails.getAuthorities().contains(
				new SimpleGrantedAuthority("ROLE_ADMIN"));
	}

	// 指定されたユーザーがUSER権限を持っているか確認する
	private boolean isUser(CustomUserDetails userDetails) {
		return userDetails.getAuthorities().contains(
				new SimpleGrantedAuthority("ROLE_USER"));
	}

	// スタッフ本人の指定月の売上合計を取得する
	@Transactional(readOnly = true)
	public Long getMonthlySalesAmount(Long staffId, YearMonth targetMonth) {

		// 対象月の初日を検索開始日時に設定する
		LocalDateTime startDate = targetMonth.atDay(1).atStartOfDay();

		// 翌月の初日を検索終了日時に設定する
		LocalDateTime endDate = targetMonth.plusMonths(1)
				.atDay(1)
				.atStartOfDay();

		// 指定スタッフの対象期間内の売上合計を取得する
		return salesRepository.findTotalSalesAmountByStaffIdAndPeriod(
				staffId,
				startDate,
				endDate);
	}

	// 指定スタッフの指定年の売上合計を取得する
	@Transactional(readOnly = true)
	public Long getAnnualSalesAmount(Long staffId, Year targetYear) {

		// 対象年の1月1日を検索開始日時に設定する
		LocalDateTime startDate = targetYear
				.atDay(1)
				.atStartOfDay();

		// 翌年の1月1日を検索終了日時に設定する
		LocalDateTime endDate = targetYear
				.plusYears(1)
				.atDay(1)
				.atStartOfDay();

		// 指定スタッフの対象期間内の売上合計を取得する
		return salesRepository.findTotalSalesAmountByStaffIdAndPeriod(
				staffId,
				startDate,
				endDate);
	}

	// ログイン中のスタッフ本人の月別売上履歴を取得する
	@Transactional(readOnly = true)
	public List<StaffMonthlySalesSummary> getMyMonthlySales() {
		return salesRepository.findMonthlySalesByStaffId(getStaffId());
	}
}
