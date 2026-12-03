
package store_management.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import store_management.dto.UserListItem;
import store_management.entity.User;

// ユーザー情報のデータベース操作を担当するRepository
public interface UserRepository extends JpaRepository<User, Long> {

	// ログインIDからユーザー情報を取得する
	Optional<User> findByUsername(String username);

	// 指定したユーザー区分のユーザーが存在するか確認する
	boolean existsByRole(String role);

	// ユーザー一覧をスタッフ名と一緒に取得する
	@Query(value = """
			SELECT
				u.id AS userId,
				u.username AS username,
				u.name AS name,
				u.role AS role,
				st.name AS staffName,
				u.created_at AS createdAt
			FROM users u
			LEFT JOIN staff st
				ON u.staff_id = st.id
			ORDER BY u.id ASC
			""", nativeQuery = true)
	List<UserListItem> findUserListItems();

	// 指定したユーザー区分の登録人数を取得する
	long countByRole(String role);
}
