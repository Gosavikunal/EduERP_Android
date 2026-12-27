# EduERP – School & College ERP (Java + XML)

HTML/CSS/JS prototype चं native Android version. कोणतीही third-party library नाही, फक्त Android SDK.

## Run कसा करायचा
1. ZIP extract करा.
2. Android Studio → **Open** → `EduERP_Android` folder निवडा.
3. Gradle sync होऊ द्या (पहिल्यांदा internet लागेल; SDK 34 विचारल्यास install करा). JDK 17 वापरा.
4. Phone / emulator निवडून ▶ Run.

Demo login: institution `SPS001` (School) / `ABC002` (College) · `admin` / `admin123` · OTP `123456`
Username `disabled` टाकला तर account-disabled screen दिसते.

## Folder structure (`app/src/main`)
| Path | काय आहे |
|---|---|
| `java/.../MainActivity.java` | एकच Activity: header, bottom nav, drawer, confirm sheet, navigation, file picker |
| `java/.../data/Models.java` | Student, Notice, Task, Request, Payment, User, Chat |
| `java/.../data/Db.java` | Sample data (API आल्यावर हे बदलायचं) |
| `java/.../data/Session.java` | Login role, institution, role-wise data scope |
| `java/.../api/ApiClient.java` | REST client (GET/POST/PUT/DELETE, Bearer token) |
| `java/.../ui/` | Reusable UI: Page, Form (validation), Row, RingView |
| `java/.../screens/` | Module-wise screens + Registry (role access, bottom tabs) |
| `res/layout/` | XML layouts (activity आणि UI components) |
| `res/drawable/` | gradients, rounded cards, buttons |
| `res/drawable-xxhdpi/` | 3D icons (prototype मधलेच) |
| `assets/fonts/` | Plus Jakarta Sans |

UI रचना: screen ची चौकट आणि components (card, row, tile, field, hero…) XML मध्ये आहेत; प्रत्येक screen मध्ये कोणते components दाखवायचे ते Java मध्ये ठरतं, कारण role नुसार content बदलतं. प्रत्येक screen साठी वेगळी XML file नाही.

## API कशी जोडायची
1. `app/build.gradle` मधलं `BASE_URL` बदला. (`10.0.2.2` = emulator मधून तुमचा computer. खरा server `https` वर ठेवा. LAN IP वर `http` वापरायचं असल्यास तो IP `res/xml/network_security.xml` मध्ये टाका.)
2. Client तयार करा: `ApiClient api = new ApiClient(BuildConfig.BASE_URL);`
3. Login मध्ये (`screens/AuthScreens.java`, `TODO API`):
```java
try {
    String body = new JSONObject().put("username", f.get("user")).put("password", f.get("pass")).toString();
    api.post("auth/login", body, new ApiClient.Callback() {
        @Override public void onSuccess(String json) {
            // token वाचा, api.setToken(token), Session भरा
            p.act.replace("roles", null);
        }
        @Override public void onError(int status, String message) {
            f.error("pass", status == 401 ? "Incorrect username or password" : "Server error");
        }
    });
} catch (JSONException e) { f.error("pass", "Could not send request"); }
```
4. Data: response `Db` च्या lists मध्ये भरा आणि `activity.refresh()` call करा. Screens त्याच lists वाचतात.
5. Save / approve / pay actions मधे जिथे `Db` बदलतं तिथे आधी API call करा, success आल्यावर UI update करा.

## अजून demo असलेल्या गोष्टी
- Data memory मध्ये आहे; app बंद केलं की reset.
- Upload, download, export, OTP आणि payment simulate केलेलं आहे (file निवडता येते, पण server वर जात नाही).
- Bulk import मध्ये 3 नमुना rows; promotion, group fee, exam type, room, subject allocation फक्त success message दाखवतात.
- काही dashboard आणि report आकडे fixed sample आहेत.
- Role नुसार screen लपवणं ही security नाही. प्रत्येक API वर server ने role आणि scope तपासलंच पाहिजे.

Icons: Microsoft Fluent Emoji (MIT). Font: Plus Jakarta Sans (OFL). License files `assets/` मध्ये.
