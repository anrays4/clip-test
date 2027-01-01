<div align="center">

# EasyMeto

**محیط محلی طراحی، اجرا و مقایسهٔ الگوریتم‌های بهینه‌سازی و انتخاب ویژگی**

![Version](https://img.shields.io/badge/version-0.5.0-2563eb)
![Python](https://img.shields.io/badge/Python-3.11-3776AB?logo=python&logoColor=white)
![React](https://img.shields.io/badge/React-TypeScript-20232a?logo=react)
![SQLite](https://img.shields.io/badge/storage-SQLite-003B57?logo=sqlite)
![CUDA](https://img.shields.io/badge/CUDA-optional-76B900?logo=nvidia&logoColor=white)

[نصب](#install) · [اولین آزمایش](#quickstart) · [دیتاست](#datasets) · [الگوریتم اختصاصی](#algorithms) · [تابع انتقال](#transfers) · [توسعه](#development)

</div>

EasyMeto به شما اجازه می‌دهد یک الگوریتم را در پایتون بنویسید و بدون ساخت رابط کاربری یا کدنویسی برای گزارش‌گیری، آن را روی توابع معیار و مسائل انتخاب ویژگی اجرا کنید. موتور آزمایش، بودجهٔ ارزیابی، تکرارها، ثبت بهترین جواب و ذخیرهٔ نتایج را مدیریت می‌کند. رابط برنامه در مرورگر باز می‌شود و پردازش و ذخیره‌سازی داده‌ها روی رایانهٔ خودتان انجام می‌شود.

> **دامنهٔ نسخهٔ ۰٫۵٫۰:** کمینه‌سازی تک‌هدفه با بردار پیوسته و کران‌های مشترک برای همهٔ ابعاد. در انتخاب ویژگی، یک تابع انتقال بردار پیوسته را به ماسک دودویی تبدیل می‌کند. بنابراین می‌توانید یک بهینه‌ساز را بدون بازنویسی در هر دو نوع مسئله به کار ببرید.

## فهرست راهنما

- [امکانات و معماری](#overview)
- [نصب، اجرا و به‌روزرسانی](#install)
- [اولین آزمایش و تنظیم اجرای موازی](#quickstart)
- [توابع معیار و دامنه‌ها](#benchmarks)
- [افزودن دیتاست و تبدیل CSV به MAT](#datasets)
- [انتخاب ویژگی، طبقه‌بندها و اعتبارسنجی](#selection)
- [ساخت و آزمون الگوریتم اختصاصی](#algorithms)
- [ساخت و آزمون تابع انتقال](#transfers)
- [تحلیل، نمودار و خروجی](#reports)
- [پایگاه داده، پشتیبان‌گیری و انتقال پروژه](#storage)
- [توسعه، تست و مشارکت](#development)
- [رفع اشکال](#troubleshooting) · [منابع و استناد](#references)

<a id="overview"></a>
## امکانات و معماری

| بخش | کاربرد |
|---|---|
| طراحی آزمایش | انتخاب چند تابع و الگوریتم، جست‌وجو و مرتب‌سازی الگوریتم‌ها، تنظیم پارامترها و بودجه |
| بهینه‌سازها | `PSO` و `Random Search` همراه پروژه؛ امکان افزودن افزونهٔ پایتون |
| بنچمارک‌ها | ۱۳ تابع کلاسیک و مجموعه‌های CEC 2017، CEC 2019 و CEC 2022 |
| انتخاب ویژگی | طبقه‌بندهای قابل تنظیم، توابع انتقال پارامتری، Hold-out و Nested CV |
| Library | مرور توابع، فرمول‌ها، نمودارهای مرجع و مشخصات دیتاست‌ها |
| History | بازکردن آزمایش‌های ذخیره‌شده و بررسی نتایج اجراها |
| Analysis & charts | جدول مقایسه، رتبه‌بندی، منحنی همگرایی و خروجی‌های پژوهشی |
| Settings | تنظیم ظاهر، رنگ‌ها و ترجیحات نمودارها |

```mermaid
flowchart TD
    UI[React + TypeScript] <--> API[preview.py]
    API <--> Store[store.py]
    Store <--> DB[(experiments.sqlite3)]
    Store --> Worker[science/worker.py]
    Worker --> Plugin[Algorithm plugin]
    Plugin --> Eval[problem.evaluate]
    Eval --> Bench[Classical / CEC]
    Eval --> Transfer[Transfer function]
    Transfer --> Mask[Binary mask]
    Mask --> Model[Classifier + validation]
    Data[(datasets/*.mat)] --> Model
```

رابط کاربری تنظیمات را می‌گیرد، لایهٔ مدیریت آزمایش کارها را بین پردازش‌ها تقسیم می‌کند و هر Worker افزونهٔ انتخاب‌شده را اجرا می‌کند. افزونه برای محاسبهٔ هزینه فقط `problem.evaluate()` را صدا می‌زند؛ لازم نیست مستقیماً با SQLite، فایل‌های MAT یا رابط کاربری کار کند.

<a id="install"></a>
## نصب و اجرا

### پیش‌نیازها

| ابزار | زمان نیاز |
|---|---|
| [Python 3.11](https://www.python.org/downloads/) نسخهٔ ۶۴ بیتی | اجرای موتور محاسبات و سرور محلی |
| مرورگر به‌روز | استفاده از رابط کاربری |
| اینترنت | دریافت وابستگی‌ها در نصب اولیه یا به‌روزرسانی |
| [Node.js](https://nodejs.org/) نسخهٔ 22.12 یا جدیدتر و npm | فقط برای ساخت رابط یا زمانی که `dist/` موجود نیست |
| [PyTorch](https://pytorch.org/get-started/locally/) سازگار با CUDA | اختیاری؛ برای KNN روی GPU انویدیا |

برای اجرای نسخه‌ای که `dist/index.html` دارد، نصب Node.js، Rust، MATLAB یا سرور جداگانهٔ پایگاه داده لازم نیست.

### روش پیشنهادی در ویندوز

1. پایتون را نصب و گزینهٔ **Add Python to PATH** را فعال کنید.
2. نسخهٔ کامل پروژه را در پوشه‌ای قابل‌نوشتن مانند `C:\Projects\EasyMeto` استخراج کنید. برنامه را از داخل ZIP اجرا نکنید.
3. فایل [`Start-Windows.bat`](Start-Windows.bat) را اجرا کنید. اسکریپت محیط مجازی `.venv` را می‌سازد، وابستگی‌ها را نصب و سرور را اجرا می‌کند.
4. اگر مرورگر خودکار باز نشد، نشانی چاپ‌شده در پنجرهٔ فرمان را باز کنید.
5. تا پایان آزمایش، پنجرهٔ فرمان را باز نگه دارید. برای خروج پس از پایان پردازش‌ها `Ctrl+C` بزنید.

> هم‌زمان فقط یک نمونه از برنامه را روی یک پوشهٔ پروژه اجرا کنید. بستن تب مرورگر لزوماً سرور محلی را متوقف نمی‌کند.

<details>
<summary><strong>نصب دستی در Windows PowerShell</strong></summary>

از پوشه‌ای که `preview.py` در آن است اجرا کنید:

```powershell
py -3.11 -m venv .venv
.\.venv\Scripts\python.exe -m pip install -r requirements.txt
.\.venv\Scripts\python.exe -c "import scipy, opfunu, pkg_resources; print('Ready')"
.\.venv\Scripts\python.exe preview.py
```

اجرای مستقیم مفسر محیط مجازی به تغییر سیاست اجرای اسکریپت‌های PowerShell نیازی ندارد.

</details>

<details>
<summary><strong>نصب دستی در Linux و macOS</strong></summary>

```bash
python3.11 -m venv .venv
source .venv/bin/activate
python -m pip install -r requirements.txt
python -c "import scipy, opfunu, pkg_resources; print('Ready')"
python preview.py
```

اگر ساخت محیط مجازی در توزیع لینوکس شما فعال نیست، بستهٔ `venv` مربوط به نسخهٔ پایتون را با مدیر بستهٔ سیستم نصب کنید. در اجراهای بعدی کافی است محیط را فعال و `python preview.py` را اجرا کنید.

</details>

<details>
<summary><strong>فعال‌سازی اختیاری CUDA برای KNN</strong></summary>

ابتدا نصب معمول را کامل کنید و برنامه را ببندید. از [راهنمای رسمی PyTorch](https://pytorch.org/get-started/locally/) دستور سازگار با سیستم‌عامل، کارت گرافیک و درایور خود را بگیرید. دستور را در همان `.venv` اجرا کنید؛ در ویندوز به جای `pip` از `.\.venv\Scripts\python.exe -m pip` استفاده کنید.

```powershell
.\.venv\Scripts\python.exe -c "import torch; print(torch.__version__); print(torch.cuda.is_available())"
```

اگر خروجی آخر `True` بود، برنامه را دوباره باز کنید، طبقه‌بند **KNN** و دستگاه **GPU · CUDA** را انتخاب کنید و تعداد پردازش‌ها را روی یک قرار دهید. اگر CUDA در دسترس نیست یا از طبقه‌بند دیگری استفاده می‌کنید، **CPU** را انتخاب کنید.

CUDA فقط مسیر محاسباتی KNN را شتاب می‌دهد، نه کل بهینه‌ساز را. روی داده‌های کوچک هزینهٔ انتقال داده می‌تواند از صرفه‌جویی محاسباتی بیشتر باشد. اختلاف دقت عددی و نحوهٔ شکستن تساوی فاصله‌ها نیز ممکن است خروجی CPU و GPU را متفاوت کند.

</details>

### به‌روزرسانی با پچ

پچ جایگزین نسخهٔ کامل نیست. ابتدا سازگاری نسخهٔ پایه را بررسی، برنامه را متوقف و از داده‌ها [پشتیبان](#storage) تهیه کنید. محتویات پوشهٔ `EasyMeto` در پچ را روی پوشهٔ فعلی **ادغام** کنید؛ پوشهٔ قدیمی را حذف نکنید. اگر پچ شامل `dist/` ساخته‌شده است، ساخت مجدد رابط لازم نیست. پس از راه‌اندازی، برای تازه‌سازی فایل‌های مرورگر `Ctrl+F5` بزنید.

<a id="quickstart"></a>
## اولین آزمایش: مقایسهٔ PSO و جست‌وجوی تصادفی

برای اطمینان از نصب، ابتدا یک آزمایش کوچک روی CPU اجرا کنید. این تنظیمات برای بررسی عملکرد برنامه‌اند، نه نتیجه‌گیری دربارهٔ برتری یک الگوریتم.

| تنظیم | مقدار پیشنهادی |
|---|---|
| نام آزمایش | `classical-demo-01` |
| مجموعه | `Classical` |
| توابع | `Sphere` و `Rastrigin` |
| الگوریتم‌ها | `PSO` و `Random Search` با پارامترهای پیش‌فرض |
| Dimension | `10` |
| Evaluation budget | `500` |
| Runs | `3` |
| Workers | `2` |
| Parallel mode | `By run` |
| Seed | `42` |

1. نامی یکتا وارد کنید و مجموعه و توابع را انتخاب کنید.
2. نام یا شناسهٔ الگوریتم را جست‌وجو کنید. برای دیدن پارامترها روی الگوریتم انتخاب‌شده کلیک کنید.
3. بودجه، تکرارها و Seed را تنظیم و **Run experiment** را بزنید.
4. پس از اتمام، آزمایش را از **History** باز کنید. در **Analysis & charts** بین دو تابع جابه‌جا شوید و جدول و نمودار را بررسی کنید.

در این مثال `۲ تابع × ۲ الگوریتم × ۳ تکرار = ۱۲ اجرا` انجام می‌شود. اگر همهٔ اجراها کامل شوند، در مجموع `۶۰۰۰` ارزیابی تابع هدف خواهید داشت. **بودجه تعداد ارزیابی‌هاست، نه تعداد نسل‌ها.** تولید و ارزیابی جمعیت اولیه نیز از همان بودجه مصرف می‌کند.

### انتخاب روش موازی‌سازی

- **By run:** اجراهای مستقل بین پردازش‌ها توزیع می‌شوند. برای یک الگوریتم با تکرارهای زیاد مناسب است.
- **By algorithm:** کارها بر اساس الگوریتم گروه‌بندی می‌شوند. اگر زمان الگوریتم‌ها متفاوت باشد، بعضی پردازش‌ها زودتر تمام می‌شوند.
- **داخل الگوریتم:** ارزیابی‌ها باید ترتیبی باشند. در `optimize` برای فراخوانی `evaluate`، Thread Pool یا Process Pool دیگری نسازید.

برای آزمایش‌های سنگین ابتدا یک اجرای کوتاه را زمان‌گیری کنید. به‌خصوص در Nested CV، یک ارزیابی ماسک می‌تواند به چند بار آموزش مدل نیاز داشته باشد.

<a id="benchmarks"></a>
## توابع معیار و دامنه‌ها

| مجموعه | شناسه‌ها در موتور | ابعاد پشتیبانی‌شده |
|---|---|---|
| Classical | نام تابع | ۱ تا ۱۰۰؛ حداقل ۲ برای Rosenbrock |
| CEC 2017 | `2017-F1` تا `2017-F29` | ۱۰، ۳۰، ۵۰، ۱۰۰ |
| CEC 2019 | `2019-F1` تا `2019-F10` | به‌ترتیب برای سه تابع اول ۹، ۱۶، ۱۸؛ برای بقیه ۱۰ |
| CEC 2022 | `F1` تا `F12` | ۱۰ یا ۲۰ |

<details>
<summary><strong>دامنهٔ پیش‌فرض ۱۳ تابع کلاسیک</strong></summary>

| تابع | LB | UB |
|---|---:|---:|
| Sphere | -100 | 100 |
| Rastrigin | -5.12 | 5.12 |
| Ackley | -32.768 | 32.768 |
| Griewank | -600 | 600 |
| Rosenbrock | -30 | 30 |
| Schwefel 2.26 | -500 | 500 |
| Schwefel 2.22 | -10 | 10 |
| Schwefel 1.2 | -100 | 100 |
| Schwefel 2.21 | -100 | 100 |
| Step | -100 | 100 |
| Zakharov | -5 | 10 |
| Levy | -10 | 10 |
| Sum squares | -10 | 10 |

</details>

با **Use custom LB / UB** می‌توانید کران مشترک همهٔ ابعاد را تغییر دهید. شرط `LB < UB` الزامی است. برای بازگرداندن دامنهٔ اصلی، **Restore benchmark bounds** را بزنید. تغییر دامنه می‌تواند جواب بهینه را از فضای جست‌وجو خارج کند؛ کران‌های سفارشی را در گزارش ذکر کنید.

در **Library** نمودار سطح یک برش دوبعدی است. برای نمایش توابع چندبعدی CEC، مختصات باقی‌مانده صفر در نظر گرفته می‌شوند. کمینهٔ قابل مشاهده روی این برش لزوماً کمینهٔ سراسری تابع نیست.

> پیاده‌سازی CEC از `opfunu==1.0.4` استفاده می‌کند. شناسه‌ها و ابعاد جدول به [رجیستری همین نسخه](science/benchmarks.py) مربوط‌اند. پیش از انتشار علمی، تطابق شمارهٔ تابع، داده‌های انتقال و چرخش، مقدار بهینه، بودجه و پروتکل ارزیابی را با مرجع اصلی بررسی کنید.

<a id="datasets"></a>
## افزودن دیتاست شخصی

**دیتاست ورودی** و **پایگاه دادهٔ برنامه** دو چیز متفاوت‌اند. برای افزودن دادهٔ پژوهشی یک فایل `.mat` وارد کنید؛ نیازی به ساخت جدول SQL یا تغییر `experiments.sqlite3` نیست.

### قرارداد فایل ورودی

| مشخصه | مقدار قابل قبول |
|---|---|
| قالب | MATLAB MAT نسخهٔ ۴ تا ۷٫۲؛ نه HDF5/v7.3 |
| نام متغیرها | `X` و `Y`، یا `X` و `y`، یا `feat` و `label` |
| ویژگی‌ها | ماتریس عددی متراکم `X` با شکل `(n_samples, n_features)` |
| برچسب‌ها | بردار عددی سطری یا ستونی؛ دقیقاً یک برچسب برای هر نمونه |
| تعداد کلاس‌ها | ۲ تا ۲۵۶ کلاس، حداقل ۳ نمونه در هر کلاس |
| مقادیر | متناهی؛ بدون `NaN`، `Inf`، متن یا ماتریس تنک |

هر **سطر** یک نمونه و هر **ستون** یک ویژگی است. شناسهٔ فرد، برچسب هدف و ستون‌هایی را که پاسخ را افشا می‌کنند در `X` قرار ندهید. حداقل تعداد نمونه برای پذیرش فایل، لزوماً برای تعداد Fold یا همسایهٔ دلخواه شما کافی نیست.

### واردکردن از رابط برنامه

1. در **Problem type** گزینهٔ **Feature selection** را انتخاب کنید.
2. برای تست اولیه، [`examples/Signal24.mat`](examples/Signal24.mat) را وارد کنید. این دادهٔ مصنوعی ۱۸۰ نمونه، ۲۴ ویژگی و دو کلاس دارد.
3. تعداد نمونه‌ها، ویژگی‌ها و کلاس‌ها را با فایل اصلی تطبیق دهید و اطلاعات دیتاست را در **Library** بررسی کنید.
4. برای آزمایش بعدی، دیتاست ثبت‌شده را از فهرست انتخاب کنید. کپی دستی فایل در `datasets/` جایگزین فرایند ورود و ثبت نیست.

### مثال ۱: ساخت MAT در Python

کد زیر با وابستگی‌های پروژه اجرا می‌شود. خروجی یک دیتاست نمونهٔ قابل‌ورود است:

```python
from scipy.io import savemat
from sklearn.datasets import load_iris

X, y = load_iris(return_X_y=True)
assert X.shape[0] == y.size
savemat('iris.mat', {'X': X, 'Y': y.reshape(-1, 1)}, format='5')
print(X.shape, y.shape)  # (150, 4) (150,)
```

### مثال ۲: تبدیل CSV به MAT بدون نصب pandas

فرض کنید `samples.csv` یک ردیف عنوان دارد، ستون آخر برچسب عددی است و بقیهٔ ستون‌ها ویژگی‌های عددی‌اند. ورود مستقیم CSV پشتیبانی نمی‌شود؛ ابتدا آن را تبدیل کنید:

```python
import numpy as np
from scipy.io import savemat

rows = np.loadtxt('samples.csv', delimiter=',', skiprows=1, ndmin=2)
if rows.shape[1] < 2 or not np.isfinite(rows).all():
    raise ValueError('Expected finite features and a numeric label column')

X, Y = rows[:, :-1], rows[:, -1:]
classes, counts = np.unique(Y, return_counts=True)
if not 2 <= classes.size <= 256 or counts.min() < 3:
    raise ValueError('Check class counts')

savemat('samples.mat', {'X': X, 'Y': Y}, do_compression=True)
print('Samples:', X.shape[0], 'Features:', X.shape[1])
print('Class counts:', dict(zip(classes, counts)))
```

اگر برچسب‌ها متنی‌اند، پیش از این مرحله آن‌ها را به کد عددی تبدیل کنید و نگاشت کد به نام کلاس را جداگانه نگه دارید. برای دادهٔ بدون عنوان، `skiprows=1` را حذف کنید.

### مثال ۳: ذخیره در MATLAB

```matlab
% X: samples by features; Y: one numeric label per sample
Y = Y(:);
assert(size(X, 1) == numel(Y));
assert(all(isfinite(X(:))) && all(isfinite(Y)));
save('my_dataset.mat', 'X', 'Y', '-v7');
```

### اعتبارسنجی قبل از ورود

از ریشهٔ پروژه و در محیط مجازی، همان تابعی را اجرا کنید که برنامه برای خواندن MAT به کار می‌برد:

```python
from pathlib import Path
from science.features import decode

X, y, labels = decode(Path('my_dataset.mat').read_bytes())
print('Shape:', X.shape, 'Labels:', labels, 'Samples:', y.size)
```

این کد فایل را بررسی می‌کند؛ آن را در Library ثبت نمی‌کند. فقط فایل‌های قابل‌اعتماد را وارد کنید.

<a id="selection"></a>
## انتخاب ویژگی

هر مختصات بردار بهینه‌ساز نمایندهٔ یک ویژگی است. تابع انتقال برای تبدیل بردار به ماسک دودویی استفاده می‌شود؛ مقدار `1` یعنی ویژگی انتخاب شده است. اگر همهٔ بیت‌ها صفر شوند، موتور یک ویژگی تصادفی را فعال می‌کند. شمارهٔ ویژگی‌ها در گزارش از **۱** شروع می‌شود.

### اجرای نمونه

برای شروع، `Signal24.mat`، تابع `S1`، کران‌های `[-1, 1]`، طبقه‌بند KNN با ۵ همسایه، `alpha=0.99`، بودجهٔ ۵۰، سه تکرار و `seed=42` را انتخاب کنید. تنظیمات **Classifier** و **Split** را با **Save settings** ذخیره کنید.

### تابع هزینه

$$
J(m)=\alpha\left(1-A_{\mathrm{search}}(m)\right)+(1-\alpha)\frac{\lVert m\rVert_0}{d}
$$

- $m$ ماسک دودویی و $d$ تعداد کل ویژگی‌هاست.
- $A_{\mathrm{search}}$ دقت مورد استفاده هنگام جست‌وجو، در بازهٔ صفر تا یک است.
- $\lVert m\rVert_0$ تعداد ویژگی‌های انتخاب‌شده است.
- افزایش $\alpha$ وزن خطای طبقه‌بندی را بیشتر می‌کند. هدف، **کمینه‌کردن** $J$ است.

مثلاً برای دقت جست‌وجوی `0.90`، انتخاب ۶ ویژگی از ۲۴ و `alpha=0.99`، هزینه برابر `0.1015` می‌شود. این عدد نه دقت آزمون است و نه درصد خطای آزمون.

### طبقه‌بندها و روش ارزیابی

مدل‌های موجود عبارت‌اند از **KNN، SVM، Decision Tree، Random Forest، Extra Trees، Logistic Regression** و **Gaussian Naive Bayes**. داده به‌صورت خام به مدل می‌رسد. گزینهٔ `gamma=scale` در SVM به معنای استانداردسازی ستون‌های ورودی نیست.

| روش | امتیاز حین جست‌وجو | ارزیابی نهایی |
|---|---|---|
| Hold-out | دقت روی همان دادهٔ آموزش | دادهٔ آزمون کنارگذاشته‌شده؛ پیش‌فرض ۲۰٪ |
| Nested Cross-Validation | میانگین دقت اعتبارسنجی داخلی | بخش آزمون بیرونی؛ پیش‌فرض ۵ Fold بیرونی و ۳ Fold داخلی |

> [!IMPORTANT]
> در Hold-out، امتیاز جست‌وجو به‌ویژه برای KNN می‌تواند خوش‌بینانه باشد، زیرا نمونهٔ آموزشی ممکن است همسایهٔ خودش باشد. برای مقایسهٔ پژوهشی، Nested CV را در نظر بگیرید و از نتایج آزمون برای انتخاب پارامترها استفاده نکنید.

تقسیم داده با Seed و شمارهٔ تکرار بین الگوریتم‌ها مشترک است. در Hold-out ابتدا تقسیم طبقه‌بندی‌شده امتحان می‌شود و در صورت ناممکن بودن، تقسیم تصادفی ساده انجام می‌گیرد. در Nested CV هر Fold بیرونی یک جست‌وجوی مستقل با بودجهٔ کامل دارد. برای مثال، ۳ تکرار با ۵ Fold بیرونی یعنی ۱۵ جست‌وجو به‌ازای هر الگوریتم و پیکربندی، نه ۳ جست‌وجو.

اگر پیش‌پردازش به تخمین آماره از داده نیاز دارد، آن را فقط روی بخش آموزش هر تقسیم برازش کنید. استانداردسازی یا انتخاب ویژگی روی کل فایل پیش از تقسیم می‌تواند اطلاعات آزمون را وارد فرایند آموزش کند.

<a id="algorithms"></a>
## توسعهٔ الگوریتم اختصاصی

> [!WARNING]
> افزونه‌ها کد پایتون را با سطح دسترسی کاربر و بدون Sandbox اجرا می‌کنند. پیش از قرار دادن افزونه در پروژه، تمام کد آن را بررسی کنید. فایل ناشناس را حتی برای مشاهدهٔ مشخصات آن وارد پوشهٔ افزونه‌ها نکنید.

برای افزودن بهینه‌ساز، یک پوشه با دو فایل بسازید. مثال زیر یک جست‌وجوی محلی تک‌جوابی با گام گاوسی و شروع مجدد تصادفی است. این نمونه برای توضیح قرارداد افزونه نوشته شده و پیاده‌سازی تأییدشدهٔ یک مقاله نیست.

```text
science/algorithms/
├── pso/
├── random_search/
└── gaussian_walk/
    ├── manifest.json
    └── algorithm.py
```

### ۱. تعریف مشخصات و پارامترها

**`science/algorithms/gaussian_walk/manifest.json`**

```json
{
  "id": "gaussian_walk",
  "name": "Gaussian Walk",
  "version": "1.0.0",
  "domain": "continuous",
  "parameters": {
    "sigma": [0.10, 0.01, 1.00, 0.01],
    "restart": [0.05, 0.00, 1.00, 0.01]
  }
}
```

هر پارامتر به ترتیب `[default, minimum, maximum, step]` تعریف می‌شود. مثلاً `sigma` سهمی از عرض دامنه است؛ با مقدار `0.10` و دامنهٔ `[-5, 5]`، انحراف معیار گام برابر `1` خواهد بود.

- شناسه باید یکتا، مطابق `[a-z][a-z0-9_]{0,47}` و غیر از `constructor` باشد.
- `name` و `version` الزامی‌اند. در این نسخه `domain` باید `continuous` باشد، حتی اگر از الگوریتم برای انتخاب ویژگی استفاده می‌کنید.
- پارامترها عددی و متناهی‌اند. گام باید مثبت باشد و مقدار پیش‌فرض و مقدار انتخاب‌شده روی شبکهٔ `minimum + k × step` قرار گیرند.
- برای الگوریتم بدون پارامتر از `"parameters": {}` استفاده کنید. JSON از توضیح داخل فایل و ویرگول اضافه پشتیبانی نمی‌کند.

### ۲. پیاده‌سازی بهینه‌ساز

**`science/algorithms/gaussian_walk/algorithm.py`**

```python
def optimize(problem, params, rng):
    """Greedy Gaussian search with occasional random restarts."""
    lo, hi = problem.low, problem.high
    dim = problem.dimension
    scale = params['sigma'] * (hi - lo)

    def sample():
        return [rng.uniform(lo, hi) for _ in range(dim)]

    # Keep a stable identity for stateful binary mappings.
    objective = getattr(problem, 'objective', None)
    if hasattr(objective, 'agent'):
        objective.agent = 0

    current = sample()
    score = problem.evaluate(current)

    while problem.remaining:
        restart = rng.random() < params['restart']
        if restart:
            candidate = sample()
        else:
            candidate = [
                min(hi, max(lo, value + rng.gauss(0.0, scale)))
                for value in current
            ]

        cost = problem.evaluate(candidate)
        if restart or cost < score:
            current, score = candidate, cost
```

در شروع مجدد ممکن است جواب جاری بدتر شود؛ بهترین جواب کل اجرا از دست نمی‌رود، چون موتور آن را مستقل از متغیر `current` نگه می‌دارد.

### ۳. قرارداد `optimize(problem, params, rng)`

| عضو | وظیفه |
|---|---|
| `problem.dimension` | طول دقیق بردار ورودی |
| `problem.low` و `problem.high` | کران پایین و بالا، شامل خود دو کران |
| `problem.budget` | تعداد کل ارزیابی‌های مجاز |
| `problem.remaining` | تعداد ارزیابی‌های باقی‌مانده |
| `problem.evaluate(x)` | محاسبهٔ هزینه، مصرف یک ارزیابی و ثبت بهترین جواب |
| `params` | دیکشنری پارامترهای اعتبارسنجی‌شدهٔ همان اجرا |
| `rng` | نمونهٔ `random.Random` با Seed تعیین‌شده توسط موتور |

مقدار بازگشتی `optimize` معیار نتیجه نیست. بودجه را دقیقاً مصرف کنید، تابع هدف را مستقیماً فراخوانی نکنید و به‌جای مولد تصادفی سراسری از `rng` استفاده کنید. برای ثبت رویدادهای اشکال‌زدایی از `stderr` استفاده کنید؛ `stdout` مسیر ارتباط JSON پردازش است.

برای الگوریتم جمعیتی، ممکن است بودجه وسط نسل تمام شود. پیش از هر ارزیابی بودجه را بررسی کنید. برای نگاشت‌های دارای حافظه، هر عامل باید در نسل‌های مختلف شناسهٔ ثابتی داشته باشد:

```python
for agent_id, vector in population:
    if not problem.remaining:
        return
    objective = getattr(problem, 'objective', None)
    if hasattr(objective, 'agent'):
        objective.agent = agent_id
    fitness = problem.evaluate(vector)
    # Update this agent's state here.
```

در این قطعه `population` شامل زوج‌های `(agent_id, vector)` است. اگر جمعیت را مرتب می‌کنید، شناسه را همراه عامل جابه‌جا کنید؛ شمارهٔ ردیف پس از مرتب‌سازی هویت عامل نیست. برای نمونهٔ کامل، [پیاده‌سازی PSO](science/algorithms/pso/algorithm.py) را ببینید.

### ۴. آزمون مستقل افزونه

پس از ذخیرهٔ دو فایل، کد زیر را از ریشهٔ پروژه و داخل محیط مجازی اجرا کنید:

```python
import math
import random
import runpy
from science.worker import CATALOG, WARNINGS, Problem, check_params

assert 'gaussian_walk' in CATALOG, WARNINGS
meta, source = CATALOG['gaussian_walk']
params = {key: rule[0] for key, rule in meta['parameters'].items()}
check_params(meta['id'], params)
optimize = runpy.run_path(str(source))['optimize']


def trial():
    p = Problem('Sphere', dimension=5, budget=37)
    optimize(p, params.copy(), random.Random(42))
    assert p.remaining == 0 and p.count == 37
    assert math.isfinite(p.best) and p.best >= 0
    assert all(p.low <= value <= p.high for value in p.position)
    return p.best, p.trace


assert trial() == trial(), 'Check random number generation'
print('Gaussian Walk: OK')
```

این آزمون ثبت افزونه، مصرف بودجه و تکرارپذیری یک مسئلهٔ ساده را بررسی می‌کند؛ آزمون صحت علمی یا کیفیت همگرایی نیست. سرور را دوباره اجرا و `Gaussian Walk` را جست‌وجو کنید. برای تغییرات صرفاً پایتونی نیازی به `npm run build` نیست.

### ۵. مرجع علمی و وضعیت تأیید

برای ثبت اطلاعات مقاله از ساختار [manifest مربوط به PSO](science/algorithms/pso/manifest.json) الگو بگیرید. وجود نام مقاله و سال انتشار به معنی تأیید پیاده‌سازی نیست. موتور برای تأیید، علاوه بر `paper`، تطابق زوج `approvalUrl` و SHA-256 فایل `algorithm.py` را با فهرست بررسی‌شدهٔ نگه‌دارنده در `APPROVALS` کنترل می‌کند. در این نسخه فهرست تأیید خالی است. تعیین دستی `verified` در فایل افزونه جایگزین بررسی مستقل نمی‌شود.

<a id="transfers"></a>
## توسعهٔ تابع انتقال اختصاصی

**نام تابع** مشخص می‌کند از چه منحنی یا قاعده‌ای استفاده شود؛ **حالت نگاشت** مشخص می‌کند خروجی منحنی چگونه به بیت تبدیل شود. مثلاً `V2` نام تابع است و `flip` رفتار آن نسبت به بیت قبلی را تعیین می‌کند.

| حالت | رفتار برای احتمال `p` |
|---|---|
| `threshold` | بیت جدید با احتمال `p` برابر ۱ می‌شود؛ بیت قبلی دخالت ندارد. |
| `flip` | بیت قبلی با احتمال `p` معکوس می‌شود. |
| `cross` | اگر بیت قبلی صفر باشد، احتمال یک شدن `p` و اگر یک باشد، احتمال یک شدن `1-p` است. |

در نبود ماسک قبلی، پیاده‌سازی فعلی برای `flip` و `cross` از `x > 0.5` به‌عنوان حالت اولیه استفاده می‌کند. خانواده‌های `S1–S4`، `V1–V4`، `X1–X4` و گزینه‌های `U`، `X` و `Z` را در [کد رجیستری](science/transfer_functions.py) ببینید. برای یک نمونهٔ پارامتری، [power_u.py](science/transfers/power_u.py) را بررسی کنید.

### تفاوت `THRESHOLD` با حالت `threshold`

`THRESHOLD` نام یک تابع **قطعی** است، نه همان حالت احتمالاتی `threshold`. برای هر مؤلفه از بردار ورودی:

$$
m_i = \begin{cases}
1 & x_i > (LB+UB)/2 \\
0 & x_i \leq (LB+UB)/2
\end{cases}
$$

برای `LB=2` و `UB=8`، نقطهٔ میانی `5` است. ورودی `[2, 5, 8]` به `[0, 0, 1]` تبدیل می‌شود. مقدار دقیقاً برابر نقطهٔ میانی صفر است. قاعدهٔ جلوگیری از ماسک کاملاً خالی در مرحلهٔ بعدی انتخاب ویژگی اعمال می‌شود.

### ۱. ساخت افزونه

یک فایل به نام **`science/transfers/softsign_custom.py`** بسازید. نیازی به `manifest.json` نیست. این نمونه برای مقادیر منفی احتمال کمتر و برای مقادیر مثبت احتمال بیشتری تولید می‌کند:

```python
import numpy as np


class SoftsignCustom(Transfer):
    id = 'SOFTSIGN_CUSTOM'
    family = 'Custom'
    version = '1.0.0'
    mode = 'threshold'
    formula = 'T(x) = 0.5 * (1 + x / (a + |x|))'
    parameters = {'a': [1.0, 0.1, 10.0, 0.1]}

    def probability(self, x, **params):
        a = params['a']
        return 0.5 * (1.0 + x / (a + np.abs(x)))
```

کلاس پایهٔ `Transfer` هنگام بارگذاری فایل به فضای نام آن تزریق می‌شود. این فایل برای اجرای مستقیم با `python softsign_custom.py` طراحی نشده است.

### ۲. قواعد ثبت و اعتبارسنجی

- فایل باید مستقیماً در `science/transfers/` قرار بگیرد و نام آن با `_` شروع نشود.
- در هر فایل دقیقاً یک زیرکلاس `Transfer` تعریف کنید. شناسه باید یکتا و مطابق `[A-Z][A-Z0-9_]{0,39}` باشد. از نام‌های مستعار `S` و `V` استفاده نکنید.
- `formula` باید رشته‌ای غیرخالی باشد. `mode` یکی از سه حالت جدول بالاست.
- قرارداد پارامترها `[default, minimum, maximum, step]` است. اگر پارامتری ندارید، `parameters = {}` قرار دهید.
- `probability` باید آرایه‌ای هم‌شکل با `x` شامل مقادیر متناهی در `[0, 1]` برگرداند. خود تابع نباید نمونه‌گیری تصادفی یا تبدیل نهایی به ماسک را انجام دهد.
- هنگام ثبت، موتور خروجی منحنی را با پارامترهای پیش‌فرض روی ۱۲۱ نقطه در بازهٔ `[-6, 6]` بررسی می‌کند. کران‌های واقعی آزمایش و پارامترهای مرزی را نیز جداگانه امتحان کنید.

### ۳. آزمون منحنی و نقطهٔ میانی

```python
import numpy as np
from science.transfer_functions import (
    REGISTRY, WARNINGS, apply_transfer_function,
)

assert 'SOFTSIGN_CUSTOM' in REGISTRY, WARNINGS
t = REGISTRY['SOFTSIGN_CUSTOM']
x = np.array([-1.0, 0.0, 1.0])
p = t.values(x, t.settings({'a': 1.0}))
np.testing.assert_allclose(p, [0.25, 0.50, 0.75])

mask = apply_transfer_function(
    np.array([2.0, 5.0, 8.0]), 'THRESHOLD', bounds=(2, 8)
)
np.testing.assert_array_equal(mask, [0, 0, 1])
print('Transfer checks: OK')
```

سرور را دوباره راه‌اندازی کنید. ابتدا منحنی و فرمول را در **Library** بررسی و سپس روی دیتاست نمونه یک آزمایش کوتاه اجرا کنید. اگر افزونه ظاهر نشد، `WARNINGS` و مسیر فایل را بررسی کنید.

<a id="reports"></a>
## تحلیل نتایج و خروجی‌ها

در **Analysis & charts** آزمایش تکمیل‌شده را انتخاب کنید. پیش از مقایسه، نام تابع یا دیتاست، ابعاد، بودجه، روش تقسیم و تعداد تکرارها را بررسی کنید.

| شاخص | تفسیر |
|---|---|
| `Avg` | میانگین بهترین هزینهٔ نهایی اجراها؛ کمتر بهتر است. |
| `Std` | انحراف معیار نمونه‌ای؛ برای یک مشاهده تعریف نمی‌شود. |
| `Average rank` | میانگین رتبه در توابع منتخب؛ رتبهٔ کمتر بهتر است. در تساوی، میانگین رتبه‌های اشغال‌شده محاسبه می‌شود. |
| `Convergence` | میانگین بهترین هزینهٔ ثبت‌شده تا نقاط نمونه‌برداری، برحسب تعداد ارزیابی‌ها نه نسل‌ها. |
| `Gain` | اختلاف دقت آزمون زیرمجموعهٔ منتخب با مدل همهٔ ویژگی‌ها، برحسب واحد درصد. |

در بنچمارک‌ها **مقدار خام تابع هدف** گزارش می‌شود، نه فاصله از بهینهٔ شناخته‌شده. در انتخاب ویژگی، `Avg` و `Std` جدول اصلی به **هزینه** مربوط‌اند، نه دقت آزمون. مثلاً تغییر دقت از ۸۰٪ به ۸۳٪ برابر با `+3` واحد درصد است.

در Nested CV، خلاصهٔ نتایج روی جست‌وجوهای Foldهای بیرونی و تکرارها محاسبه می‌شود. برای تحلیل دقیق‌تر ستون‌های `Repeat` و `Outer fold` را در Excel بررسی کنید. Foldهای یک تقسیم را مشاهدات آماری کاملاً مستقل فرض نکنید.

### انتخاب قالب خروجی

| قالب | کاربرد |
|---|---|
| CSV / JSON | بررسی داده‌های اجراها و تحلیل مجدد با ابزارهای دیگر |
| Excel (`.xlsx`) | جدول‌های مقایسه، تنظیمات و جزئیات آزمایش |
| PNG | تصویر قابل استفاده در ارائه و گزارش |
| SVG / PDF | نمودار مقیاس‌پذیر برای مقاله و صفحه‌آرایی |

برای نمودار، ابتدا تابع یا نتیجهٔ موردنظر را انتخاب کنید؛ عنوان، برچسب محورهای افقی و عمودی و رنگ‌ها را تنظیم کنید. پس از بررسی نمودار با Zoom، فایل خروجی را باز کنید و عنوان، واحدها و راهنمای رنگ را کنترل کنید. تغییر برچسب محور از «ارزیابی» به «نسل» دادهٔ محور را تبدیل نمی‌کند.

<a id="storage"></a>
## SQLite، مدیریت داده و پشتیبان‌گیری

| مسیر | محتوا | در انتقال پروژه |
|---|---|---|
| `experiments.sqlite3` | اطلاعات آزمایش‌ها، اجراها و تنظیمات ذخیره‌شده در SQLite | ضروری |
| `datasets/` | فایل‌های دادهٔ واردشده | همراه پایگاه داده منتقل شود |
| `science/algorithms/` | کد و مشخصات بهینه‌سازها | نسخهٔ دقیق افزونه‌های شخصی را نگه دارید |
| `science/transfers/` | افزونه‌های تابع انتقال | نسخهٔ استفاده‌شده را نگه دارید |
| `.venv/` و `node_modules/` | وابستگی‌های نصب‌شده روی سیستم | روی مقصد دوباره ساخته شوند |

SQLite در اجرای برنامه ایجاد می‌شود. برای استفادهٔ عادی نیازی به نصب سرویس یا تعریف نام کاربری پایگاه داده نیست. حذف دیتاست از فهرست Library به معنی حذف فیزیکی فایل یا پاک‌کردن نتایج قبلی نیست.

### تهیهٔ نسخهٔ پشتیبان در PowerShell

پس از اتمام اجراها، سرور را کاملاً ببندید. دستورات زیر را در ریشهٔ پروژه اجرا کنید:

```powershell
$stamp = Get-Date -Format 'yyyyMMdd-HHmmss'
$backup = "..\EasyMeto-backup-$stamp"
New-Item -ItemType Directory -Path $backup -ErrorAction Stop | Out-Null
Copy-Item -Path '.\experiments.sqlite3*' -Destination $backup
if (Test-Path '.\datasets') {
    Copy-Item '.\datasets' -Destination $backup -Recurse
}
Copy-Item '.\science\algorithms' -Destination $backup -Recurse
Copy-Item '.\science\transfers' -Destination $backup -Recurse
Copy-Item '.\requirements.txt' -Destination $backup
```

### بازیابی یا انتقال به سیستم دیگر

1. همان نسخهٔ برنامه را در پوشه‌ای جداگانه نصب کنید و سرور را متوقف نگه دارید.
2. فایل SQLite و فایل‌های جانبی همراه آن را در ریشه و `datasets/` را کنار آن قرار دهید. دو پایگاه داده را با کپی روی یکدیگر ادغام نکنید.
3. افزونه‌های شخصی را پس از بررسی در مسیرهای `science/algorithms/` و `science/transfers/` بازگردانید.
4. برنامه را اجرا کنید، یک آزمایش قدیمی را از History باز کنید و دسترسی به دیتاست متناظر را بررسی کنید. تا پایان این بررسی نسخهٔ اصلی را حذف نکنید.

نتیجهٔ اجراهای تمام‌شده ثبت می‌شود، اما ادامهٔ خودکار آزمایش نیمه‌تمام وجود ندارد. خروجی Excel یا CSV جایگزین پشتیبان SQLite و فایل‌های MAT نیست. نمودارهای صادرشده و فایل‌های دیگری را که بیرون پروژه ذخیره کرده‌اید جداگانه نگه دارید.

### مشاهدهٔ ساختار پایگاه داده بدون تغییر آن

برای تحلیل مستقل، ترجیحاً روی نسخهٔ پشتیبان و با اتصال فقط‌خواندنی کار کنید:

```python
import sqlite3
from contextlib import closing

with closing(sqlite3.connect('file:experiments.sqlite3?mode=ro', uri=True)) as db:
    query = "SELECT name FROM sqlite_master WHERE type='table' ORDER BY name"
    for (name,) in db.execute(query):
        print(name)
```

داده‌های شخصی، پایگاه دادهٔ آزمایش‌ها و پشتیبان‌ها را در مخزن عمومی Git ثبت نکنید. پیش از انتشار گزارش‌ها، نام فایل‌ها و اطلاعات حساس داخل خروجی‌ها را بررسی کنید.

<a id="development"></a>
## راهنمای توسعه‌دهندگان

### نقشهٔ کد منبع

```text
EasyMeto/
├── Start-Windows.bat          # Windows bootstrap
├── preview.py                 # Local server and API
├── store.py                   # Persistence and experiment orchestration
├── reports.py                 # Benchmark reports
├── fs_reports.py              # Feature-selection reports
├── requirements.txt           # Python dependencies
├── package.json               # Frontend dependencies and scripts
├── science/
│   ├── worker.py              # Algorithm registry, budget and execution
│   ├── benchmarks.py          # Classical functions and CEC dispatch
│   ├── reference.py           # Library samples and descriptions
│   ├── features.py            # MAT validation and feature-selection cost
│   ├── models.py              # Classifiers and data partitions
│   ├── transfer_functions.py  # Transfer registry and binary mappings
│   ├── algorithms/            # Optimizer plugins
│   └── transfers/             # Transfer plugins
├── src/
│   ├── main.tsx               # Experiment UI
│   ├── features.tsx           # Feature-selection controls
│   ├── library.tsx            # Reference library
│   ├── tools.tsx              # Shared UI tools
│   ├── style.css
│   └── theme.css
├── public/                    # Static assets
├── dist/                      # Browser build
├── examples/                  # Sample MAT data
├── src-tauri/                 # Inactive desktop scaffolding
├── test_experiment.py
├── test_features.py
└── test_release.py
```

### ساخت رابط کاربری

پس از تغییر `src/` یا وقتی `dist/` در نسخهٔ دریافتی نیست، از ریشهٔ پروژه اجرا کنید:

```bash
node --version
npm --version
npm install
npm run build
```

سپس در محیط مجازی پایتون `python preview.py` را اجرا کنید. فایل‌های دارای نام هش‌شده در `dist/assets/` را مستقیماً ویرایش نکنید؛ منبع تغییرات باید در `src/` باشد. `src-tauri/` بخشی از مسیر فعال اجرای این نسخه نیست.

### اجرای تست‌های رگرسیون

در یک کپی توسعه‌ای جدا از داده‌های اصلی، محیط مجازی را فعال و وابستگی‌ها را نصب کنید. در PowerShell برای فعال‌سازی از `.\.venv\Scripts\Activate.ps1` استفاده کنید یا `python` را با مسیر کامل مفسر محیط جایگزین کنید.

```bash
# Full suite
python -m unittest discover -v

# Optimization and scheduling
python -m unittest -v test_experiment

# MAT validation, classifiers and feature selection
python -m unittest -v test_features

# CEC provider, duplicate names and exports
python -m unittest -v test_release
```

### بررسی رجیستری افزونه‌ها

```bash
python -c "from science.worker import CATALOG, WARNINGS; print(sorted(CATALOG)); print(WARNINGS)"
python -c "from science.transfer_functions import REGISTRY, WARNINGS; print(sorted(REGISTRY)); print(WARNINGS)"
```

اگر افزونه پیدا نمی‌شود، ابتدا پیام هشدار رجیستری را بخوانید. ثبت موفق الگوریتم فقط درستی مشخصات اولیه را نشان می‌دهد؛ برای آزمون بدنهٔ `optimize` حتماً یک اجرای واقعی انجام دهید.

### افزودن تابع هدف کلاسیک به هسته

تابع هدف با افزونهٔ بهینه‌ساز متفاوت است. در این نسخه، تابع کلاسیک جدید از طریق تغییر کد هسته اضافه می‌شود. برای نمونه، داخل دیکشنری `CLASSICS` در [`science/benchmarks.py`](science/benchmarks.py) این ورودی را قرار دهید:

```python
'Quartic Demo': (5.0, lambda x: sum(t ** 4 for t in x)),
```

در این ساختار عدد اول کران بالاست و دامنهٔ معمول به‌صورت متقارن ساخته می‌شود؛ بنابراین دامنهٔ مثال `[-5, 5]` است. برای کران نامتقارن، منطق `Problem` و نمایش دامنه در Library را نیز بررسی کنید. تابع باید یک مقدار عددی متناهی برگرداند.

```python
from science.worker import Problem

p = Problem('Quartic Demo', dimension=2, budget=10)
assert p.evaluate([0.0, 0.0]) == 0.0
assert p.evaluate([1.0, -2.0]) == 17.0
```

سپس توضیح و فرمول مرجع را در `science/reference.py` بررسی کنید، یک تست به `test_experiment.py` اضافه کنید و انتخاب تابع، نمودار و خروجی گزارش را از رابط بیازمایید. برای تعریف مجموعه‌ای کاملاً جدید، اعتبارسنجی مجموعه و ابعاد در `store.py` و گزینه‌های رابط را نیز بررسی کنید.

### مشارکت در پروژه

برای تغییرات علمی، همراه Pull Request توضیح دهید چه فرضی عوض شده و چگونه آن را آزموده‌اید. برای رفع اشکال، یک نمونهٔ کوچک بازتولیدپذیر، رفتار مورد انتظار و رفتار فعلی را ارائه کنید.

```bash
git switch -c feature/gaussian-walk
python -m unittest discover -v
git status --short
git add science/algorithms/gaussian_walk/algorithm.py science/algorithms/gaussian_walk/manifest.json
git commit -m "Add Gaussian Walk optimizer plugin"
```

برای الگوریتم‌های مبتنی بر مقاله، مرجع، نسخه، نحوهٔ مقداردهی اولیه، مدیریت خروج از کران‌ها، سیاست توقف و تفاوت‌های شناخته‌شده با منبع اصلی را مستند کنید. فایل‌های محیط مجازی، خروجی آزمایش شخصی یا داده‌های فاقد مجوز انتشار را به Commit اضافه نکنید.

<a id="troubleshooting"></a>
## رفع اشکال

| نشانه | بررسی و راه‌حل |
|---|---|
| `python` یا `py` پیدا نمی‌شود | نصب Python 3.11 و PATH را بررسی کنید؛ ترمینال را دوباره باز کنید و `py -3.11 --version` را بزنید. |
| خطای `No module named pkg_resources` | در همان محیط مجازی `python -m pip install --force-reinstall --no-deps setuptools==80.9.0` را اجرا کنید. |
| `opfunu` پیدا نمی‌شود | با `python -m pip show opfunu` مسیر نصب را ببینید و `requirements.txt` را در مفسر اجرای برنامه نصب کنید. |
| صفحه باز نمی‌شود | پنجرهٔ سرور، نشانی چاپ‌شده، نبود اجرای هم‌زمان و وجود `dist/index.html` را بررسی کنید. |
| تغییرات رابط دیده نمی‌شوند | در صورت تغییر سورس، Build بگیرید و مرورگر را با `Ctrl+F5` تازه‌سازی کنید. |
| نام آزمایش تکراری است | نامی جدید مانند `pso-iris-02` وارد کنید؛ برای مشاهدهٔ قبلی از History استفاده کنید. |
| فایل MAT رد می‌شود | نسخهٔ MAT، نام متغیرها، جهت سطرها، تعداد برچسب‌ها و متناهی بودن داده‌ها را بررسی کنید. |
| خطای ابعاد CEC | ابعاد مجاز همان مجموعه و در CEC 2019 همان تابع را انتخاب کنید. |
| `Invalid candidate or exhausted budget` | طول بردار، کران‌ها و `problem.remaining` را بلافاصله قبل از `evaluate` بررسی کنید. |
| افزونه در فهرست نیست | نام فایل، شناسهٔ تکراری، JSON، حالت نگاشت و هشدارهای رجیستری را بررسی و سرور را راه‌اندازی مجدد کنید. |
| CUDA در دسترس نیست | مفسر `.venv`، نصب PyTorch و `torch.cuda.is_available()` را بررسی یا CPU را دستی انتخاب کنید. |
| آزمایش بسیار کند است | ابتدا بودجه، تعداد تکرارها و Foldهای داخلی و بیرونی را کاهش دهید؛ تعداد پردازش‌ها را متناسب با حافظه انتخاب کنید. |
| خطای قفل SQLite | نمونه‌های اضافی سرور و ابزارهای ویرایش SQLite را ببندید. فایل‌های جانبی پایگاه داده را هنگام اجرا حذف نکنید. |

<a id="references"></a>
## بازتولیدپذیری، منابع و استناد

برای بازتولید یک نتیجه، فقط Seed کافی نیست. نام و نسخهٔ الگوریتم، کد افزونه، پارامترها، شناسه و دامنهٔ تابع، بودجه، تعداد تکرارها، روش موازی‌سازی و نسخهٔ وابستگی‌ها را ثبت کنید. برای انتخاب ویژگی، نسخهٔ دیتاست، شناسه و حالت تابع انتقال، کران‌ها، `alpha`، مدل، روش تقسیم، تعداد Foldها و دستگاه CPU/GPU را نیز ذکر کنید.

```bash
python --version
python -m pip freeze > environment.txt
git rev-parse HEAD
```

دستور آخر تنها در نسخهٔ دریافت‌شده با Git کاربرد دارد. اگر از ZIP استفاده می‌کنید، نام دقیق نسخه و پچ را نگه دارید. برای ثبت شناسهٔ محتوای فایل داده نیز می‌توانید از این دستور استفاده کنید:

```bash
python -c "from pathlib import Path; import hashlib; print(hashlib.sha256(Path('examples/Signal24.mat').read_bytes()).hexdigest())"
```

### منابع فنی و علمی

- Kennedy, J. & Eberhart, R. (1995). [Particle Swarm Optimization](https://doi.org/10.1109/ICNN.1995.488968). *Proceedings of ICNN’95*, 4, 1942–1948.
- Mirjalili, S. & Lewis, A. (2013). [S-shaped versus V-shaped transfer functions for binary Particle Swarm Optimization](https://doi.org/10.1016/j.swevo.2012.09.002). *Swarm and Evolutionary Computation*, 9, 1–14.
- [Opfunu 1.0.4](https://pypi.org/project/opfunu/1.0.4/) — ارائه‌دهندهٔ توابع CEC در این نسخه.
- [SciPy: `loadmat`](https://docs.scipy.org/doc/scipy/reference/generated/scipy.io.loadmat.html) و [SciPy: `savemat`](https://docs.scipy.org/doc/scipy/reference/generated/scipy.io.savemat.html) — خواندن و نوشتن داده‌های MATLAB.
- [scikit-learn: Nested versus non-nested cross-validation](https://scikit-learn.org/stable/auto_examples/model_selection/plot_nested_cross_validation_iris.html) — نقش اعتبارسنجی بیرونی در ارزیابی فرایند انتخاب مدل.
- [راهنمای افزونه‌ها](PLUGINS.md) · [جزئیات انتخاب ویژگی](FEATURES.md) · [الزامات طراحی](REQUIREMENTS.md)

### استناد به نرم‌افزار

در صورت استفاده در مقاله یا پایان‌نامه، نسخهٔ دقیق EasyMeto و نشانی مخزن یا نسخهٔ آرشیوشده را در کنار منابع الگوریتم، توابع معیار و دیتاست ذکر کنید. الگوی زیر را با اطلاعات واقعی نسخهٔ مورد استفاده تکمیل کنید:

```bibtex
@misc{easymeto050,
  title        = {{EasyMeto}: Optimization and Feature Selection Software},
  howpublished = {Computer software, version 0.5.0},
  note         = {Add the repository URL, release date and commit identifier}
}
```

### مجوز

در فایل‌های این نسخه مجوز مستقلی برای انتشار کد مشخص نشده است. پیش از بازنشر یا استفاده در محصول دیگر، شرایط استفاده را از صاحب پروژه دریافت کنید. مجوز کتابخانه‌ها، افزونه‌ها و دیتاست‌های شخص ثالث را جداگانه بررسی کنید.
