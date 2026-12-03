package store_management.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import store_management.dto.SalesTargetForm;
import store_management.entity.SalesTarget;
import store_management.exception.BusinessRuleException;
import store_management.exception.ResourceNotFoundException;
import store_management.repository.SalesTargetRepository;

// 売上目標の管理処理を検証する単体テスト
@ExtendWith(MockitoExtension.class)
class SalesTargetServiceTest {

	// 売上目標のDB操作を代替するモックRepository
	@Mock
	private SalesTargetRepository salesTargetRepository;

	// テスト対象のService
	@InjectMocks
	private SalesTargetService salesTargetService;

	// テストで使用する固定の対象月
	private static final YearMonth TARGET_MONTH = YearMonth.of(2026, 12);

	// DBに保存される対象月の月初日
	private static final LocalDate TARGET_DATE = TARGET_MONTH.atDay(1);

	@Test
	@DisplayName("売上目標を正常に新規登録できる")
	void registerSalesTarget_success() {

		// 対象月の売上目標が存在しない状態を再現する
		when(salesTargetRepository.findByTargetMonth(TARGET_DATE))
				.thenReturn(Optional.empty());

		SalesTargetForm form = createForm(1000000L);

		// 売上目標の登録処理を実行する
		salesTargetService.registerSalesTarget(form);

		// Repositoryに渡された売上目標を取得する
		ArgumentCaptor<SalesTarget> captor = ArgumentCaptor.forClass(SalesTarget.class);

		verify(salesTargetRepository).save(captor.capture());

		SalesTarget savedTarget = captor.getValue();

		// 対象月が月初日に変換され、目標金額が保存されることを検証する
		assertEquals(TARGET_DATE, savedTarget.getTargetMonth());
		assertEquals(1000000L, savedTarget.getTargetAmount());
	}

	@Test
	@DisplayName("同じ月の売上目標を重複登録できない")
	void registerSalesTarget_duplicate() {

		SalesTarget existingTarget = createTarget(1000000L);

		// 対象月の売上目標が登録済みの状態を再現する
		when(salesTargetRepository.findByTargetMonth(TARGET_DATE))
				.thenReturn(Optional.of(existingTarget));

		SalesTargetForm form = createForm(1500000L);

		// 重複登録時に業務ルール違反の例外が発生することを検証する
		BusinessRuleException exception = assertThrows(
				BusinessRuleException.class,
				() -> salesTargetService.registerSalesTarget(form));

		assertEquals(
				"この月の目標は既に登録されています",
				exception.getMessage());

		// 重複した売上目標が保存されていないことを検証する
		verify(salesTargetRepository, never())
				.save(any(SalesTarget.class));
	}

	@Test
	@DisplayName("登録済みの売上目標を正常に更新できる")
	void updateSalesTarget_success() {

		SalesTarget existingTarget = createTarget(1000000L);

		when(salesTargetRepository.findByTargetMonth(TARGET_DATE))
				.thenReturn(Optional.of(existingTarget));

		SalesTargetForm form = createForm(1500000L);

		// 売上目標の更新処理を実行する
		salesTargetService.updateSalesTarget(form);

		// 対象月を維持したまま目標金額が更新されることを検証する
		assertEquals(TARGET_DATE, existingTarget.getTargetMonth());
		assertEquals(1500000L, existingTarget.getTargetAmount());

		verify(salesTargetRepository).save(existingTarget);
	}

	@Test
	@DisplayName("存在しない売上目標は更新できない")
	void updateSalesTarget_notFound() {

		when(salesTargetRepository.findByTargetMonth(TARGET_DATE))
				.thenReturn(Optional.empty());

		SalesTargetForm form = createForm(1500000L);

		ResourceNotFoundException exception = assertThrows(
				ResourceNotFoundException.class,
				() -> salesTargetService.updateSalesTarget(form));

		assertEquals(
				"指定された月は存在しません",
				exception.getMessage());

		// 存在しない売上目標が保存されていないことを検証する
		verify(salesTargetRepository, never())
				.save(any(SalesTarget.class));
	}

	@Test
	@DisplayName("指定した月の売上目標を取得できる")
	void getSalesTarget_success() {

		SalesTarget existingTarget = createTarget(1000000L);

		when(salesTargetRepository.findByTargetMonth(TARGET_DATE))
				.thenReturn(Optional.of(existingTarget));

		SalesTarget result = salesTargetService.getSalesTarget(TARGET_MONTH);

		// Repositoryから取得したEntityが返されることを検証する
		assertSame(existingTarget, result);

		verify(salesTargetRepository)
				.findByTargetMonth(TARGET_DATE);
	}

	@Test
	@DisplayName("売上目標をフォーム用DTOに正しく変換できる")
	void getSalesTargetForm_success() {

		SalesTarget existingTarget = createTarget(1000000L);

		when(salesTargetRepository.findByTargetMonth(TARGET_DATE))
				.thenReturn(Optional.of(existingTarget));

		SalesTargetForm form = salesTargetService.getSalesTargetForm(TARGET_MONTH);

		// Entityの値がフォーム用DTOに正しく変換されることを検証する
		assertEquals(TARGET_MONTH, form.getTargetMonth());
		assertEquals(1000000L, form.getTargetAmount());
	}

	@Test
	@DisplayName("指定した月の売上目標を削除できる")
	void deleteSalesTarget_success() {

		SalesTarget existingTarget = createTarget(1000000L);

		when(salesTargetRepository.findByTargetMonth(TARGET_DATE))
				.thenReturn(Optional.of(existingTarget));

		// 売上目標の削除処理を実行する
		salesTargetService.deleteSalesTarget(TARGET_MONTH);

		// 指定された売上目標が削除されることを検証する
		verify(salesTargetRepository).delete(existingTarget);
	}

	@Test
	@DisplayName("存在しない売上目標は削除できない")
	void deleteSalesTarget_notFound() {

		when(salesTargetRepository.findByTargetMonth(TARGET_DATE))
				.thenReturn(Optional.empty());

		ResourceNotFoundException exception = assertThrows(
				ResourceNotFoundException.class,
				() -> salesTargetService.deleteSalesTarget(TARGET_MONTH));

		assertEquals(
				"指定された月は存在しません",
				exception.getMessage());

		// 削除処理が行われていないことを検証する
		verify(salesTargetRepository, never())
				.delete(any(SalesTarget.class));

		verify(salesTargetRepository, never())
				.deleteById(anyLong());
	}

	// テスト用の売上目標フォームを作成する
	private SalesTargetForm createForm(Long targetAmount) {

		SalesTargetForm form = new SalesTargetForm();
		form.setTargetMonth(TARGET_MONTH);
		form.setTargetAmount(targetAmount);

		return form;
	}

	// テスト用の売上目標Entityを作成する
	private SalesTarget createTarget(Long targetAmount) {

		SalesTarget target = new SalesTarget();
		target.setId(1L);
		target.setTargetMonth(TARGET_DATE);
		target.setTargetAmount(targetAmount);

		return target;
	}
}