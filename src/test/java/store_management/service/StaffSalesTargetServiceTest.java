package store_management.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import store_management.entity.StaffSalesTarget;
import store_management.exception.BusinessRuleException;
import store_management.exception.ResourceNotFoundException;
import store_management.repository.StaffSalesTargetRepository;

// スタッフ個人の売上目標の管理処理を検証する単体テスト
@ExtendWith(MockitoExtension.class)
class StaffSalesTargetServiceTest {

	// 個人売上目標のDB操作を代替するモックRepository
	@Mock
	private StaffSalesTargetRepository staffSalesTargetRepository;

	// テスト対象のService
	@InjectMocks
	private StaffSalesTargetService staffSalesTargetService;

	// テストで使用するスタッフID
	private static final Long STAFF_ID = 1L;

	// テストで使用する固定の対象月
	private static final YearMonth TARGET_MONTH = YearMonth.of(2026, 12);

	// DBに保存される対象月の月初日
	private static final LocalDate TARGET_DATE = TARGET_MONTH.atDay(1);

	@Test
	@DisplayName("個人売上目標を正常に新規登録できる")
	void register_success() {

		// 対象スタッフの個人目標が未登録の状態を再現する
		when(staffSalesTargetRepository
				.findByStaffIdAndTargetMonth(STAFF_ID, TARGET_DATE))
						.thenReturn(Optional.empty());

		staffSalesTargetService.register(
				STAFF_ID, TARGET_MONTH, 500000L);

		// Repositoryに渡された個人目標を取得する
		ArgumentCaptor<StaffSalesTarget> captor = ArgumentCaptor.forClass(StaffSalesTarget.class);

		verify(staffSalesTargetRepository).save(captor.capture());

		StaffSalesTarget target = captor.getValue();

		// スタッフID・対象月・目標金額を検証する
		assertEquals(STAFF_ID, target.getStaffId());
		assertEquals(TARGET_DATE, target.getTargetMonth());
		assertEquals(500000L, target.getTargetAmount());
	}

	@Test
	@DisplayName("同じスタッフが同じ月の目標を重複登録できない")
	void register_duplicate() {

		StaffSalesTarget existingTarget = createTarget(STAFF_ID, TARGET_DATE, 500000L);

		when(staffSalesTargetRepository
				.findByStaffIdAndTargetMonth(STAFF_ID, TARGET_DATE))
						.thenReturn(Optional.of(existingTarget));

		// 重複登録時に例外が発生することを検証する
		BusinessRuleException exception = assertThrows(
				BusinessRuleException.class,
				() -> staffSalesTargetService.register(
						STAFF_ID, TARGET_MONTH, 800000L));

		assertEquals(
				"この月の目標は既に登録されています",
				exception.getMessage());

		verify(staffSalesTargetRepository, never())
				.save(any(StaffSalesTarget.class));
	}

	@Test
	@DisplayName("別のスタッフは同じ月の目標を登録できる")
	void register_differentStaff() {

		Long otherStaffId = 2L;

		// スタッフごとに目標の登録状態を設定する
		when(staffSalesTargetRepository
				.findByStaffIdAndTargetMonth(STAFF_ID, TARGET_DATE))
						.thenReturn(Optional.of(
								createTarget(STAFF_ID, TARGET_DATE, 500000L)));

		when(staffSalesTargetRepository
				.findByStaffIdAndTargetMonth(otherStaffId, TARGET_DATE))
						.thenReturn(Optional.empty());

		// 登録済みのスタッフは重複登録できないことを検証する
		assertThrows(
				BusinessRuleException.class,
				() -> staffSalesTargetService.register(
						STAFF_ID, TARGET_MONTH, 800000L));

		// 未登録の別スタッフは同じ月でも登録できることを検証する
		assertDoesNotThrow(
				() -> staffSalesTargetService.register(
						otherStaffId, TARGET_MONTH, 800000L));

		ArgumentCaptor<StaffSalesTarget> captor = ArgumentCaptor.forClass(StaffSalesTarget.class);

		verify(staffSalesTargetRepository).save(captor.capture());

		StaffSalesTarget target = captor.getValue();

		assertEquals(otherStaffId, target.getStaffId());
		assertEquals(TARGET_DATE, target.getTargetMonth());
		assertEquals(800000L, target.getTargetAmount());
	}

