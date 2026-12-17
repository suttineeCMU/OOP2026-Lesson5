# Lab 4 — Encapsulation

This lab comes after Lab 3 (Packages and import). It practises **Lesson 5: Encapsulation and access modifiers**.

The code in `src/` is the **finished Lab 3**: the shop classes are in 3 packages (`model`, `util`, `app`) and the program runs. But every field is still **open**: any class in the package can write `p.price = -250;` and break the object. In this lab you **close** the model classes and offer **meaningful operations** instead.

Task 5 is a **review task**: you write a new class `Customer` from scratch, using everything from Lessons 1–5.

## The rule of this lab

> **Hide the data, offer meaningful operations.**
> **Fields are private. Not every field needs a setter.**

**The price rule (used in the whole lab):** a price must be **greater than 0** and **not more than 100000**. A bad value is **ignored**: the old value stays, and nothing is thrown.

## The 4 access levels

| Keyword | Same class | Same package | Subclass (Lesson 6) | Everywhere |
| --- | :-: | :-: | :-: | :-: |
| `private` | yes | no | no | no |
| *(no keyword)* — package-private | yes | yes | no | no |
| `protected` | yes | yes | yes | no |
| `public` | yes | yes | yes | yes |

**Start closed, open when needed:** begin with `private`. Use *no keyword* for helpers that only the package needs. Use `public` only for what other packages really use. (`protected` comes with inheritance in Lesson 6. Do not use it in this lab.)

## How to work

1. Do the tasks **one at a time, in order**.
2. After each change, run the checklist:

   ```bash
   ./scripts/run-all.sh
   ```

   It shows the checks that fail (`[ ]`). Use `./scripts/run-all.sh -v` to see every check (`[x]` and `[ ]`).

3. Commit and push often:

   ```bash
   git add -A src
   git commit -m "Task 1: private fields"
   git push
   ```

4. On GitHub, open the **Actions** tab to see the same checklist. The number in GitHub Classroom (for example `4/6`) is **how many tasks are DONE**, not a score.

**Do not edit `tests/`, `scripts/` or `.github/`.** Change code only in `src/`.

Do not use `extends`, `super`, `interface`, `abstract`, `@Override`, `protected`, `ArrayList`, `Scanner` or `throw`. You can write `toString()` without `@Override`.

### Before you start: the program already runs

```bash
javac -d build $(find src -name "*.java")
java -cp build com.campus.shop.app.Main
```

It prints the 8 lines from Lab 3. `build/`, `out/` and `.class` files are in `.gitignore`. Do not commit them.

> While you work, the whole program may not compile for a while (for example, `Main` still uses something you made private). That is normal. Tasks 1–5 compile **only the model folder** (`src/com/campus/shop/model`), so a broken `Main` does not break them. But a broken file **in the model folder** (for example a half-written `Customer.java`) breaks Tasks 1–5, so keep that folder compiling.

### Run one check

```bash
./scripts/run-test.sh PrivateTest  src/com/campus/shop/model
./scripts/run-test.sh SetterTest   src/com/campus/shop/model
./scripts/run-test.sh ShopDateTest src/com/campus/shop/model
./scripts/run-test.sh HelperTest   src/com/campus/shop/model
./scripts/run-test.sh ReviewTest   src/com/campus/shop/model
./scripts/check-main.sh
```

On Windows, use **Git Bash**. If you see `Permission denied`, put `bash` in front, for example `bash scripts/run-all.sh`.

### Read the result

Each check prints one line. `[x]` means it passes. `[ ]` means it fails, and the reason comes after it. The last line is the task status:

| Status | Meaning |
| --- | --- |
| `DONE` | All checks pass. |
| `INCOMPLETE (5/7 checks)` | You started, but some checks fail or the code does not compile. Read the `[ ]` lines. |
| `NOT STARTED` | You have not changed the file for this task yet, or the new file does not exist yet. |

`run-all.sh` prints a checklist like this:

```
Lab 4 - Encapsulation : task checklist
--------------------------------------------
Task 1  private fields ... DONE
Task 2  setters .......... INCOMPLETE (5/7 checks)
        [ ] setPrice rejects 0, -5 and 100000.01 and accepts 0.01 and 100000 - setPrice(-5.0) was accepted - price became -5.0
        [ ] there is no setStock method (stock changes only by sell and restock) - found setStock(int)
Task 3  Shop and Date .... DONE
Task 4  PriceChecker ..... NOT STARTED
Task 5  REVIEW Customer .. INCOMPLETE (3/5 lessons)
        [Lesson 1] class & object .. 3/3
        [Lesson 2] constructors .... 2/2
        [Lesson 3] static .......... 2/4
        [Lesson 4] packages ........ 2/2
        [Lesson 5] encapsulation ... 4/6
Task 6  Main ............. NOT STARTED
--------------------------------------------
Done 2 of 6 tasks
```

## Task list

