import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * 智能快递驿站管理系统（控制台版）
 *
 * 本程序只使用课程要求的 5 个知识点：
 * 1. 封装：User、Parcel 等实体类属性 private，通过 getter/setter 访问。
 * 2. 继承与多态：Parcel 父类定义 calculateFee()，NormalParcel / ColdChainParcel 重写；
 *              结账时统一调用 parcel.calculateFee()。
 * 3. 集合框架：ArrayList 存用户和包裹；Comparator 用于包裹排序。
 * 4. 异常处理：InputMismatchException、FileNotFoundException、自定义 ParcelNotFoundException。
 * 5. IO流与序列化：ObjectInputStream / ObjectOutputStream 读写 express.dat。
 */
public class Main {

    private static final String DATA_FILE = "express.dat";

    // 知识点3：集合框架 —— 用 ArrayList 保存所有用户和包裹
    private static ArrayList<User> users = new ArrayList<User>();
    private static ArrayList<Parcel> parcels = new ArrayList<Parcel>();

    private static Scanner sc = new Scanner(System.in);
    private static User currentUser = null;

    public static void main(String[] args) {
        loadData();

        while (true) {
            showMainMenu();
            int choice = readInt();

            if (choice == 1) {
                login();
            } else if (choice == 2) {
                register();
            } else if (choice == 0) {
                saveData();
                System.out.println("程序已退出，数据已保存。再见！");
                break;
            } else {
                System.out.println("无效选择，请重新输入。");
            }
        }

        sc.close();
    }

    /** 显示主菜单 */
    private static void showMainMenu() {
        System.out.println();
        System.out.println("===== 智能快递驿站管理系统 =====");
        System.out.println("1. 登录");
        System.out.println("2. 注册普通用户");
        System.out.println("0. 退出并保存");
        System.out.print("请选择：");
    }

    /** 显示管理员菜单 */
    private static void showAdminMenu() {
        System.out.println();
        System.out.println("===== 管理员菜单 =====");
        System.out.println("1. 快递入库");
        System.out.println("2. 查看所有未取包裹（排序）");
        System.out.println("3. 一键过 1 天");
        System.out.println("0. 返回上一级");
        System.out.print("请选择：");
    }

    /** 显示普通用户菜单 */
    private static void showUserMenu() {
        System.out.println();
        System.out.println("===== 用户菜单 =====");
        System.out.println("1. 查询我的包裹");
        System.out.println("2. 凭码取件");
        System.out.println("0. 返回上一级");
        System.out.print("请选择：");
    }

    /**
     * 读取整数菜单选项
     * 知识点4：异常处理 —— 用户输入字母时捕获 InputMismatchException，防止程序崩溃。
     */
    private static int readInt() {
        while (true) {
            try {
                int value = sc.nextInt();
                sc.nextLine(); // 吃掉换行符，避免影响后面的 nextLine()
                return value;
            } catch (InputMismatchException e) {
                System.out.println("输入有误，请输入数字！");
                sc.nextLine(); // 清掉错误输入
            }
        }
    }

    /** 注册普通用户 */
    private static void register() {
        System.out.print("请输入新账号：");
        String username = sc.nextLine();

        for (User u : users) {
            if (u.getUsername().equals(username)) {
                System.out.println("该账号已存在，请换一个。");
                return;
            }
        }

        System.out.print("请输入密码：");
        String password = sc.nextLine();
        System.out.print("请输入手机号：");
        String phone = sc.nextLine();

        users.add(new User(username, password, phone, "user"));
        System.out.println("注册成功，请登录。");
    }

    /** 登录，并根据角色进入不同菜单 */
    private static void login() {
        System.out.print("请输入账号：");
        String username = sc.nextLine();
        System.out.print("请输入密码：");
        String password = sc.nextLine();

        for (User u : users) {
            if (u.getUsername().equals(username) && u.getPassword().equals(password)) {
                currentUser = u;
                System.out.println("登录成功，欢迎 " + username + "！");

                if ("admin".equals(u.getRole())) {
                    adminMenu();
                } else {
                    userMenu();
                }
                return;
            }
        }

        System.out.println("账号或密码错误。");
    }

