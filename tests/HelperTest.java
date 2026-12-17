// Task 4 - A package-private helper class. Do not edit.
// PriceChecker has no public, so this test (in another package) can use it
// only through reflection.
public class HelperTest {
    static final String PKG = "com.campus.shop.model.";
    static final String PRODUCT_FILE = "src/com/campus/shop/model/Product.java";
    static final Class<?> S = String.class;
    static final Class<?> D = double.class;
    static final Class<?> I = int.class;

    public static void main(String[] args) {
        System.out.println("=== Task 4: PriceChecker ===");

        Class<?> checker = Check.loadClass(PKG + "PriceChecker");
        Class<?> product = Check.loadClass(PKG + "Product");
        if (checker == null) {
            Check.notStarted("class " + PKG + "PriceChecker not found - create PriceChecker.java in the model folder.");
        }

        Check.test("class PriceChecker is not public (package-private)", () -> {
            if (Check.isPublic(checker)) return "it is public - remove public from the class";
            return null;
        });

        Check.test("isValidPrice(double) is static and package-private", () -> {
            java.lang.reflect.Method m = Check.method(checker, "isValidPrice", D);
            if (m == null) return "method isValidPrice(double) not found";
            if (!Check.isStatic(m)) return "isValidPrice is not static";
            if (m.getReturnType() != boolean.class) return "isValidPrice must return boolean";
            int mod = m.getModifiers();
            if (java.lang.reflect.Modifier.isPublic(mod) || java.lang.reflect.Modifier.isPrivate(mod)
                    || java.lang.reflect.Modifier.isProtected(mod)) {
                return Check.accessOf(mod) + " - write no access keyword";
            }
            return null;
        });

        Check.test("isValidPrice gives false, true, true, false for 0, 0.01, 100000, 100000.01", () -> {
            double[] in = {0, 0.01, 100000, 100000.01};
            boolean[] want = {false, true, true, false};
            for (int i = 0; i < in.length; i++) {
                Object r = Check.call(checker, "isValidPrice", new Class<?>[] {D}, in[i]);
                if (!Boolean.valueOf(want[i]).equals(r)) {
                    return "isValidPrice(" + in[i] + ") returned " + r + ", expected " + want[i];
                }
            }
            return null;
        });

        Check.test("Product.java calls PriceChecker.isValidPrice(", () -> {
            String src = Check.sourceOf(PRODUCT_FILE).replaceAll("\\s+", "");
            if (src.contains("PriceChecker.isValidPrice(")) return null;
            return "not found - setPrice should use PriceChecker.isValidPrice(price)";
        });

        Check.test("setPrice still rejects 0, -5, 100000.01 and accepts 0.01, 100000", () -> {
            if (product == null) return "class " + PKG + "Product not found";
            if (Check.method(product, "setPrice", D) == null) return "setPrice(double) not found - do Task 2 first";
            Object p = Check.create(product, new Class<?>[] {S, S, D, I, S}, "P001", "Notebook", 59.5, 20, "Stationery");
            for (double bad : new double[] {0, -5, 100000.01}) {
                Check.call(p, "setPrice", new Class<?>[] {D}, bad);
                double got = ((Number) Check.getPrivate(p, "price")).doubleValue();
                if (!Check.near(got, 59.5)) return "setPrice(" + bad + ") was accepted - price became " + got;
            }
            for (double good : new double[] {0.01, 100000}) {
                Check.call(p, "setPrice", new Class<?>[] {D}, good);
                double got = ((Number) Check.getPrivate(p, "price")).doubleValue();
                if (!Check.near(got, good)) return "setPrice(" + good + ") was rejected - price is " + got;
            }
            return null;
        });

        Check.finish();
    }
}
