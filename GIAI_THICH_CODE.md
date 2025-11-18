# Giải Thích Code Bottom Navigation

## 📚 Mục Lục
1. [Sealed Class là gì?](#1-sealed-class-là-gì)
2. [@Composable là gì?](#2-composable-là-gì)
3. [Navigation trong MainScreen.kt](#3-navigation-trong-mainscreenkt)
4. [BottomNavGraph.kt](#4-bottomnavgraphkt)
5. [Các khái niệm khác](#5-các-khái-niệm-khác)

---

## 1. Sealed Class là gì?

### File: `BottomBarScreen.kt`

```kotlin
sealed class BottomBarScreen(
    val route: String,      // Đường dẫn để navigate (giống URL)
    val title: String,      // Tên hiển thị
    val icon: ImageVector   // Icon hiển thị
)
```

### Giải thích:

**Sealed Class** là một loại class đặc biệt trong Kotlin:

- ✅ **Giới hạn số lượng lớp con**: Chỉ có thể định nghĩa các lớp con trong cùng file hoặc package
- ✅ **Type-safe**: Compiler biết chính xác có những loại nào
- ✅ **Dùng khi**: Bạn biết trước tất cả các trường hợp có thể xảy ra (như các tab trong bottom navigation)

### Ví dụ trong code:

```kotlin
object Home:BottomBarScreen(
    route = "home",           // Khi navigate đến "home"
    title = "Home",           // Hiển thị chữ "Home"
    icon = Icons.Default.Home // Icon nhà
)
```

- `object` = singleton (chỉ có 1 instance duy nhất)
- `Home` kế thừa từ `BottomBarScreen`
- Mỗi tab (Home, Profile, Settings, Notification) là một object riêng

### Tại sao dùng Sealed Class?

```kotlin
// Thay vì dùng String (dễ sai):
val route = "home"  // ❌ Có thể viết sai "hme"

// Dùng Sealed Class (an toàn):
BottomBarScreen.Home.route  // ✅ Compiler kiểm tra lỗi
```

---

## 2. @Composable là gì?

### Giải thích:

**@Composable** là annotation đánh dấu một hàm là "Composable Function":

- ✅ Hàm này sẽ **vẽ UI** (giao diện người dùng)
- ✅ Compose tự động **cập nhật UI** khi dữ liệu thay đổi
- ✅ Chỉ có thể gọi trong:
  - `setContent {}` trong Activity
  - Hoặc trong một hàm `@Composable` khác

### Ví dụ:

```kotlin
@Composable
fun MainScreen() {  // Hàm này sẽ vẽ màn hình chính
    val navController = rememberNavController()
    Scaffold(...)  // Vẽ layout
}
```

### So sánh:

```kotlin
// ❌ KHÔNG phải Composable - không thể vẽ UI
fun normalFunction() {
    // Không thể dùng Text(), Button() ở đây
}

// ✅ Composable - có thể vẽ UI
@Composable
fun myScreen() {
    Text("Hello")  // OK!
}
```

---

## 3. Navigation trong MainScreen.kt

### a) rememberNavController()

```kotlin
val navController = rememberNavController()
```

**Giải thích:**
- `navController` = Bộ điều khiển navigation (giống như GPS cho app)
- `remember` = Nhớ giá trị qua các lần recompose (không tạo mới mỗi lần)
- Dùng để: Điều hướng giữa các màn hình

**Ví dụ sử dụng:**
```kotlin
navController.navigate("home")  // Đi đến màn hình Home
navController.popBackStack()     // Quay lại màn hình trước
```

---

### b) Scaffold

```kotlin
Scaffold(
    bottomBar = { BottomBar(...) }  // Thanh điều hướng ở dưới
) { innerPadding ->
    BottomNavGraph(...)  // Nội dung màn hình
}
```

**Giải thích:**
- `Scaffold` = Khung xương của màn hình (giống khung nhà)
- Cung cấp: Top bar, Bottom bar, Floating button, Drawer...
- `innerPadding` = Khoảng cách bên trong để tránh UI bị che bởi thanh điều hướng

**Cấu trúc:**
```
┌─────────────────┐
│   Top Bar       │  ← Có thể thêm
├─────────────────┤
│                 │
│   Nội dung      │  ← BottomNavGraph
│   màn hình      │
│                 │
├─────────────────┤
│  Bottom Bar     │  ← BottomBar (4 tab)
└─────────────────┘
```

---

### c) Navigation Logic

```kotlin
onClick = {
    // Chỉ navigate nếu màn hình hiện tại khác màn hình đang chọn
    if (currentDestination?.route != screen.route) {
        navController.navigate(screen.route) {
            // launchSingleTop: Nếu màn hình đã tồn tại trong stack, không tạo instance mới
            launchSingleTop = true
            // Không dùng popUpTo để giữ nguyên navigation stack
            // Khi bấm nút Back sẽ quay lại màn hình trước đó
        }
    }
}
```

**Giải thích từng phần:**

1. **Kiểm tra điều kiện:**
   ```kotlin
   if (currentDestination?.route != screen.route)
   ```
   - `currentDestination` = Màn hình hiện tại
   - `screen.route` = Màn hình muốn đi đến
   - Chỉ navigate nếu **khác nhau** (tránh navigate vào chính màn hình đang ở)

2. **launchSingleTop = true:**
   ```kotlin
   launchSingleTop = true
   ```
   - Nếu màn hình đã có trong stack → Không tạo mới, chỉ đưa lên top
   - Ví dụ: Đang ở Home → Vào Profile → Vào Settings → Bấm Home lại
     - Không tạo Home mới, chỉ quay lại Home cũ

3. **Không dùng popUpTo:**
   ```kotlin
   // popUpTo(navController.graph.startDestinationId)  ← Đã xóa
   ```
   - `popUpTo` = Xóa tất cả màn hình trước đó trong stack
   - **Không dùng** = Giữ nguyên stack → Có thể quay lại bằng nút Back

**Ví dụ Navigation Stack:**

```
Bước 1: [Home]
Bước 2: [Home] → [Profile]
Bước 3: [Home] → [Profile] → [Settings]
Bấm Back: [Home] → [Profile]  ← Quay lại Settings
Bấm Back: [Home]  ← Quay lại Profile
```

---

## 4. BottomNavGraph.kt

```kotlin
@Composable
fun BottomNavGraph(navController: NavHostController, modifier: Modifier = Modifier){
    NavHost(
        navController = navController,
        startDestination = BottomBarScreen.Home.route,  // Màn hình mở đầu
        modifier = modifier
    )
    {
        composable(route = BottomBarScreen.Home.route){
            HomeScreen()  // Khi route = "home", hiển thị HomeScreen
        }
        composable(route = BottomBarScreen.Profile.route){
            ProfileScreen()
        }
        composable(route = BottomBarScreen.Settings.route){
            SettingsScreen()
        }
        composable(route = BottomBarScreen.Notification.route){
            NotificationScreen()
        }
    }
}
```

### Giải thích:

**NavHost** = Container chứa tất cả các màn hình:

- ✅ Quản lý việc **hiển thị màn hình** theo route
- ✅ Khi route thay đổi → NavHost tự động **chuyển màn hình**
- ✅ `startDestination` = Màn hình hiển thị khi app mở lần đầu

**composable()** = Đăng ký một màn hình:

```kotlin
composable(route = "home") {
    HomeScreen()  // Route "home" → Hiển thị HomeScreen
}
```

**Luồng hoạt động:**

```
1. User bấm tab "Profile"
   ↓
2. navController.navigate("profile")
   ↓
3. NavHost nhận route = "profile"
   ↓
4. NavHost tìm composable có route = "profile"
   ↓
5. Hiển thị ProfileScreen()
```

---

## 5. Các khái niệm khác

### a) Modifier

```kotlin
Modifier.padding(innerPadding)
```

**Giải thích:**
- `Modifier` = Công cụ để chỉnh sửa UI (padding, size, background, color...)
- Có thể **chain** nhiều modifier:

```kotlin
Modifier
    .padding(16.dp)      // Thêm khoảng cách
    .fillMaxWidth()       // Chiếm hết chiều rộng
    .background(Color.Red) // Nền màu đỏ
```

**Ví dụ:**
```kotlin
Text(
    text = "Hello",
    modifier = Modifier.padding(16.dp)  // Text cách lề 16dp
)
```

---

### b) RowScope

```kotlin
fun RowScope.AddItem(...)
```

**Giải thích:**
- `RowScope` = Phạm vi của Row (hàng ngang)
- `AddItem` là **extension function** của RowScope
- Cho phép dùng trong Row/NavigationBar để căn chỉnh items

**Ví dụ:**
```kotlin
Row {
    AddItem(...)  // OK - vì AddItem là extension của RowScope
}

Column {
    AddItem(...)  // ❌ Lỗi - Column không phải RowScope
}
```

---

### c) State trong Compose

```kotlin
val navBackStackEntry by navController.currentBackStackEntryAsState()
```

**Giải thích:**

1. **`by`** = Delegate (ủy quyền)
   - Tự động cập nhật khi state thay đổi
   - Giống như "đăng ký nhận thông báo"

2. **`currentBackStackEntryAsState()`** = Lấy màn hình hiện tại dưới dạng State
   - Khi navigation stack thay đổi → UI tự động cập nhật

**Ví dụ:**
```kotlin
// Khi user navigate:
Home → Profile → Settings

// navBackStackEntry tự động cập nhật:
navBackStackEntry = Home      // Bước 1
navBackStackEntry = Profile   // Bước 2
navBackStackEntry = Settings  // Bước 3

// UI tự động highlight tab Settings
```

---

### d) Lambda Expression

```kotlin
screens.forEach { screen ->
    AddItem(...)
}
```

**Giải thích:**
- `forEach` = Lặp qua từng phần tử trong list
- `{ screen -> }` = Lambda (hàm không tên)
- Tương đương với:

```kotlin
// Cách 1: Lambda (ngắn gọn)
screens.forEach { screen ->
    AddItem(screen)
}

// Cách 2: For loop (dài dòng)
for (screen in screens) {
    AddItem(screen)
}
```

---

### e) Safe Call Operator (?.)

```kotlin
currentDestination?.hierarchy?.any { ... }
```

**Giải thích:**
- `?.` = Safe call (gọi an toàn)
- Nếu `currentDestination` = null → Trả về null (không crash)
- Nếu không null → Tiếp tục gọi `hierarchy`

**Ví dụ:**
```kotlin
// ❌ Không an toàn (có thể crash)
currentDestination.hierarchy  // Nếu currentDestination = null → Crash!

// ✅ An toàn
currentDestination?.hierarchy  // Nếu null → Trả về null, không crash
```

---

### f) Object vs Class

```kotlin
object Home:BottomBarScreen(...)  // object
class MyClass(...)                // class
```

**So sánh:**

| | object | class |
|---|---|---|
| Số lượng instance | 1 (singleton) | Nhiều |
| Tạo instance | Không cần `new` | Cần `MyClass()` |
| Dùng khi | Cần 1 instance duy nhất | Cần nhiều instance |

**Ví dụ:**
```kotlin
// object - Chỉ có 1 instance
BottomBarScreen.Home  // Luôn là cùng 1 object

// class - Có thể tạo nhiều
val user1 = User("John")
val user2 = User("Jane")  // 2 instance khác nhau
```

---

## 📝 Tóm Tắt

### Luồng hoạt động của App:

```
1. MainActivity.onCreate()
   ↓
2. setContent { MainScreen() }
   ↓
3. MainScreen() tạo navController và Scaffold
   ↓
4. Scaffold hiển thị:
   - BottomBar (4 tab)
   - BottomNavGraph (nội dung màn hình)
   ↓
5. User bấm tab → navController.navigate()
   ↓
6. NavHost nhận route mới → Hiển thị màn hình tương ứng
   ↓
7. UI tự động cập nhật (highlight tab, hiển thị màn hình mới)
```

### Các file chính:

- **MainActivity.kt**: Điểm vào của app
- **MainScreen.kt**: Màn hình chính với bottom navigation
- **BottomBarScreen.kt**: Định nghĩa các tab (sealed class)
- **BottomNavGraph.kt**: Định nghĩa các màn hình và route
- **screens/**: Chứa các màn hình (Home, Profile, Settings, Notification)

---

## ❓ Câu Hỏi Thường Gặp

### Q: Tại sao dùng Sealed Class thay vì Enum?
A: Sealed Class linh hoạt hơn, có thể chứa data (route, title, icon), Enum chỉ có thể chứa constants.

### Q: `remember` là gì?
A: `remember` giữ giá trị qua các lần recompose, tránh tạo lại object mỗi lần vẽ lại UI.

### Q: Tại sao không dùng `popUpTo`?
A: Để giữ navigation stack, cho phép user quay lại màn hình trước bằng nút Back.

### Q: `launchSingleTop` làm gì?
A: Nếu màn hình đã có trong stack, không tạo instance mới, chỉ đưa lên top (tiết kiệm memory).

---

**Tác giả:** AI Assistant  
**Ngày tạo:** 2024  
**Phiên bản:** 1.0

