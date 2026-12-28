package sz.warcaby.engine;

public class Util {

    public static void log(int i, String m) {
        System.out.println(leadingZeros(i) + " " + m);
    }

    public static void log(int i) {
        log(i, "");
    }

    static String leadingZeros(int i) {
        return String.format("%32s",
                Integer.toBinaryString(i)).replace(' ', '0');

    }
}
