// Task 3 - Encapsulate Shop and Date. Do not edit.
public class ShopDateTest {
    static final String PKG = "com.campus.shop.model.";
    static final Class<?> S = String.class;
    static final Class<?> D = double.class;
    static final Class<?> I = int.class;

    static String publicGetter(Class<?> c, String name) {
        java.lang.reflect.Method m = Check.method(c, name);
        if (m == null) return c.getSimpleName() + "." + name + "() not found";
        if (!Check.isPublic(m)) return c.getSimpleName() + "." + name + "() is not public - " + Check.accessOf(m.getModifiers());
        return null;
    }

    public static void main(String[] args) {
        System.out.println("=== Task 3: Shop and Date ===");

        Class<?> shop = Check.loadClass(PKG + "Shop");
        Class<?> date = Check.loadClass(PKG + "Date");
        Class<?> product = Check.loadClass(PKG + "Product");
        if (shop == null || date == null || product == null) {
            Check.notStarted("class " + PKG + "Shop, Date or Product not found.");
        }

        Check.test("Shop fields name, items, count are private", () -> {
            for (String f : new String[] {"name", "items", "count"}) {
                java.lang.reflect.Field fd = Check.field(shop, f);
                if (fd == null) return "field " + f + " not found";
                if (!Check.isPrivate(fd)) return "field " + f + ": " + Check.accessOf(fd.getModifiers());
            }
            return null;
        });

        Check.test("Date fields day, month, year are private final", () -> {
            for (String f : new String[] {"day", "month", "year"}) {
                java.lang.reflect.Field fd = Check.field(date, f);
                if (fd == null) return "field " + f + " not found";
                if (!Check.isPrivate(fd)) return "field " + f + ": " + Check.accessOf(fd.getModifiers());
                if (!Check.isFinal(fd)) return "field " + f + " is not final";
            }
            return null;
        });

        Check.test("public getters Shop.getName(), getCount(), Date.getDay(), getMonth(), getYear() are correct", () -> {
            String d = null;
            for (String g : new String[] {"getName", "getCount"}) {
                if (d == null) d = publicGetter(shop, g);
            }
            for (String g : new String[] {"getDay", "getMonth", "getYear"}) {
                if (d == null) d = publicGetter(date, g);
            }
            if (d != null) return d;
            Object s = Check.create(shop, new Class<?>[] {S}, "Campus Store");
            Object p = Check.create(product, new Class<?>[] {S, S, D}, "P001", "Notebook", 59.5);
            Check.call(s, "addProduct", new Class<?>[] {product}, p);
            d = Check.same("Campus Store", Check.call(s, "getName", new Class<?>[0]));
            if (d != null) return "getName(): " + d;
            d = Check.same(1, Check.call(s, "getCount", new Class<?>[0]));
            if (d != null) return "getCount() after 1 addProduct: " + d;
            Object dt = Check.create(date, new Class<?>[] {I, I, I}, 7, 12, 2026);
            d = Check.same(7, Check.call(dt, "getDay", new Class<?>[0]));
            if (d == null) d = Check.same(12, Check.call(dt, "getMonth", new Class<?>[0]));
            if (d == null) d = Check.same(2026, Check.call(dt, "getYear", new Class<?>[0]));
            if (d != null) return "Date(7, 12, 2026) getters: " + d;
            return null;
        });

        Check.test("Shop has no setter (no setCount, no setItems)", () -> {
            String s = Check.findSetter(shop);
            return s == null ? null : "found Shop." + s + " - only addProduct may change the shop";
        });

        Check.test("a 6th addProduct returns false and getCount() stays 5", () -> {
            Object s = Check.create(shop, new Class<?>[] {S}, "Campus Store");
            for (int i = 1; i <= 5; i++) {
                Object p = Check.create(product, new Class<?>[] {S, S, D}, "P00" + i, "Item " + i, 10.0);
                Object r = Check.call(s, "addProduct", new Class<?>[] {product}, p);
                if (!Boolean.TRUE.equals(r)) return "addProduct number " + i + " returned " + r;
            }
            Object extra = Check.create(product, new Class<?>[] {S, S, D}, "P006", "Item 6", 10.0);
            Object r = Check.call(s, "addProduct", new Class<?>[] {product}, extra);
            if (!Boolean.FALSE.equals(r)) return "6th addProduct returned " + r + ", expected false";
            Object c = Check.method(shop, "getCount") == null
                    ? Check.getPrivate(s, "count") : Check.call(s, "getCount", new Class<?>[0]);
            return Check.same(5, c);
        });

        Check.test("new Date(7, 12, 2026).toString() is \"7/12/2026\"", () -> {
            Object dt = Check.create(date, new Class<?>[] {I, I, I}, 7, 12, 2026);
            return Check.same("7/12/2026", dt.toString());
        });

        Check.finish();
    }
}
