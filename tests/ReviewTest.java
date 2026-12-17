// Task 5 - REVIEW: Customer uses Lessons 1-5. Do not edit.
// The checks are grouped by lesson, so you can see which lesson to review.
// A lesson is full when all its checks pass. The task is DONE when all 5 lessons are full.
public class ReviewTest {
    static final String PKG = "com.campus.shop.model";
    static final String FILE = "src/com/campus/shop/model/Customer.java";
    static final Class<?> S = String.class;
    static final Class<?> I = int.class;

    static Class<?> customer;

    static Object make(String name, int points) throws Exception {
        return Check.create(customer, new Class<?>[] {S, I}, name, points);
    }

    static Object make(String name) throws Exception {
        return Check.create(customer, new Class<?>[] {S}, name);
    }

    static int points(Object c) throws Exception {
        return ((Number) Check.getPrivate(c, "points")).intValue();
    }

    static int total() throws Exception {
        java.lang.reflect.Field f = Check.field(customer, "totalCustomers");
        if (f != null && !Check.isStatic(f)) {
            throw new RuntimeException("totalCustomers is not static - each customer has its own counter, so every id is 1");
        }
        return ((Number) Check.getPrivate(customer, "totalCustomers")).intValue();
    }

    // ---------- lesson groups ----------

    static int lessonsFull = 0;

    static void lesson(int number, String title, String[] names, Check.Body[] bodies) {
        String[] details = new String[names.length];
        int ok = 0;
        for (int i = 0; i < names.length; i++) {
            details[i] = Check.result(bodies[i]);
            if (details[i] == null) ok++;
        }
        String label = title + " ";
        while (label.length() < 17) {
            label += ".";
        }
        System.out.println("[Lesson " + number + "] " + label + " " + ok + "/" + names.length);
        for (int i = 0; i < names.length; i++) {
            if (details[i] == null) {
                System.out.println("[x] " + names[i]);
            } else {
                System.out.println("[ ] " + names[i] + " - " + details[i]);
            }
        }
        if (ok == names.length) lessonsFull++;
    }

    static String publicCtor(Class<?>... types) {
        java.lang.reflect.Constructor<?> k = Check.constructor(customer, types);
        String sig = Check.signature("Customer", types);
        if (k == null) return "constructor " + sig + " not found";
        if (!Check.isPublic(k)) return sig + " is not public - " + Check.accessOf(k.getModifiers());
        return null;
    }

    static String publicMethod(String name, Class<?>... types) {
        java.lang.reflect.Method m = Check.method(customer, name, types);
        String sig = Check.signature(name, types);
        if (m == null) return "method " + sig + " not found";
        if (!Check.isPublic(m)) return sig + " is not public - " + Check.accessOf(m.getModifiers());
        return null;
    }