    /** 管理员菜单循环 */
    private static void adminMenu() {
        while (true) {
            showAdminMenu();
            int choice = readInt();

            if (choice == 1) {
                addParcel();
            } else if (choice == 2) {
                viewAllParcels();
            } else if (choice == 3) {
                advanceOneDay();
            } else if (choice == 0) {
                currentUser = null;
                return;
            } else {
                System.out.println("无效选择，请重新输入。");
            }
        }
    }

    /** 普通用户菜单循环 */
    private static void userMenu() {
        while (true) {
            showUserMenu();
            int choice = readInt();

            if (choice == 1) {
                viewMyParcels();
            } else if (choice == 2) {
                // 知识点4：捕获自定义的“包裹不存在”异常
                try {
                    pickupParcel();
                } catch (ParcelNotFoundException e) {
                    System.out.println("取件失败：" + e.getMessage());
                }
            } else if (choice == 0) {
                currentUser = null;
                return;
            } else {
                System.out.println("无效选择，请重新输入。");
            }
        }
    }

    /** 快递入库：选择类型后创建对应子类对象 */
    private static void addParcel() {
        System.out.print("请输入收件人手机号：");
        String phone = sc.nextLine();

        System.out.println("请选择包裹类型：");
        System.out.println("1. 普通件（免费 3 天，超期 1 元/天）");
        System.out.println("2. 冷链件（免费 1 天，超期 2 元/天）");
        System.out.print("请选择：");
        int type = readInt();

        Parcel parcel;
        if (type == 2) {
            parcel = new ColdChainParcel(generateCode("B"), phone);
        } else {
            parcel = new NormalParcel(generateCode("A"), phone);
        }

        parcels.add(parcel);
        System.out.println("入库成功！取件码：" + parcel.getCode());
    }

    /** 生成唯一取件码，格式如 A-01-01 */
    private static String generateCode(String prefix) {
        int index = 1;
        while (true) {
            String code = String.format("%s-01-%02d", prefix, index);
            boolean exists = false;

            for (Parcel p : parcels) {
                if (p.getCode().equals(code)) {
                    exists = true;
                    break;
                }
            }

            if (!exists) {
                return code;
            }
            index++;
        }
    }

    /**
     * 查看所有未取包裹，并用 Comparator 排序
     * 知识点2+3：排序时调用 calculateFee()，体现多态；用 Comparator 定义排序规则。
     */
    private static void viewAllParcels() {
        ArrayList<Parcel> list = new ArrayList<Parcel>();
        for (Parcel p : parcels) {
            if (!p.isPickedUp()) {
                list.add(p);
            }
        }

        if (list.isEmpty()) {
            System.out.println("当前没有未取包裹。");
            return;
        }

        System.out.println("请选择排序方式：");
        System.out.println("1. 按滞留天数降序");
        System.out.println("2. 按超期费降序");
        System.out.print("请选择：");
        int sortType = readInt();
        final boolean byFee = (sortType == 2);

        // 知识点3：集合框架 —— Comparator 匿名内部类，按天数或费用降序
        list.sort(new Comparator<Parcel>() {
            @Override
            public int compare(Parcel p1, Parcel p2) {
                if (byFee) {
                    return Integer.compare(p2.calculateFee(), p1.calculateFee());
                }
                return Integer.compare(p2.getDays(), p1.getDays());
            }
        });

        System.out.println("----- 未取包裹列表 -----");
        for (Parcel p : list) {
            printParcel(p);
        }
    }