	@Test
	@DisplayName("目標金額が1円の場合は登録できる")
	void register_amountBoundary() {

		when(staffSalesTargetRepository
				.findByStaffIdAndTargetMonth(STAFF_ID, TARGET_DATE))
						.thenReturn(Optional.empty());

		// 目標金額の最小値で登録できることを検証する
		assertDoesNotThrow(
				() -> staffSalesTargetService.register(
						STAFF_ID, TARGET_MONTH, 1L));

		ArgumentCaptor<StaffSalesTarget> captor = ArgumentCaptor.forClass(StaffSalesTarget.class);

		verify(staffSalesTargetRepository).save(captor.capture());

		assertEquals(1L, captor.getValue().getTargetAmount());
	}

	@Test
	@DisplayName("目標金額が未入力または0円以下の場合は登録できない")
	void register_invalidAmount() {

		// 未入力・0円・負数の目標金額を検証する
		assertThrows(
				BusinessRuleException.class,
				() -> staffSalesTargetService.register(
						STAFF_ID, TARGET_MONTH, null));

		BusinessRuleException exception = assertThrows(
				BusinessRuleException.class,
				() -> staffSalesTargetService.register(
						STAFF_ID, TARGET_MONTH, 0L));

		assertThrows(
				BusinessRuleException.class,
				() -> staffSalesTargetService.register(
						STAFF_ID, TARGET_MONTH, -1L));

		assertEquals(
				"目標金額は1円以上を指定してください",
				exception.getMessage());

		// 不正な入力時にDB操作が行われないことを検証する
		verifyNoInteractions(staffSalesTargetRepository);
	}

	@Test
	@DisplayName("登録済みの個人売上目標を正常に更新できる")
	void update_success() {

		StaffSalesTarget existingTarget = createTarget(STAFF_ID, TARGET_DATE, 500000L);

		when(staffSalesTargetRepository
				.findByStaffIdAndTargetMonth(STAFF_ID, TARGET_DATE))
						.thenReturn(Optional.of(existingTarget));

		staffSalesTargetService.update(
				STAFF_ID, TARGET_MONTH, 800000L);

		// スタッフIDと対象月を維持したまま金額が更新されることを検証する
		assertEquals(STAFF_ID, existingTarget.getStaffId());
		assertEquals(TARGET_DATE, existingTarget.getTargetMonth());
		assertEquals(800000L, existingTarget.getTargetAmount());

		verify(staffSalesTargetRepository).save(existingTarget);
	}

	@Test
	@DisplayName("不正な目標金額では個人売上目標を更新できない")
	void update_invalidAmount() {

		assertThrows(
				BusinessRuleException.class,
				() -> staffSalesTargetService.update(
						STAFF_ID, TARGET_MONTH, null));

		BusinessRuleException exception = assertThrows(
				BusinessRuleException.class,
				() -> staffSalesTargetService.update(
						STAFF_ID, TARGET_MONTH, 0L));

		assertThrows(
				BusinessRuleException.class,
				() -> staffSalesTargetService.update(
						STAFF_ID, TARGET_MONTH, -1L));

		assertEquals(
				"目標金額は1円以上を指定してください",
				exception.getMessage());

		verifyNoInteractions(staffSalesTargetRepository);
	}

	@Test
	@DisplayName("存在しない個人売上目標は更新できない")
	void update_notFound() {

		when(staffSalesTargetRepository
				.findByStaffIdAndTargetMonth(STAFF_ID, TARGET_DATE))
						.thenReturn(Optional.empty());

		ResourceNotFoundException exception = assertThrows(
				ResourceNotFoundException.class,
				() -> staffSalesTargetService.update(
						STAFF_ID, TARGET_MONTH, 800000L));

		assertEquals(
				"指定された月の目標が存在しません",
				exception.getMessage());

		verify(staffSalesTargetRepository, never())
				.save(any(StaffSalesTarget.class));
	}

