
package store_management.service;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import store_management.dto.PasswordChangeForm;
import store_management.entity.User;
import store_management.exception.BusinessRuleException;
import store_management.exception.ResourceNotFoundException;
import store_management.repository.UserRepository;
import store_management.security.CustomUserDetails;

// ログインユーザーのパスワード変更を担当するService
@Service
public class PasswordChangeService {

	// ユーザー情報のDB操作を担当するRepository
	private final UserRepository userRepository;

	// パスワードのハッシュ化と照合を担当するEncoder
	private final PasswordEncoder passwordEncoder;

	// 必要な依存オブジェクトを受け取るコンストラクタ
	public PasswordChangeService(
			UserRepository userRepository,
			PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	// 現在ログインしているユーザー情報を取得する
	@Transactional(readOnly = true)
	public User getUser() {

		// 現在の認証情報を取得する
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		// 認証情報が存在しない場合は処理を中断する
		if (authentication == null
				|| !(authentication.getPrincipal() instanceof CustomUserDetails userDetails)) {
			throw new BusinessRuleException("ログインユーザーの情報を取得できません");
		}

		// ログインユーザー名からDBのユーザー情報を取得する
		return userRepository.findByUsername(userDetails.getUsername())
				.orElseThrow(() -> new ResourceNotFoundException("ユーザーが見つかりません"));
	}

	// 入力された現在のパスワードが正しいか検証する
	public void validateCurrentPassword(String currentPassword) {

		// 現在のユーザー情報を取得する
		User user = getUser();

		// 入力されたパスワードと保存済みハッシュ値を照合する
		if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
			throw new BusinessRuleException("現在のパスワードが違います");
		}
	}

	// 新しいパスワードと確認用パスワードを検証する
	public void validateNewPassword(String newPassword, String confirmPassword) {

		// 新しいパスワードと確認用パスワードが一致するか確認する
		if (!newPassword.equals(confirmPassword)) {
			throw new BusinessRuleException("新しいパスワードと確認用パスワードが一致しません");
		}

		// 現在のユーザー情報を取得する
		User user = getUser();

		// 現在のパスワードと同じものが指定されていないか確認する
		if (passwordEncoder.matches(newPassword, user.getPasswordHash())) {
			throw new BusinessRuleException(
					"新しいパスワードは現在のパスワードと異なるものを指定してください");
		}
	}

	// 新しいパスワードを保存し、認証情報を更新する
	public void changePassword(String newPassword) {

		// 現在のユーザー情報を取得する
		User user = getUser();

		// 新しいパスワードをハッシュ化して保存する
		user.setPasswordHash(passwordEncoder.encode(newPassword));

		// 初回パスワード変更の要求を解除する
		user.setMustChangePassword(false);

		userRepository.save(user);

		// 変更後のユーザー情報で認証情報を再生成する
		CustomUserDetails newUserDetails = new CustomUserDetails(user);

		UsernamePasswordAuthenticationToken newAuthentication = UsernamePasswordAuthenticationToken.authenticated(
				newUserDetails,
				null,
				newUserDetails.getAuthorities());

		// SecurityContextに新しい認証情報を設定する
		SecurityContextHolder.getContext().setAuthentication(newAuthentication);
	}

	// 入力検証からパスワード保存までの一連の処理を実行する
	@Transactional
	public void processPasswordChange(PasswordChangeForm form) {

		// 現在のパスワードが正しいことを確認する
		validateCurrentPassword(form.getCurrentPassword());

		// 新しいパスワードと確認用パスワードを検証する
		validateNewPassword(form.getNewPassword(), form.getConfirmPassword());

		// 検証に成功した場合、新しいパスワードを保存する
		changePassword(form.getNewPassword());
	}
}
