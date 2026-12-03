
package store_management.service;

import java.security.SecureRandom;
import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import store_management.dto.PasswordResetResult;
import store_management.dto.UserEditForm;
import store_management.dto.UserForm;
import store_management.dto.UserListItem;
import store_management.dto.UserRegistrationResult;
import store_management.entity.Staff;
import store_management.entity.User;
import store_management.exception.BusinessRuleException;
import store_management.exception.ResourceNotFoundException;
import store_management.repository.StaffRepository;
import store_management.repository.UserRepository;

// ユーザー登録や入力内容の検証を担当するService
@Service
public class UserService {

	// ユーザー情報を操作するRepository
	private final UserRepository userRepository;

	// スタッフ情報を操作するRepository
	private final StaffRepository staffRepository;

	// パスワードのハッシュ化を行うPasswordEncoder
	private final PasswordEncoder passwordEncoder;

	// 推測されにくい初期パスワードを生成する乱数生成器
	private final SecureRandom secureRandom = new SecureRandom();

	// 必要な依存関係を受け取るコンストラクタ
	public UserService(
			UserRepository userRepository,
			StaffRepository staffRepository,
			PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.staffRepository = staffRepository;
		this.passwordEncoder = passwordEncoder;
	}

	// 指定されたログインIDが既に登録されているか確認する
	public boolean existsByUsername(String username) {
		return userRepository.findByUsername(username).isPresent();
	}

	// ユーザー一覧を取得する
	@Transactional(readOnly = true)
	public List<UserListItem> getUserList() {
		return userRepository.findUserListItems();
	}

	// ログインIDが重複していないことを検証する
	public void validateUsername(String username) {
		if (existsByUsername(username)) {
			throw new BusinessRuleException(
					"このログインIDは既に使用されています");
		}
	}

	// 指定されたユーザー区分が許可された値であることを検証する
	public void validateRole(String role) {
		if (!"ADMIN".equals(role) && !"USER".equals(role)) {
			throw new BusinessRuleException("ユーザー区分が不正です");
		}
	}

	// USERの場合にスタッフIDが指定されていることを検証する
	public void validateStaffId(String role, Long staffId) {
		if ("USER".equals(role) && staffId == null) {
			throw new BusinessRuleException(
					"一般ユーザーにはスタッフの紐付けが必要です");
		}
	}

	// 指定されたスタッフが存在し、在籍中であることを検証する
	public void validateStaffExists(Long staffId) {
		Staff staff = staffRepository.findById(staffId)
				.orElseThrow(() -> new ResourceNotFoundException(
						"このスタッフは見つかりません"));

		// 退職済みスタッフへのアカウント発行を禁止する
		if (!"ACTIVE".equals(staff.getStatus())) {
			throw new BusinessRuleException(
					"退職済みスタッフにはユーザーアカウントを発行できません");
		}
	}

	// 英大文字・英小文字・数字を組み合わせた12文字の初期パスワードを生成する
	public String generateInitialPassword() {
		String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

		StringBuilder passwordBuilder = new StringBuilder();

		// SecureRandomで文字をランダムに選択する
		for (int i = 0; i < 12; i++) {
			passwordBuilder.append(
					chars.charAt(secureRandom.nextInt(chars.length())));
		}

		return passwordBuilder.toString();
	}

