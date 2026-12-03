package store_management.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import store_management.dto.StaffForm;
import store_management.entity.Staff;
import store_management.exception.BusinessRuleException;
import store_management.exception.ResourceNotFoundException;
import store_management.repository.StaffRepository;

// スタッフ情報の管理処理を検証する単体テスト
@ExtendWith(MockitoExtension.class)
class StaffServiceTest {

	// DB操作を代替するモックRepository
	@Mock
	private StaffRepository staffRepository;

	// テスト対象のService
	@InjectMocks
	private StaffService staffService;

	@Test
	@DisplayName("スタッフを在籍中の状態で新規登録できる")
	void registerStaff_success() {

		// 登録用の入力データを作成する
		StaffForm form = new StaffForm();
		form.setName("テストスタッフ");
		form.setHireDate(LocalDate.now());

		// スタッフの登録処理を実行する
		staffService.registerStaff(form);

		// Repositoryに渡されたスタッフ情報を取得する
		ArgumentCaptor<Staff> captor = ArgumentCaptor.forClass(Staff.class);

		verify(staffRepository).save(captor.capture());

		Staff savedStaff = captor.getValue();

		// 登録内容が正しく設定されていることを検証する
		assertEquals(form.getName(), savedStaff.getName());
		assertEquals(form.getHireDate(), savedStaff.getHireDate());
		assertEquals("ACTIVE", savedStaff.getStatus());
	}

	@Test
	@DisplayName("入社日が1か月先の場合は登録できる")
	void registerStaff_boundaryDate() {

		StaffForm form = new StaffForm();
		form.setName("テストスタッフ");
		form.setHireDate(LocalDate.now().plusMonths(1));

		// 登録可能な境界値で例外が発生しないことを検証する
		assertDoesNotThrow(() -> staffService.registerStaff(form));

		verify(staffRepository).save(any(Staff.class));
	}

	@Test
	@DisplayName("入社日が1か月先を超える場合は登録できない")
	void registerStaff_invalidHireDate() {

		StaffForm form = new StaffForm();
		form.setName("テストスタッフ");
		form.setHireDate(
				LocalDate.now().plusMonths(1).plusDays(1));

		// 業務ルール違反の例外が発生することを検証する
		BusinessRuleException exception = assertThrows(
				BusinessRuleException.class,
				() -> staffService.registerStaff(form));

		assertEquals(
				"入社日は1か月先までの日付を指定できます",
				exception.getMessage());

		// 不正なデータが保存されていないことを検証する
		verify(staffRepository, never()).save(any(Staff.class));
	}

	@Test
	@DisplayName("存在しないスタッフを取得すると例外が発生する")
	void getStaff_notFound() {

		// 指定されたスタッフが存在しない状態を再現する
		when(staffRepository.findById(1L))
				.thenReturn(Optional.empty());

		ResourceNotFoundException exception = assertThrows(
				ResourceNotFoundException.class,
				() -> staffService.getStaff(1L));

		assertEquals(
				"指定されたスタッフは存在しません",
				exception.getMessage());
	}

	@Test
	@DisplayName("スタッフ情報を正常に更新できる")
	void updateStaff_success() {

		// 更新前のスタッフ情報を作成する
		Staff staff = new Staff();
		staff.setId(1L);
		staff.setName("変更前");
		staff.setHireDate(LocalDate.now().minusYears(1));
		staff.setStatus("ACTIVE");

		when(staffRepository.findById(1L))
				.thenReturn(Optional.of(staff));

		// 更新用の入力データを作成する
		StaffForm form = new StaffForm();
		form.setId(1L);
		form.setName("変更後");
		form.setHireDate(LocalDate.now());

		staffService.updateStaff(form);

		// 更新内容と既存ステータスを検証する
		assertEquals(form.getName(), staff.getName());
		assertEquals(form.getHireDate(), staff.getHireDate());
		assertEquals("ACTIVE", staff.getStatus());

		verify(staffRepository).save(staff);
	}

	@Test
	@DisplayName("退職処理でステータスがINACTIVEになる")
	void retireStaff_success() {

		Staff staff = new Staff();
		staff.setId(1L);
		staff.setStatus("ACTIVE");

		when(staffRepository.findById(1L))
				.thenReturn(Optional.of(staff));

		staffService.retireStaff(1L);

		// 削除ではなくステータス変更が行われることを検証する
		assertEquals("INACTIVE", staff.getStatus());

		verify(staffRepository).save(staff);
		verify(staffRepository, never()).delete(any(Staff.class));
		verify(staffRepository, never()).deleteById(anyLong());
	}

	@Test
	@DisplayName("復帰処理でステータスがACTIVEになる")
	void activateStaff_success() {

		Staff staff = new Staff();
		staff.setId(1L);
		staff.setStatus("INACTIVE");

		when(staffRepository.findById(1L))
				.thenReturn(Optional.of(staff));

		staffService.activateStaff(1L);

		// 在籍中の状態に戻ることを検証する
		assertEquals("ACTIVE", staff.getStatus());

		verify(staffRepository).save(staff);
	}
}