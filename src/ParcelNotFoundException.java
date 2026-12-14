/**
 * 自定义异常：包裹不存在
 * 知识点4：异常处理 —— 取件码输错时抛出这个异常，由菜单处 try-catch 捕获并提示。
 */
public class ParcelNotFoundException extends Exception {
    public ParcelNotFoundException(String message) {
        super(message);
    }
}
