
package store_management.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import store_management.dto.MonthlySalesSummary;
import store_management.dto.SalesListItem;
import store_management.dto.StaffMonthlySalesSummary;
import store_management.dto.StaffSalesSummary;
import store_management.entity.Sales;

// 売上データの検索・集計を行うRepository
public interface SalesRepository extends JpaRepository<Sales, Long> {

	// 売上データを売上日時の降順で全件取得する
	List<Sales> findAllByOrderBySaleDateDesc();

	// スタッフごとの全期間の売上合計を集計し、売上金額の降順で取得する
	@Query(value = "SELECT\n"
			+ "    st.id AS staffId,\n"
			+ "    st.name AS staffName,\n"
			+ "    SUM(s.amount) AS totalAmount\n"
			+ "FROM staff st\n"
			+ "INNER JOIN sales s ON st.id = s.staff_id\n"
			+ "GROUP BY st.id, st.name\n"
			+ "ORDER BY SUM(s.amount) DESC", nativeQuery = true)
	List<StaffSalesSummary> findStaffSalesSummary();

	// 指定期間内のスタッフ別売上合計を集計し、売上金額の降順で取得する
	@Query(value = """
			SELECT
			    st.id AS staffId,
			    st.name AS staffName,
			    SUM(s.amount) AS totalAmount
			FROM staff st
			INNER JOIN sales s ON st.id = s.staff_id
			WHERE s.sale_date >= :startDate
			AND s.sale_date < :endDate
			GROUP BY st.id, st.name
			ORDER BY SUM(s.amount) DESC
			""", nativeQuery = true)
	List<StaffSalesSummary> findStaffSalesSummaryByPeriod(
			@Param("startDate") LocalDateTime startDate,
			@Param("endDate") LocalDateTime endDate);

	// 月ごとの売上合計と目標金額、達成率を集計する
	@Query(value = "SELECT\n"
			+ "    DATE_FORMAT(st.target_month, '%Y-%m') AS salesMonth,\n"
			+ "    COALESCE(ms.totalAmount, 0) AS totalAmount,\n"
			+ "    st.target_amount AS targetAmount,\n"
			+ "    ROUND(COALESCE(ms.totalAmount, 0) / NULLIF(st.target_amount, 0) * 100, 2) AS achievementRate\n"
			+ "FROM sales_targets st\n"
			+ "LEFT JOIN (\n"
			+ "    SELECT\n"
			+ "        STR_TO_DATE(DATE_FORMAT(sale_date, '%Y-%m-01'), '%Y-%m-%d') AS salesMonth,\n"
			+ "        SUM(amount) AS totalAmount\n"
			+ "    FROM sales\n"
			+ "    GROUP BY STR_TO_DATE(DATE_FORMAT(sale_date, '%Y-%m-01'), '%Y-%m-%d')\n"
			+ ") ms ON st.target_month = ms.salesMonth\n"
			+ "ORDER BY st.target_month DESC", nativeQuery = true)
	List<MonthlySalesSummary> findMonthlySalesSummary();

	// 全売上データの金額を合計して取得する
	// 売上データが存在しない場合は0を返す
	@Query(value = "SELECT COALESCE(SUM(amount), 0) FROM sales", nativeQuery = true)
	Long findTotalSalesAmount();

	// 指定したスタッフの売上データを売上日時の降順で取得する
	List<Sales> findByStaffIdOrderBySaleDateDesc(Long staffId);

	// 指定したスタッフの指定期間内の売上合計を取得する
	// 開始日時以上、終了日時未満の範囲で検索する
	@Query("""
			SELECT COALESCE(SUM(s.amount), 0)
			FROM Sales s
			WHERE s.staffId = :staffId
			AND s.saleDate >= :startDate
			AND s.saleDate < :endDate
			""")
	Long findTotalSalesAmountByStaffIdAndPeriod(
			@Param("staffId") Long staffId,
			@Param("startDate") LocalDateTime startDate,
			@Param("endDate") LocalDateTime endDate);

	// 指定したスタッフの月別売上合計を集計し、新しい月から順に取得する
	@Query(value = """
			SELECT
			    DATE_FORMAT(sale_date, '%Y-%m') AS salesMonth,
			    SUM(amount) AS totalAmount
			FROM sales
			WHERE staff_id = :staffId
			GROUP BY DATE_FORMAT(sale_date, '%Y-%m')
			ORDER BY salesMonth DESC
			""", nativeQuery = true)
	List<StaffMonthlySalesSummary> findMonthlySalesByStaffId(
			@Param("staffId") Long staffId);

	// 指定期間の売上合計を取得する
	@Query("""
			SELECT COALESCE(SUM(s.amount), 0)
			FROM Sales s
			WHERE s.saleDate >= :startDate
			AND s.saleDate < :endDate
			""")
	Long findTotalSalesAmountByPeriod(
			@Param("startDate") LocalDateTime startDate,
			@Param("endDate") LocalDateTime endDate);

	// スタッフ名を含めた全スタッフの売上一覧を取得する
	@Query(value = """
			SELECT
			    s.id AS id,
			    s.staff_id AS staffId,
			    st.name AS staffName,
			    s.sale_date AS saleDate,
			    s.item_name AS itemName,
			    s.amount AS amount
			FROM sales s
			INNER JOIN staff st ON s.staff_id = st.id
			ORDER BY s.sale_date DESC
			""", nativeQuery = true)
	List<SalesListItem> findAllSalesListItems();

	// スタッフ名を含めた指定スタッフ本人の売上一覧を取得する
	@Query(value = """
			SELECT
			    s.id AS id,
			    s.staff_id AS staffId,
			    st.name AS staffName,
			    s.sale_date AS saleDate,
			    s.item_name AS itemName,
			    s.amount AS amount
			FROM sales s
			INNER JOIN staff st ON s.staff_id = st.id
			WHERE s.staff_id = :staffId
			ORDER BY s.sale_date DESC
			""", nativeQuery = true)
	List<SalesListItem> findSalesListItemsByStaffId(
			@Param("staffId") Long staffId);
}
