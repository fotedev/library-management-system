# نظام إدارة مكتبة (Library Management System)

مشروع مادة **OOP Project 1 – 2027**، كلية الحاسبات والمعلومات.

برنامج سطح مكتب بـ **Java Swing** بيدير مكتبة: يضيف كتب ومجلات، يعيرها لأعضاء، يرجّعها، ويحسب غرامة التأخير.
والمشروع بيوضح الأربع مبادئ المطلوبة: Abstraction، Inheritance، Encapsulation، Polymorphism.

---

## ١. المتطلبات

- **JDK 11 أو أحدث** (JDK مش JRE، لأننا محتاجين `javac`).

اتأكد إن الاتنين شغالين:

```bash
java -version
javac -version
```

لو `java` شغال و`javac` مش موجود، يبقى عندك JRE بس ونزّل JDK.

---

## ٢. طريقة التشغيل

### أسهل طريقة: السكربت الجاهز

- **ويندوز:** دوس دبل كليك على `run.bat`.
- **لينكس / ماك:** في التيرمنال:

```bash
chmod +x run.sh
./run.sh
```

### يدوي

من جوه فولدر المشروع:

**ويندوز (CMD):**

```bat
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
java -cp out library.Main
```

**لينكس / ماك:**

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out library.Main
```

---

## ٣. تشغيل الاختبار

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src test -name "*.java")
java -cp out library.test.LibraryTest
```

الاختبار بيضيف كتاب، يعيره، يرجّعه متأخر ٥ أيام، ويتأكد إن الغرامة ٢٥ جنيه، وبيكرر نفس الحكاية مع مجلة (بتطلع ٥٠ جنيه) عشان يبان إن كل نوع ليه حسابه.
آخر سطر بيطبع عدد اللي عدّى واللي فشل. لو كله تمام هتلاقي `FAILED: 0`.

---

## ٤. شكل البرنامج

- فوق: خانة بحث (بالعنوان أو المؤلف أو الكود) وزرار **Search** وزرار **Show all**.
- شمال: قائمة العناصر، وكل سطر بيوضح النوع والعنوان والحالة (available / borrowed).
- يمين: تفاصيل العنصر اللي مختاره.
- تحت: الأزرار **Add Book**، **Add Magazine**، **Borrow**، **Return**، **All loans**.
- تحت خالص: شريط حالة فيه عدد العناصر، المتاح، المستعار، وإجمالي الغرامات المحصّلة.

الواجهة بالإنجليزي لأن المادة والامتحان إنجليزي، والشرح هنا بالعربي.

---

## ٥. ملفات المشروع

| الملف | بيعمل إيه |
|---|---|
| `src/library/Main.java` | نقطة البداية، بيفتح النافذة، وفيه ٥ عناصر تجريبية |
| `src/library/model/LibraryItem.java` | الكلاس المجرّد اللي بيحدد شكل أي عنصر في المكتبة |
| `src/library/model/Book.java` | الكتاب، وارث من `LibraryItem` |
| `src/library/model/Magazine.java` | المجلة، وارثة من `LibraryItem` |
| `src/library/model/Loan.java` | عملية استعارة واحدة (مين، إمتى، وإمتى ترجّع) |
| `src/library/service/Library.java` | المنطق كله: إضافة، استعارة، إرجاع، بحث، حساب الغرامات |
| `src/library/ui/MainFrame.java` | النافذة والأزرار والجداول وحوارات الإدخال |
| `test/library/test/LibraryTest.java` | اختبار جاهز من غير أي مكتبات خارجية |
| `docs/OOP-Principles-AR.md` | شرح المبادئ الأربعة وإجابات جاهزة لو الدكتور سأل |
| `run.bat` / `run.sh` | تشغيل بضغطة واحدة على ويندوز / لينكس |

---

## ٦. كل مطلوب فين في الكود