    /** 打印单个包裹信息，计费统一调用父类声明的方法 */
    private static void printParcel(Parcel p) {
        System.out.println(
                "取件码:" + p.getCode()
                        + " | 手机号:" + p.getPhone()
                        + " | 类型:" + p.getType()
                        + " | 存放:" + p.getDays() + "天"
                        + " | 超期费:" + p.calculateFee() + "元"
                        + " | 状态:" + (p.isPickedUp() ? "已取件" : "未取件"));
    }

    /** 模拟时间：所有未取包裹存放天数 +1 */
    private static void advanceOneDay() {
        int count = 0;
        for (Parcel p : parcels) {
            if (!p.isPickedUp()) {
                p.setDays(p.getDays() + 1);
                count++;
            }
        }
        System.out.println("已过 1 天，" + count + " 件未取包裹的存放天数 +1。");
    }

    /** 根据用户手机号过滤出自己的未取包裹 */
    private static void viewMyParcels() {
        ArrayList<Parcel> mine = new ArrayList<Parcel>();
        for (Parcel p : parcels) {
            if (!p.isPickedUp() && p.getPhone().equals(currentUser.getPhone())) {
                mine.add(p);
            }
        }

        if (mine.isEmpty()) {
            System.out.println("您当前没有未取包裹。");
            return;
        }

        System.out.println("----- 我的未取包裹 -----");
        for (Parcel p : mine) {
            printParcel(p);
        }
    }

    /**
     * 凭码取件并计费
     * 知识点2：直接调用 parcel.calculateFee()，由实际子类对象决定费用。
     * 知识点4：取件码不存在时抛出自定义异常 ParcelNotFoundException。
     */
    private static void pickupParcel() throws ParcelNotFoundException {
        System.out.print("请输入取件码：");
        String code = sc.nextLine().trim();

        Parcel target = null;
        for (Parcel p : parcels) {
            if (p.getCode().equalsIgnoreCase(code)) {
                target = p;
                break;
            }
        }

        if (target == null) {
            throw new ParcelNotFoundException("取件码 " + code + " 不存在，请检查后重试。");
        }

        if (target.isPickedUp()) {
            System.out.println("该包裹已被取走，不能重复取件。");
            return;
        }

        if (!target.getPhone().equals(currentUser.getPhone())) {
            System.out.println("该包裹不属于当前用户，无法取件。");
            return;
        }

        int fee = target.calculateFee();
        target.setPickedUp(true);
        System.out.println("取件成功！应付超期费：" + fee + " 元。");
    }

    /**
     * 启动时读取数据
     * 知识点4+5：捕获 FileNotFoundException；用 ObjectInputStream 反序列化 ArrayList。
     */
    @SuppressWarnings("unchecked")
    private static void loadData() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(DATA_FILE))) {
            users = (ArrayList<User>) ois.readObject();
            parcels = (ArrayList<Parcel>) ois.readObject();
            System.out.println("数据已加载：" + users.size() + " 个用户，" + parcels.size() + " 件包裹。");
        } catch (FileNotFoundException e) {
            // 首次运行：文件不存在，创建默认管理员
            users = new ArrayList<User>();
            parcels = new ArrayList<Parcel>();
            users.add(new User("admin", "123456", "", "admin"));
            System.out.println("首次运行，已创建默认管理员账号：admin / 123456");
        } catch (Exception e) {
            // 其他读取问题（如文件损坏）也用默认数据启动
            users = new ArrayList<User>();
            parcels = new ArrayList<Parcel>();
            users.add(new User("admin", "123456", "", "admin"));
            System.out.println("数据读取失败，已使用默认数据启动：" + e.getMessage());
        }
    }

    /** 退出时保存数据：知识点5 —— ObjectOutputStream 序列化 ArrayList 到 .dat 文件 */
    private static void saveData() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(users);
            oos.writeObject(parcels);
            System.out.println("数据已保存到 " + DATA_FILE);
        } catch (IOException e) {
            System.out.println("数据保存失败：" + e.getMessage());
        }
    }
}
