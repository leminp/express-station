/**
 * 冷链件
 * 知识点2：继承与多态 —— 继承 Parcel，并重写 calculateFee()。
 * 规则：免费存放 1 天，超过后每天 2 元。
 */
public class ColdChainParcel extends Parcel {
    private static final long serialVersionUID = 1L;

    public ColdChainParcel(String code, String phone) {
        super(code, phone, "冷链件");
    }

    @Override
    public int calculateFee() {
        int overDays = getDays() - 1;
        if (overDays > 0) {
            return overDays * 2;
        }
        return 0;
    }
}
