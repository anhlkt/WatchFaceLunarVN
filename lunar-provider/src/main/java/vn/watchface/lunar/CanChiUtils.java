package vn.watchface.lunar;

public final class CanChiUtils {
    private static final String[] STEMS = {"Giáp", "Ất", "Bính", "Đinh", "Mậu",
            "Kỷ", "Canh", "Tân", "Nhâm", "Quý"};
    private static final String[] BRANCHES = {"Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ",
            "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi"};

    private CanChiUtils() {}

    public static String yearName(int year) {
        return STEMS[Math.floorMod(year - 4, 10)] + " " + BRANCHES[Math.floorMod(year - 4, 12)];
    }
}