    public static void main(String[] args) {
        System.out.println("=== Task 5: REVIEW Customer ===");

        if (!Check.exists(FILE)) {
            Check.notStarted(FILE + " does not exist yet.");
        }
        customer = Check.loadClass(PKG + ".Customer");
        if (customer == null) {
            // The file exists but the class has the wrong package: only Lesson 4 can tell why.
            System.out.println("[ ] class " + PKG + ".Customer loads - " + Check.packageLine(FILE, PKG));
            System.out.println();
            System.out.println("INCOMPLETE (0/5 lessons)");
            System.exit(1);
        }

        // Lesson 1 - class and object
        lesson(1, "class & object", new String[] {
            "public class Customer with fields id, name, points",
            "toString() gives \"C<id> Somchai (120 pts)\"",
            "two customers keep separate points"
        }, new Check.Body[] {
            () -> {
                if (!Check.isPublic(customer)) return "class Customer is not public";
                for (String f : new String[] {"id", "name", "points"}) {
                    if (Check.field(customer, f) == null) return "field " + f + " not found";
                }
                return null;
            },
            () -> {
                Object c = make("Somchai", 120);
                String want = "C" + Check.getPrivate(c, "id") + " Somchai (120 pts)";
                if (Check.method(customer, "toString") == null) return "toString() not found";
                return Check.same(want, c.toString());
            },
            () -> {
                java.lang.reflect.Field f = Check.field(customer, "points");
                if (f == null) return "field points not found";
                if (Check.isStatic(f)) return "points is static - each customer needs its own points";
                Object a = make("A", 10);
                Object b = make("B", 20);
                if (points(a) != 10 || points(b) != 20) {
                    return "expected 10 and 20, got " + points(a) + " and " + points(b);
                }
                return null;
            }
        });

        // Lesson 2 - constructors
        lesson(2, "constructors", new String[] {
            "constructors Customer(String, int) and Customer(String) exist",
            "Customer(String) uses this(...) and gives 0 points"
        }, new Check.Body[] {
            () -> {
                if (Check.constructor(customer, S, I) == null) return "Customer(String, int) not found";
                if (Check.constructor(customer, S) == null) return "Customer(String) not found";
                return null;
            },
            () -> {
                String src = Check.sourceOf(FILE).replaceAll("\\s+", "");
                if (!src.contains("this(")) return "no this(...) call found - call this(name, 0)";
                Object c = make("Suda");
                if (points(c) != 0) return "new Customer(\"Suda\") has " + points(c) + " points, expected 0";
                return null;
            }
        });

        // Lesson 3 - static
        lesson(3, "static", new String[] {
            "totalCustomers is a private static int",
            "MAX_POINTS is public static final int = 1000",
            "getTotalCustomers() is public static",
            "each new customer adds 1 to the counter and gets the next id"
        }, new Check.Body[] {
            () -> {
                java.lang.reflect.Field f = Check.field(customer, "totalCustomers");
                if (f == null) return "field totalCustomers not found";
                if (f.getType() != int.class) return "totalCustomers must be an int";
                if (!Check.isStatic(f)) return "totalCustomers is not static - one counter for the class";
                if (!Check.isPrivate(f)) return "totalCustomers: " + Check.accessOf(f.getModifiers());
                return null;
            },
            () -> {
                java.lang.reflect.Field f = Check.field(customer, "MAX_POINTS");
                if (f == null) return "constant MAX_POINTS not found";
                if (f.getType() != int.class) return "MAX_POINTS must be an int";
                if (!Check.isStatic(f) || !Check.isFinal(f)) return "MAX_POINTS must be static final";
                if (!Check.isPublic(f)) return "MAX_POINTS: " + Check.accessOf(f.getModifiers());
                return Check.same(1000, Check.getPrivate(customer, "MAX_POINTS"));
            },
            () -> {
                java.lang.reflect.Method m = Check.method(customer, "getTotalCustomers");
                if (m == null) return "method getTotalCustomers() not found";
                if (!Check.isStatic(m)) return "getTotalCustomers() is not static";
                if (!Check.isPublic(m)) return "getTotalCustomers(): " + Check.accessOf(m.getModifiers());
                return null;
            },
            () -> {
                int before = total();
                Object a = make("A", 5);
                if (total() != before + 1) return "Customer(String, int) changed the counter by " + (total() - before);
                Object b = make("B");
                if (total() != before + 2) return "Customer(String) changed the counter by " + (total() - before - 1)
                        + " - it must count once";
                String d = Check.same(before + 1, Check.getPrivate(a, "id"));
                if (d == null) d = Check.same(before + 2, Check.getPrivate(b, "id"));
                if (d != null) return "id: " + d;
                if (Check.method(customer, "getTotalCustomers") != null) {
                    d = Check.same(before + 2, Check.call(customer, "getTotalCustomers", new Class<?>[0]));
                    if (d != null) return "getTotalCustomers(): " + d;
                }
                return null;
            }
        });

        // Lesson 4 - packages
        lesson(4, "packages", new String[] {
            "Customer.java is in " + FILE.substring(0, FILE.lastIndexOf('/') + 1) + " with package " + PKG + ";",
            "class, both constructors and the methods are public"
        }, new Check.Body[] {
            () -> Check.packageLine(FILE, PKG),
            () -> {
                if (!Check.isPublic(customer)) return "class Customer is not public";
                String d = publicCtor(S, I);
                if (d == null) d = publicCtor(S);
                if (d == null) d = publicMethod("toString");
                if (d == null) d = publicMethod("getTotalCustomers");
                if (d == null) d = publicMethod("getId");
                if (d == null) d = publicMethod("getName");
                if (d == null) d = publicMethod("getPoints");
                if (d == null) d = publicMethod("addPoints", I);
                if (d == null) d = publicMethod("usePoints", I);
                return d;
            }
        });

        // Lesson 5 - encapsulation
        lesson(5, "encapsulation", new String[] {
            "all fields are private (except the constant MAX_POINTS)",
            "id and name are final; getters getId(), getName(), getPoints() work",
            "no setter (no setPoints, setName, setId ...)",
            "addPoints ignores p <= 0 and never goes above MAX_POINTS",
            "usePoints(p) works only if 0 < p <= points",
            "the constructor reuses addPoints: -50 gives 0, 5000 gives 1000"
        }, new Check.Body[] {
            () -> {
                for (java.lang.reflect.Field f : customer.getDeclaredFields()) {
                    if (f.isSynthetic() || f.getName().equals("MAX_POINTS")) continue;
                    if (!Check.isPrivate(f)) return "field " + f.getName() + ": " + Check.accessOf(f.getModifiers());
                }
                return null;
            },
            () -> {
                for (String f : new String[] {"id", "name"}) {
                    java.lang.reflect.Field fd = Check.field(customer, f);
                    if (fd == null) return "field " + f + " not found";
                    if (!Check.isFinal(fd)) return "field " + f + " is not final";
                }
                Object c = make("Somchai", 120);
                String d = Check.same(Check.getPrivate(c, "id"), Check.call(c, "getId", new Class<?>[0]));
                if (d == null) d = Check.same("Somchai", Check.call(c, "getName", new Class<?>[0]));
                if (d == null) d = Check.same(120, Check.call(c, "getPoints", new Class<?>[0]));
                return d;
            },
            () -> {
                String s = Check.findSetter(customer);
                return s == null ? null : "found " + s + " - use addPoints/usePoints instead";
            },
            () -> {
                Object c = make("A", 100);
                Check.call(c, "addPoints", new Class<?>[] {I}, 0);
                Check.call(c, "addPoints", new Class<?>[] {I}, -20);
                if (points(c) != 100) return "addPoints(0) and addPoints(-20) changed points to " + points(c);
                Check.call(c, "addPoints", new Class<?>[] {I}, 50);
                if (points(c) != 150) return "addPoints(50) on 100 points gave " + points(c) + ", expected 150";
                Check.call(c, "addPoints", new Class<?>[] {I}, 2000);
                if (points(c) != 1000) return "addPoints(2000) gave " + points(c) + ", expected 1000 (MAX_POINTS)";
                return null;
            },
            () -> {
                java.lang.reflect.Method m = Check.method(customer, "usePoints", I);
                if (m == null) return "method usePoints(int) not found";
                if (m.getReturnType() != boolean.class) return "usePoints(int) must return boolean";
                Object c = make("A", 100);
                Object[][] steps = {{150, false, 100}, {0, false, 100}, {-5, false, 100},
                                    {30, true, 70}, {70, true, 0}};
                for (Object[] st : steps) {
                    Object r = Check.call(c, "usePoints", new Class<?>[] {I}, st[0]);
                    if (!st[1].equals(r)) return "usePoints(" + st[0] + ") returned " + r + ", expected " + st[1];
                    if (points(c) != (Integer) st[2]) {
                        return "after usePoints(" + st[0] + ") points is " + points(c) + ", expected " + st[2];
                    }
                }
                return null;
            },
            () -> {
                Object a = make("A", -50);
                if (points(a) != 0) return "new Customer(\"A\", -50) has " + points(a) + " points, expected 0";
                Object b = make("B", 5000);
                if (points(b) != 1000) return "new Customer(\"B\", 5000) has " + points(b) + " points, expected 1000";
                return null;
            }
        });

        System.out.println();
        if (lessonsFull == 5) {
            System.out.println("DONE");
            System.exit(0);
        }
        System.out.println("INCOMPLETE (" + lessonsFull + "/5 lessons)");
        System.exit(1);
    }
}