	// 入力内容を検証し、ユーザー情報を登録して初期パスワードを返す
	@Transactional
	public UserRegistrationResult registerUser(UserForm userForm) {

		// ログインIDの重複を確認する
		validateUsername(userForm.getUsername());

		// ユーザー区分が正しいことを確認する
		validateRole(userForm.getRole());

		// 登録するユーザー情報を生成する
		User user = new User();

		// フォームからログインIDを設定する
		user.setUsername(userForm.getUsername());

		if ("ADMIN".equals(userForm.getRole())) {

			// ADMINは名前の入力を必須にする
			if (userForm.getName() == null
					|| userForm.getName().isBlank()) {
				throw new BusinessRuleException(
						"管理者名を入力してください");
			}

			// ADMINは入力された名前を使用する
			user.setName(userForm.getName());

			// ADMINはスタッフに紐付けない
			user.setStaffId(null);

		} else {

			// USERにはスタッフIDの指定を必須にする
			validateStaffId(userForm.getRole(), userForm.getStaffId());

			// スタッフの存在を確認する
			validateStaffExists(userForm.getStaffId());

			// 紐付け先のスタッフ情報を取得する
			Staff staff = staffRepository.findById(userForm.getStaffId())
					.orElseThrow(() -> new ResourceNotFoundException(
							"このスタッフは見つかりません"));

			// スタッフ名をユーザーの表示名として設定する
			user.setName(staff.getName());

			// スタッフIDを紐付ける
			user.setStaffId(staff.getId());
		}

		// ユーザー区分を設定する
		user.setRole(userForm.getRole());

		// 初期パスワードを生成してハッシュ化する
		String password = generateInitialPassword();
		user.setPasswordHash(passwordEncoder.encode(password));

		// 初回ログイン時にパスワード変更を要求する
		user.setMustChangePassword(true);

		// ユーザー情報をデータベースに保存する
		userRepository.save(user);

		// ログインIDと初期パスワードを登録結果として返す
		return new UserRegistrationResult(user.getUsername(), password);
	}

	// IDを指定してユーザー情報を取得する
	@Transactional(readOnly = true)
	public User getUserById(Long id) {

		return userRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException(
						"このユーザーは見つかりません"));
	}

	// 入力内容を検証し、ユーザー情報を更新する
	@Transactional
	public void updateUser(Long id, UserEditForm userEditForm) {

		// 編集対象のユーザーを取得する
		User user = userRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException(
						"このユーザーは見つかりません"));

		// ユーザー区分が正しいことを確認する
		validateRole(userEditForm.getRole());

		// 最後のADMINがいなくなることを防ぐ
		if ("ADMIN".equals(user.getRole())
				&& "USER".equals(userEditForm.getRole())
				&& userRepository.countByRole("ADMIN") <= 1) {

			throw new BusinessRuleException(
					"最後の管理者アカウントは一般ユーザーに変更できません");
		}

		if ("ADMIN".equals(userEditForm.getRole())) {

			// ADMINは名前の入力を必須にする
			if (userEditForm.getName() == null
					|| userEditForm.getName().isBlank()) {
				throw new BusinessRuleException(
						"管理者名を入力してください");
			}

			// ADMINの名前を更新する
			user.setName(userEditForm.getName());

			// ADMINはスタッフに紐付けない
			user.setStaffId(null);

		} else {

			// USERにはスタッフIDの指定を必須にする
			validateStaffId(
					userEditForm.getRole(),
					userEditForm.getStaffId());

			// スタッフ情報を取得する
			Staff staff = staffRepository.findById(userEditForm.getStaffId())
					.orElseThrow(() -> new ResourceNotFoundException(
							"このスタッフは見つかりません"));

			// 退職済みスタッフへの紐付けを禁止する
			if (!"ACTIVE".equals(staff.getStatus())) {
				throw new BusinessRuleException(
						"退職済みスタッフには紐付けできません");
			}

			// スタッフ名をユーザーの表示名に設定する
			user.setName(staff.getName());

			// スタッフIDを設定する
			user.setStaffId(staff.getId());
		}

		// ユーザー区分を更新する
		user.setRole(userEditForm.getRole());

		// ユーザー情報を保存する
		userRepository.save(user);
	}

	// 指定されたユーザーのパスワードを再発行する
	@Transactional
	public PasswordResetResult resetPassword(Long id) {

		// 再発行対象のユーザーを取得する
		User user = userRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException(
						"このユーザーは見つかりません"));

		// 新しい初期パスワードを生成する
		String initialPassword = generateInitialPassword();

		// 初期パスワードをハッシュ化して保存する
		user.setPasswordHash(passwordEncoder.encode(initialPassword));

		// 次回ログイン時にパスワード変更を要求する
		user.setMustChangePassword(true);

		// ユーザー情報を保存する
		userRepository.save(user);

		// ログインIDと初期パスワードを再発行結果として返す
		return new PasswordResetResult(
				user.getUsername(),
				initialPassword);
	}
}
