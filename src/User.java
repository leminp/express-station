import java.io.Serializable;

/**
 * 用户实体类
 * 知识点1：封装 —— 属性全部 private，通过 getter/setter 访问。
 * 知识点5：IO流与序列化 —— 实现 Serializable，用户数据可存入 .dat 文件。
 */
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private String username; // 登录账号
    private String password; // 登录密码
    private String phone;    // 手机号，用于匹配自己的包裹
    private String role;     // 角色：admin 或 user

    public User(String username, String password, String phone, String role) {
        this.username = username;
        this.password = password;
        this.phone = phone;
        this.role = role;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
