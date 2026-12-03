package store_management.exception;

// 指定されたデータが見つからない場合に発生させる独自例外
public class ResourceNotFoundException extends RuntimeException {

	// エラーメッセージを設定する
	public ResourceNotFoundException(String message) {
		super(message);
	}

}