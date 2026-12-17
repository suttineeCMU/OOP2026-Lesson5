// Task 2 - Setters that check, and behaviour methods. Do not edit.
// The test reads the REAL value of the private fields (with reflection),
// so it can see if a bad value got into the object.
public class SetterTest {
    static final String PKG = "com.campus.shop.model.";
    static final Class<?> S = String.class;
    static final Class<?> D = double.class;
    static final Class<?> I = int.class;

    static Class<?> product;

    static Object notebook() throws Exception {
        return Check.create(product, new Class<?>[] {S, S, D, I, S}, "P001", "Notebook", 59.5, 20, "Stationery");
    }

    static double price(Object p) throws Exception {
        return ((Number) Check.getPrivate(p, "price")).doubleValue();
    }

    static int stock(Object p) throws Exception {
        return ((Number) Check.getPrivate(p, "stock")).intValue();
    }

    // null when the method exists and is public, or a reason.
    static String publicMethod(String name, Class<?>... types) {
        java.lang.reflect.Method m = Check.method(product, name, types);
        String sig = Check.signature(name, types);
        if (m == null) return "method " + sig + " not found";
        if (!Check.isPublic(m)) return sig + " is not public - " + Check.accessOf(m.getModifiers());
        return null;
    }

    public static void main(String[] args) {
        System.out.println("=== Task 2: setters and behaviour methods ===");

        product = Check.loadClass(PKG + "Product");
        if (product == null) {
            Check.notStarted("class " + PKG + "Product not found.");
        }
        if (Check.method(product, "setPrice", D) == null) {
            Check.notStarted("Product has no setPrice(double) method yet.");
        }

        Check.test("setPrice rejects 0, -5 and 100000.01 and accepts 0.01 and 100000", () -> {
            String d = publicMethod("setPrice", D);
            if (d != null) return d;
            Object p = notebook();
            for (double bad : new double[] {0, -5, 100000.01}) {
                Check.call(p, "setPrice", new Class<?>[] {D}, bad);
                if (!Check.near(price(p), 59.5)) {
                    return "setPrice(" + bad + ") was accepted - price became " + price(p);
                }
            }
            for (double good : new double[] {0.01, 100000}) {
                Check.call(p, "setPrice", new Class<?>[] {D}, good);
                if (!Check.near(price(p), good)) {
                    return "setPrice(" + good + ") was rejected - price is " + price(p);
                }
            }
            return null;
        });

        Check.test("setName rejects \"\" and null; setCategory rejects null", () -> {
            String d = publicMethod("setName", S);
            if (d == null) d = publicMethod("setCategory", S);
            if (d != null) return d;
            Object p = notebook();
            Check.call(p, "setName", new Class<?>[] {S}, "");
            d = Check.same("Notebook", Check.getPrivate(p, "name"));
            if (d != null) return "setName(\"\"): " + d;
            Check.call(p, "setName", new Class<?>[] {S}, (Object) null);
            d = Check.same("Notebook", Check.getPrivate(p, "name"));
            if (d != null) return "setName(null): " + d;
            Check.call(p, "setName", new Class<?>[] {S}, "Big Notebook");
            d = Check.same("Big Notebook", Check.getPrivate(p, "name"));
            if (d != null) return "setName(\"Big Notebook\"): " + d;
            Check.call(p, "setCategory", new Class<?>[] {S}, (Object) null);
            d = Check.same("Stationery", Check.getPrivate(p, "category"));
            if (d != null) return "setCategory(null): " + d;
            Check.call(p, "setCategory", new Class<?>[] {S}, "Paper");
            d = Check.same("Paper", Check.getPrivate(p, "category"));
            if (d != null) return "setCategory(\"Paper\"): " + d;
            return null;
        });

        Check.test("there is no setStock method (stock changes only by sell and restock)", () -> {
            String s = Check.findSetter(product, "setStock");
            return s == null ? null : "found " + s;
        });

        Check.test("sell(quantity) returns true/false and never makes stock negative", () -> {
            String d = publicMethod("sell", I);
            if (d != null) return d;
            java.lang.reflect.Method m = Check.method(product, "sell", I);
            if (m.getReturnType() != boolean.class) return "sell(int) must return boolean";
            Object p = notebook();                           // stock 20
            Object[][] steps = {{25, false, 20}, {0, false, 20}, {-1, false, 20},
                                {5, true, 15}, {15, true, 0}, {1, false, 0}};
            for (Object[] st : steps) {
                Object r = Check.call(p, "sell", new Class<?>[] {I}, st[0]);
                if (!st[1].equals(r)) return "sell(" + st[0] + ") returned " + r + ", expected " + st[1];
                if (stock(p) != (Integer) st[2]) {
                    return "after sell(" + st[0] + ") stock is " + stock(p) + ", expected " + st[2];
                }
            }
            return null;
        });

        Check.test("restock(int) is public", () -> publicMethod("restock", I));

        Check.test("new Product(\"P003\", \"Bag\", -250.0, 3, \"Bags\") has price 0.0", () -> {
            Object p = Check.create(product, new Class<?>[] {S, S, D, I, S}, "P003", "Bag", -250.0, 3, "Bags");
            if (!Check.near(price(p), 0.0)) {
                return "price is " + price(p) + " - the constructor must call setPrice(price)";
            }
            return null;
        });

        Check.test("new Product(\"P004\", \"Cup\", 40.0, -3, \"Kitchen\") has stock 0", () -> {
            Object p = Check.create(product, new Class<?>[] {S, S, D, I, S}, "P004", "Cup", 40.0, -3, "Kitchen");
            if (stock(p) != 0) return "stock is " + stock(p) + " - the constructor must call restock(stock)";
            return null;
        });

        Check.finish();
    }
}
