
package store_management.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

// パスワード変更画面の入力値とバリデーションを管理するDTO
@Getter
@Setter
public class PasswordChangeForm {

	// 現在のパスワードは必須入力とする
	@NotBlank(message = "現在のパスワードを入力してください")
	private String currentPassword;

	// 新しいパスワードは必須とし、8文字以上72文字以内にする
	@NotBlank(message = "新しいパスワードを入力してください")
	@Size(min = 8, max = 72, message = "新しいパスワードは8文字以上72文字以内で入力してください")
	@Pattern(regexp = ".*[a-zA-Z].*", message = "英字を1文字以上含めてください")
	@Pattern(regexp = ".*[0-9].*", message = "数字を1文字以上含めてください")
	private String newPassword;

	// 確認用パスワードも必須とし、新しいパスワードと同じ形式にする
	@NotBlank(message = "確認用パスワードを入力してください")
	@Size(min = 8, max = 72, message = "確認用パスワードは8文字以上72文字以内で入力してください")
	@Pattern(regexp = ".*[a-zA-Z].*", message = "英字を1文字以上含めてください")
	@Pattern(regexp = ".*[0-9].*", message = "数字を1文字以上含めてください")
	private String confirmPassword;
}
