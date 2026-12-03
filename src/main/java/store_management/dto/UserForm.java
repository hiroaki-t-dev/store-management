
package store_management.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import lombok.Getter;
import lombok.Setter;

// ユーザーアカウントの登録時に入力値を受け取るDTO
@Getter
@Setter
public class UserForm {

	// ログインID
	@NotBlank(message = "ログインIDを入力してください")
	private String username;

	// ADMINの場合に入力する名前
	private String name;

	// ユーザーの権限区分
	@NotBlank(message = "区分を選択してください")
	@Pattern(regexp = "ADMIN|USER", message = "区分が不正です")
	private String role;

	// USERの場合に紐付けるスタッフID
	private Long staffId;
}
