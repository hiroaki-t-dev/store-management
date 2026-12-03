
package store_management.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import store_management.dto.StaffForm;
import store_management.entity.Staff;
import store_management.exception.BusinessRuleException;
import store_management.exception.ResourceNotFoundException;
import store_management.repository.StaffRepository;

// スタッフ情報の取得・登録・更新・退職処理を担当するService
@Service
public class StaffService {

	// スタッフ情報を操作するRepository
	private final StaffRepository staffRepository;

	// 必要なRepositoryを受け取るコンストラクタ
	public StaffService(StaffRepository staffRepository) {
		this.staffRepository = staffRepository;
	}

	// 全スタッフを取得する
	public List<Staff> getAllStaff() {
		return staffRepository.findAll();
	}

	// 在籍中のスタッフだけを取得する
	public List<Staff> getActiveStaff() {
		return staffRepository.findByStatus("ACTIVE");
	}

	// 指定されたIDのスタッフを取得する
	public Staff getStaff(Long id) {
		return staffRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("指定されたスタッフは存在しません"));
	}

	// 入社日が指定可能な範囲内であることを検証する
	private void validateHireDate(LocalDate hireDate) {
		if (hireDate.isAfter(LocalDate.now().plusMonths(1))) {
			throw new BusinessRuleException(
					"入社日は1か月先までの日付を指定できます");
		}
	}

	// 入力されたスタッフ情報を新規登録する
	public void registerStaff(StaffForm staffForm) {
		validateHireDate(staffForm.getHireDate());

		// 新しいスタッフEntityを生成
		Staff staff = new Staff();
		staff.setName(staffForm.getName());
		staff.setHireDate(staffForm.getHireDate());

		// 新規登録時は在籍中として登録する
		staff.setStatus("ACTIVE");

		// スタッフ情報をデータベースに保存する
		staffRepository.save(staff);
	}

	// 登録済みスタッフの情報を更新する
	public void updateStaff(StaffForm staffForm) {
		validateHireDate(staffForm.getHireDate());

		// 更新対象のスタッフを取得する
		Staff staff = getStaff(staffForm.getId());

		// 名前と入社日を更新する
		staff.setName(staffForm.getName());
		staff.setHireDate(staffForm.getHireDate());

		// 更新したスタッフ情報を保存する
		staffRepository.save(staff);
	}

	// スタッフを削除せず、退職済みの状態に変更する
	public void retireStaff(Long id) {
		Staff staff = getStaff(id);
		staff.setStatus("INACTIVE");
		staffRepository.save(staff);
	}

	// 退職済みスタッフを在籍中に戻す
	public void activateStaff(Long id) {
		Staff staff = getStaff(id);
		staff.setStatus("ACTIVE");
		staffRepository.save(staff);
	}
}
