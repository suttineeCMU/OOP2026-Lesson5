// Task 1 - Private fields and getters. Do not edit.
// The fields and methods are found with reflection, so this test compiles
// with the starter code and can tell you what is missing.
public class PrivateTest {
    static final String PKG = "com.campus.shop.model.";
    static final Class<?> S = String.class;
    static final Class<?> D = double.class;
    static final Class<?> I = int.class;

    static final String[] FIELDS = {"code", "name", "price", "stock", "category", "id", "totalProducts"};
    static final String[] GETTERS = {"getCode", "getName", "getPrice", "getStock", "getCategory", "getId"};

    public static void main(String[] args) {
        System.out.println("=== Task 1: private fields and getters ===");

        Class<?> product = Check.loadClass(PKG + "Product");
        Class<?> shop = Check.loadClass(PKG + "Shop");
        if (product == null || shop == null) {
            Check.notStarted("class " + PKG + "Product or Shop not found.");
        }

        Check.test("Product fields code, name, price, stock, category, id, totalProducts are private", () -> {
            for (String f : FIELDS) {
                java.lang.reflect.Field fd = Check.field(product, f);
                if (fd == null) return "field " + f + " not found";
                if (!Check.isPrivate(fd)) return "field " + f + ": " + Check.accessOf(fd.getModifiers());
            }
            return null;
        });

        Check.test("code and id are final (they never change)", () -> {
            for (String f : new String[] {"code", "id"}) {
                java.lang.reflect.Field fd = Check.field(product, f);
                if (fd == null) return "field " + f + " not found";
                if (!Check.isFinal(fd)) return "field " + f + " is not final";
            }
            return null;
        });

        Check.test("6 public getters getCode() ... getId() return the right values", () -> {
            for (String g : GETTERS) {
                java.lang.reflect.Method m = Check.method(product, g);
                if (m == null) return "method " + g + "() not found";
                if (!Check.isPublic(m)) return g + "() is not public - " + Check.accessOf(m.getModifiers());
            }
            Object p = Check.create(product, new Class<?>[] {S, S, D, I, S},
                    "P001", "Notebook", 59.5, 20, "Stationery");
            String d = Check.same("P001", Check.call(p, "getCode", new Class<?>[0]));
            if (d == null) d = Check.same("Notebook", Check.call(p, "getName", new Class<?>[0]));
            if (d != null) return "getCode()/getName(): " + d;
            double price = ((Number) Check.call(p, "getPrice", new Class<?>[0])).doubleValue();
            if (!Check.near(price, 59.5)) return "getPrice(): expected 59.5, got " + price;
            d = Check.same(20, Check.call(p, "getStock", new Class<?>[0]));
            if (d != null) return "getStock(): " + d;
            d = Check.same("Stationery", Check.call(p, "getCategory", new Class<?>[0]));
            if (d != null) return "getCategory(): " + d;
            d = Check.same(Check.getPrivate(p, "id"), Check.call(p, "getId", new Class<?>[0]));
            if (d != null) return "getId(): " + d;
            return null;
        });

        Check.check("the model folder compiles (Shop uses getCode(), not .code)", true, null);

        Check.test("there is no setCode and no setId", () -> {
            String s = Check.findSetter(product, "setCode", "setId");
            return s == null ? null : "found " + s + " - code and id never change";
        });

        Check.test("Shop.findByCode(\"P002\") still finds the product", () -> {
            Object s = Check.create(shop, new Class<?>[] {S}, "Test Shop");
            Object a = Check.create(product, new Class<?>[] {S, S, D}, "P001", "Notebook", 59.5);
            Object b = Check.create(product, new Class<?>[] {S, S, D}, "P002", "Pen", 15.0);
            Check.call(s, "addProduct", new Class<?>[] {product}, a);
            Check.call(s, "addProduct", new Class<?>[] {product}, b);
            Object found = Check.call(s, "findByCode", new Class<?>[] {S}, "P002");
            if (found != b) return "expected the Pen (P002), got " + (found == null ? "null" : "another product");
            Object none = Check.call(s, "findByCode", new Class<?>[] {S}, "P999");
            if (none != null) return "findByCode(\"P999\") should return null";
            return null;
        });

        Check.finish();
    }
}