| المطلوب في الـ PDF | فين بالظبط | إزاي |
|---|---|---|
| **Abstraction** | `model/LibraryItem.java` سطر ١٢ (الكلاس)، سطر ٩٣ (`getDetails`)، سطر ٩٩ (`calculateLateFee`) | كلاس `abstract` فيه ميثودز `abstract`: بيقول *إيه* اللي أي عنصر لازم يعمله، وبيسيب *إزاي* لكل نوع |
| **Inheritance** | `model/Book.java` سطر ٧، `model/Magazine.java` سطر ٨ | `extends LibraryItem`، وبيرثوا الـ id والعنوان والمؤلف والسنة وكل الـ getters/setters، وبيعيدوا كتابة الميثودز المجرّدة |
| **Encapsulation** | `model/LibraryItem.java` سطر ١٦ (الحقول `private`) وسطر ٤٧ (`setTitle`) | كل البيانات `private`، والوصول بس من خلال getters/setters، والـ setter بيرفض القيم الغلط (عنوان فاضي، سنة مستحيلة) |
| **Polymorphism** | `model/Loan.java` سطر ٨٦–٨٧، `service/Library.java` سطر ١٩، `ui/MainFrame.java` سطر ٣٢ و١٣٥ | `Loan` بتحمل `LibraryItem` وبس، والنداء `item.calculateLateFee(...)` بينفّذ نسخة الكتاب أو المجلة حسب الكائن الحقيقي. والقائمة `JList<LibraryItem>` بترسم النوعين مع بعض |
| **إضافة كتب** | `ui/MainFrame.java` سطر ١٦٥ + `service/Library.java` سطر ٢٣ | زرار Add Book بيفتح فورم، وبعد التحقق بينادي `library.addItem(...)` |
| **استعارة** | `service/Library.java` سطر ٦٤ + `ui/MainFrame.java` سطر ٢٤٤ | بيتأكد إن العنصر متاح، بيعمل `Loan`، بيحسب تاريخ الإرجاع من `getLoanDays()` |
| **إرجاع** | `service/Library.java` سطر ٧٨ + `ui/MainFrame.java` سطر ٢٩٦ | بيقفل الـ Loan، بيرجّع العنصر متاح، وبيحسب الأيام المتأخرة |
| **حساب الغرامة** | `model/Book.java` سطر ٦٤، `model/Magazine.java` سطر ٦٨ | الكتاب ٥ جنيه/يوم بعد ١٤ يوم، والمجلة ١٠ جنيه/يوم بعد ٣ أيام |
| **مكوّنات الواجهة المطلوبة** | `ui/MainFrame.java` | `JFrame` (النافذة)، `JList` (قائمة العناصر)، `JButton` (الأزرار)، `JOptionPane` (كل الحوارات) |

---

## ٧. قواعد الغرامة

| النوع | مدة الإعارة | الغرامة بعد المدة |
|---|---|---|
| Book | ١٤ يوم | ٥ جنيه عن كل يوم تأخير |
| Magazine | ٣ أيام | ١٠ جنيه عن كل يوم تأخير |

الحساب: `daysLate × FEE_PER_DAY`، ولو رجّع في الميعاد الغرامة صفر.
مثال: كتاب رجع متأخر ٦ أيام = ٦ × ٥ = ٣٠ جنيه.

---

## ٨. ملاحظات

- في الـ PDF اسم الميثود مكتوب `calculatelatefee` بحروف صغيرة. في الكود مكتوبة `calculateLateFee` بالطريقة المعتادة في جافا (camelCase)، ونفس الحاجة في `getDetails`. لو الدكتور بيحب الاسم حرفيًا، غيّر الاسم في `LibraryItem` والـ override في `Book` و`Magazine`.
- فيه ٥ عناصر تجريبية في `Main.addSampleData` (سطر ٤٩) عشان الشاشة متبقاش فاضية وقت العرض. امسح النداء في سطر ٢٣ لو عايز تبدأ فاضي.
- البيانات في الذاكرة بس، مش بتتحفظ على القرص، لأن المطلوب مش قاعدة بيانات.
- المشروع متجمّع ومتجرّب: الكومبايل نضيف من غير تحذيرات، والاختبار ٢٩ فحص كلهم ناجحين.
