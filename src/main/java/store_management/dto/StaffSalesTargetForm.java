package store_management.dto;

import java.time.YearMonth;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.Getter;
import lombok.Setter;

// 個人売上目標の登録・更新フォームで使用するDTO
@Getter
@Setter
public class StaffSalesTargetForm {

	// 目標を設定する対象年月
	@NotNull(message = "対象月を入力してください")
	private YearMonth targetMonth;

	// 対象年月に設定する売上目標金額
	@NotNull(message = "目標金額を入力してください")
	@Positive(message = "目標金額は1円以上にしてください")
	private Long targetAmount;
}