Tick a box when the task is `DONE`.

- [ ] Task 1 — private fields and getters
- [ ] Task 2 — setters that check, and behaviour methods
- [ ] Task 3 — encapsulate Shop and Date
- [ ] Task 4 — a package-private helper class
- [ ] Task 5 — REVIEW: write `Customer` from scratch
- [ ] Task 6 — Main uses only the public API

---

## Part A — Encapsulate the model (Lesson 5)

### Task 1 — Private fields and getters (`PrivateTest`)

File: `src/com/campus/shop/model/Product.java`

- Make every field that is **not** a `public static final` constant `private`:
  `code`, `name`, `price`, `stock`, `category`, `id`, `totalProducts`.
  The constants `VAT`, `LOW_STOCK`, `MAX_STOCK` stay `public static final`.
- `code` and `id` never change after the object is created → make them `private final`.
- Add public getters:

  ```java
  public String getCode() {
      return code;
  }
  ```

  Do the same for `getName()`, `getPrice()`, `getStock()`, `getCategory()`, `getId()`.
- Do **not** add `setCode` or `setId` — a final field has no setter.
- `Shop.findByCode` uses `items[i].code`. That field is now private, so it does not compile any more. Fix it with `items[i].getCode()`.

> **Tip:** a `final` field must get its value **once**, in the constructor. The short constructor calls `this(...)`, so it is fine.

**DONE when** all 6 checks pass:

1. The 7 fields are `private`
2. `code` and `id` are `final`
3. The 6 getters exist, are `public` and return the right values
4. The model folder compiles (Shop uses `getCode()`)
5. There is no `setCode` and no `setId`
6. `findByCode("P002")` still finds the product

**NOT STARTED** while `Product.java` is unchanged.

### Task 2 — Setters that check, and behaviour methods (`SetterTest`)

File: `src/com/campus/shop/model/Product.java`

A setter is the **only door** to a field, so it must **check the value**:

```java
public void setPrice(double price) {
    if (price > 0 && price <= 100000) {
        this.price = price;
    }
    // a bad value: do nothing, the old price stays
}
```

- `public void setPrice(double price)` → change only if `0 < price <= 100000`
- `public void setName(String name)` → ignore `null` or `""`
- `public void setCategory(String category)` → ignore `null`

**No `setStock`.** Stock must follow rules (you cannot sell more than you have), so it changes only through **behaviour methods**:

- `public boolean sell(int quantity)` → only if `0 < quantity <= stock`: subtract it and return `true`. Otherwise return `false` and change nothing.
- `restock(int amount)` is already there → make it `public`.

The full constructor must **reuse the setters**, so a bad value can never get in — not even at the start:

```java
public Product(String code, String name, double price, int stock, String category) {
    this.code = code;
    setName(name);
    setPrice(price);
    restock(stock);
    setCategory(category);
    totalProducts++;
    this.id = totalProducts;
}
```

Now `new Product("P003", "Bag", -250.0, 3, "Bags")` has price `0.0`, not `-250.0`.

**DONE when** all 7 checks pass:

1. `setPrice` rejects `0`, `-5` and `100000.01`, and accepts `0.01` and `100000`
2. `setName` rejects `""` and `null`; `setCategory` rejects `null`
3. There is no `setStock`
4. `sell` returns `true`/`false` and never makes stock negative
5. `restock` is `public`
6. The constructor with price `-250` gives `0.0`
7. The constructor with stock `-3` gives `0`

**NOT STARTED** while there is no `setPrice` method.

### Task 3 — Encapsulate Shop and Date (`ShopDateTest`)

Files: `Shop.java` and `Date.java` in the model folder.

- `Shop`: make `name`, `items`, `count` `private`. Add `getName()` and `getCount()`.
  **No** `setCount` or `setItems`: only `addProduct` may change them. (If anyone could call `setCount(99)`, the shop would break.)
- `Date`: make `day`, `month`, `year` `private final` — a date never changes. Add `getDay()`, `getMonth()`, `getYear()`. Keep `toString()` as it is.

**DONE when** all 6 checks pass:

1. The 3 fields of `Shop` are `private`
2. The 3 fields of `Date` are `private final`
3. The 5 getters are `public` and correct
4. `Shop` has no setter
5. A 6th `addProduct` still returns `false`, and `getCount()` stays `5`
6. `new Date(7, 12, 2026).toString()` is `7/12/2026`

**NOT STARTED** while both `Shop.java` and `Date.java` are unchanged.

### Task 4 — A package-private helper class (`HelperTest`)

Create a **new file** `src/com/campus/shop/model/PriceChecker.java`. The class has **no `public`**:

```java
package com.campus.shop.model;

class PriceChecker {
    static final double MAX_PRICE = 100000;

    static boolean isValidPrice(double price) {
        return price > 0 && price <= MAX_PRICE;
    }
}
```

