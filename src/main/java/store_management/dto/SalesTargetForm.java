
package store_management.dto;

import java.time.YearMonth;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import org.springframework.format.annotation.DateTimeFormat;

import lombok.Getter;
import lombok.Setter;

// 目標売上の登録・更新時に入力値を受け取るDTO
@Getter
@Setter
public class SalesTargetForm {

	// 目標月
	@NotNull(message = "目標月を入力してください")
	@DateTimeFormat(pattern = "yyyy-MM")
	private YearMonth targetMonth;

	// 目標売上金額
	@NotNull(message = "目標売上金額を入力してください")
	@Positive(message = "目標売上金額は1円以上を入力してください")
	private Long targetAmount;
}
