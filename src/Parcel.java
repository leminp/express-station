import java.io.Serializable;

/**
 * 包裹父类
 * 知识点1：封装 —— 属性私有化，通过 getter/setter 访问。
 * 知识点2：继承与多态 —— 父类提供 calculateFee()，子类重写。
 * 知识点5：IO流与序列化 —— 实现 Serializable，包裹数据可持久化。
 */
public class Parcel implements Serializable {
    private static final long serialVersionUID = 1L;

    private String code;      // 取件码，如 A-01-01
    private String phone;     // 收件人手机号
    private String type;      // 包裹类型文字，用于显示
    private int days;         // 已存放天数
    private boolean pickedUp; // 是否已取件

    public Parcel(String code, String phone, String type) {
        this.code = code;
        this.phone = phone;
        this.type = type;
        this.days = 0;
        this.pickedUp = false;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getDays() {
        return days;
    }

    public void setDays(int days) {
        this.days = days;
    }

    public boolean isPickedUp() {
        return pickedUp;
    }

    public void setPickedUp(boolean pickedUp) {
        this.pickedUp = pickedUp;
    }

    /**
     * 父类默认计费方法，子类会重写它。
     * 结账时统一调用 parcel.calculateFee()，由对象自己决定怎么算钱。
     */
    public int calculateFee() {
        return 0;
    }
}
