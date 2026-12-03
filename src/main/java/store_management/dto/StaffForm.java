
package store_management.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

// スタッフの登録・更新時に入力値を受け取るDTO
@Getter
@Setter
public class StaffForm {

	// スタッフID（更新時に使用）
	private Long id;

	// スタッフ名
	@NotBlank(message = "スタッフ名を入力してください")
	@Size(max = 100, message = "スタッフ名は100文字以内で入力してください")
	private String name;

	// 入社日
	@NotNull(message = "入社日を入力してください")
	private LocalDate hireDate;

}