`Product` is in the same package, so it can use `PriceChecker`. Classes in other packages cannot even see it. Change `Product.setPrice` to use it instead of its own `if` test:

```java
public void setPrice(double price) {
    if (PriceChecker.isValidPrice(price)) {
        this.price = price;
    }
}
```

**Experiment (not checked):** in `Main`, add this line once and compile:

```java
PriceChecker.isValidPrice(5);
```

Read the error: `PriceChecker is not public in com.campus.shop.model; cannot be accessed from outside package`. That is package-private at work. Then **delete the line**.

**DONE when** all 5 checks pass:

1. The class is **not** `public`
2. `isValidPrice` is `static` and package-private (not `public`, not `private`)
3. It returns the right result for `0`, `0.01`, `100000`, `100000.01`
4. `Product.java` calls `PriceChecker.isValidPrice(`
5. `setPrice` still behaves as in Task 2

**NOT STARTED** while the file does not exist.

## Part B — Review and run

### Task 5 — REVIEW: write `Customer` from scratch (`ReviewTest`)

This task uses **everything from Lessons 1–5**. Create a new file `src/com/campus/shop/model/Customer.java`:

| Lesson | What `Customer` must have |
| --- | --- |
| 1 Class & object | fields `id` (int), `name`(String) and `points` (int); `public String toString()` → `C1 Somchai (120 pts)`; two customers keep separate points |
| 2 Constructors | `Customer(String name, int points)` and `Customer(String name)` that calls `this(name, 0)` |
| 3 static | a private static counter `totalCustomers`; `public static int getTotalCustomers()`; `public static final int MAX_POINTS = 1000`; `id` comes from the counter (1, 2, 3 …), and the short constructor counts **once** |
| 4 Packages | in package `com.campus.shop.model`; the class, both constructors and every method `Main` uses are `public` |
| 5 Encapsulation | all fields `private`; `id` and `name` `final`; getters `getId()`, `getName()`, `getPoints()`; **no** setters; `addPoints(int p)` ignores `p <= 0` and never goes above `MAX_POINTS`; `boolean usePoints(int p)` works only if `0 < p <= points`; the constructor **reuses `addPoints`**, so `new Customer("A", -50)` has `0` points and `new Customer("B", 5000)` has `1000` |

The test prints **one line per lesson**, for example `[Lesson 3] static .......... 2/4`, then the checks of that lesson. If a lesson is not full, go back to that lesson's slides.

**DONE when** all 5 lessons are full (17 checks).

**NOT STARTED** while the file does not exist.

### Task 6 — Main uses only the public API (`check-main.sh`)

Rewrite `src/com/campus/shop/app/Main.java`. `Main` is in another package, so it can use **only `public`** members. Import `Customer` too.

1. Create `p1` = `P001` Notebook `59.5`, stock `20`, `"Stationery"`; `p2` = `P002` Pen `15.0` (short constructor); `p3` = `P003` Bag **`-250.0`**, stock `3`, `"Bags"`.
2. Print how many products were created.
3. Print the Bag's price, fix it with `setPrice(250.0)`, then print it again.
4. Sell 25 notebooks, then 5 notebooks (print the result of each), then print the notebook stock.
5. Create the shop `Campus Store`, add `p1`–`p3`, and call `printSummary()`.
6. Create customers Somchai (`120` points) and Suda (short constructor). Give Suda `1500` points. Print both, then the number of customers.

**DONE when** the whole project compiles (also `StoreReport` and `PriceUtil`) and the output of `java -cp build com.campus.shop.app.Main` is exactly:

```
Products created: 3
Bag price: 0.0
Bag price: 250.0
Sold 25 notebooks: false
Sold 5 notebooks: true
Notebook stock: 15
Shop: Campus Store (3 products)
Total stock value: 1642.5 THB
C1 Somchai (120 pts)
C2 Suda (1000 pts)
Customers: 2
```

**NOT STARTED** while `Main.java` is unchanged.

---

## Common mistakes

- **A setter for every field.** Ask: *should anyone be allowed to set this?* `code`, `id` and `stock` must not have a setter.
- **A setter that does not check.** `setPrice(-5)` must be ignored. A setter that only does `this.price = price;` is no better than a public field.
- **The constructor writes the field directly** (`this.price = price;`). Then `new Product(..., -250.0, ...)` gets a bad price. Call the setter instead.
- **`final` field with no value in the constructor**, or a value given twice: `variable code might not have been initialized` / `cannot assign a value to final variable`. Give it a value exactly **once**, in the constructor.
- **Making a field `public` to fix "has private access".** Add a getter (or a behaviour method) instead.
- **Putting `public` on `PriceChecker`.** It is a helper for the model package only.
- **The short constructor of `Customer` counts twice** (it does `totalCustomers++` and also calls `this(...)`). Let `this(name, 0)` do all the work.
- **`totalCustomers` without `static`.** Then every customer has its own counter and every id is `1`.
