package store_management.exception;

// 業務ルールに違反した場合に発生させる独自例外
public class BusinessRuleException extends RuntimeException {

	// エラーメッセージを設定する
	public BusinessRuleException(String message) {
		super(message);
	}

}