	@Test
	@DisplayName("指定した月の個人売上目標を取得できる")
	void getTarget_success() {

		StaffSalesTarget existingTarget = createTarget(STAFF_ID, TARGET_DATE, 500000L);

		when(staffSalesTargetRepository
				.findByStaffIdAndTargetMonth(STAFF_ID, TARGET_DATE))
						.thenReturn(Optional.of(existingTarget));

		Optional<StaffSalesTarget> result = staffSalesTargetService.getTarget(
				STAFF_ID, TARGET_MONTH);

		// 指定したスタッフの個人目標が取得できることを検証する
		assertTrue(result.isPresent());
		assertSame(existingTarget, result.orElseThrow());

		verify(staffSalesTargetRepository)
				.findByStaffIdAndTargetMonth(STAFF_ID, TARGET_DATE);
	}

	@Test
	@DisplayName("目標が未設定の場合は空のOptionalが返される")
	void getTarget_empty() {

		when(staffSalesTargetRepository
				.findByStaffIdAndTargetMonth(STAFF_ID, TARGET_DATE))
						.thenReturn(Optional.empty());

		Optional<StaffSalesTarget> result = staffSalesTargetService.getTarget(
				STAFF_ID, TARGET_MONTH);

		// 目標が未設定の場合に例外ではなく空が返されることを検証する
		assertTrue(result.isEmpty());
	}

	@Test
	@DisplayName("指定した月の個人売上目標を削除できる")
	void delete_success() {

		StaffSalesTarget existingTarget = createTarget(STAFF_ID, TARGET_DATE, 500000L);

		when(staffSalesTargetRepository
				.findByStaffIdAndTargetMonth(STAFF_ID, TARGET_DATE))
						.thenReturn(Optional.of(existingTarget));

		staffSalesTargetService.delete(STAFF_ID, TARGET_MONTH);

		// 指定された個人目標が削除されることを検証する
		verify(staffSalesTargetRepository).delete(existingTarget);
	}

	@Test
	@DisplayName("存在しない個人売上目標は削除できない")
	void delete_notFound() {

		when(staffSalesTargetRepository
				.findByStaffIdAndTargetMonth(STAFF_ID, TARGET_DATE))
						.thenReturn(Optional.empty());

		ResourceNotFoundException exception = assertThrows(
				ResourceNotFoundException.class,
				() -> staffSalesTargetService.delete(
						STAFF_ID, TARGET_MONTH));

		assertEquals(
				"指定された月の目標が存在しません",
				exception.getMessage());

		// 存在しない個人目標の削除処理が行われないことを検証する
		verify(staffSalesTargetRepository, never())
				.delete(any(StaffSalesTarget.class));

		verify(staffSalesTargetRepository, never())
				.deleteById(anyLong());
	}

	@Test
	@DisplayName("指定したスタッフの目標一覧を取得できる")
	void getTargets_success() {

		// 対象月の降順に並んだ個人目標を作成する
		StaffSalesTarget decemberTarget = createTarget(STAFF_ID, TARGET_DATE, 800000L);

		StaffSalesTarget novemberTarget = createTarget(
				STAFF_ID, TARGET_DATE.minusMonths(1), 500000L);

		List<StaffSalesTarget> targets = List.of(decemberTarget, novemberTarget);

		when(staffSalesTargetRepository
				.findAllByStaffIdOrderByTargetMonthDesc(STAFF_ID))
						.thenReturn(targets);

		List<StaffSalesTarget> result = staffSalesTargetService.getTargets(STAFF_ID);

		// Repositoryから取得した個人目標一覧を検証する
		assertEquals(2, result.size());
		assertEquals(decemberTarget, result.get(0));
		assertEquals(novemberTarget, result.get(1));

		verify(staffSalesTargetRepository)
				.findAllByStaffIdOrderByTargetMonthDesc(STAFF_ID);
	}

	// テスト用の個人売上目標Entityを作成する
	private StaffSalesTarget createTarget(
			Long staffId, LocalDate targetMonth, Long targetAmount) {

		StaffSalesTarget target = new StaffSalesTarget();
		target.setStaffId(staffId);
		target.setTargetMonth(targetMonth);
		target.setTargetAmount(targetAmount);

		return target;
	}
}