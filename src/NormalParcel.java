/**
 * 普通件
 * 知识点2：继承与多态 —— 继承 Parcel，并重写 calculateFee()。
 * 规则：免费存放 3 天，超过后每天 1 元。
 */
public class NormalParcel extends Parcel {
    private static final long serialVersionUID = 1L;

    public NormalParcel(String code, String phone) {
        super(code, phone, "普通件");
    }

    @Override
    public int calculateFee() {
        int overDays = getDays() - 3;
        if (overDays > 0) {
            return overDays * 1;
        }
        return 0;
    }
}
