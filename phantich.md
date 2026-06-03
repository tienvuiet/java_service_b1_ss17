Đây là bài nộp ‎⁠.md⁠:# Bài tập: Phân quyền nâng cao - Hệ thống Quản lý Dự án

## Phần 1: Phân tích logic

### 1.1 So sánh @Secured và @PreAuthorize

| Tiêu chí | @Secured | @PreAuthorize |

|----------|----------|---------------|

| Kiểm tra | Chỉ role cơ bản | Role + biểu thức phức tạp (SpEL) |

| Truy cập tham số method | ❌ Không được | ✅ Được (dùng `#tenBien`) |

| Truy cập thông tin user đang login | ❌ Không được | ✅ Được (dùng `authentication.name`) |

| Gọi method của Service | ❌ Không được | ✅ Được (dùng `@bean.method()`) |

| Ví dụ | `@Secured("ROLE_ADMIN")` | `@PreAuthorize("hasRole('ADMIN') or #userId == authentication.name")` |

### 1.2 Lựa chọn cho bài toán

Yêu cầu "chỉ người tạo ra tác vụ mới được phép xóa tác vụ đó" → phải **dùng @PreAuthorize**, vì:

- Cần lấy `taskId` từ tham số method (`#taskId`)

- Cần gọi `taskService.isTaskOwner(taskId, username)` để kiểm tra ai là người tạo task

- Cần truy cập `authentication.name` để lấy username đang đăng nhập

- `@Secured` **không thể** làm được bất kỳ điều nào ở trên — nó chỉ kiểm tra role tĩnh

**Kết luận:** `@PreAuthorize` là lựa chọn duy nhất phù hợp khi cần phân quyền dựa trên dữ liệu đầu vào và logic nghiệp vụ.

---

## Phần 2: Mã nguồn hoàn chỉnh

```java

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController

@RequestMapping("/api")

public class ProjectManagementController {

    private final TaskService taskService;

    public ProjectManagementController(TaskService taskService) {

        this.taskService = taskService;

    }

    // Chỉ PO mới có thể tạo dự án

    @PreAuthorize("hasRole('PO')")

    @PostMapping("/projects")

    public String createProject() {

        return "Dự án mới đã được tạo bởi Product Owner.";

    }

    // Chỉ SM mới có thể quản lý sprint

    @PreAuthorize("hasRole('SM')")

    @PutMapping("/sprints/{id}")

    public String manageSprint(@PathVariable UUID id) {

        return "Sprint " + id + " đã được quản lý bởi Scrum Master.";

    }

    // Chỉ DEV/QA mới có thể cập nhật trạng thái tác vụ CỦA CHÍNH HỌ

    @PreAuthorize("(hasRole('DEV') or hasRole('QA')) and @taskService.isTaskOwner(#taskId, authentication.name)")

    @PutMapping("/tasks/{taskId}/status")

    public String updateTaskStatus(@PathVariable UUID taskId) {

        return "Trạng thái tác vụ " + taskId + " đã được cập nhật.";

    }

    // Chỉ người tạo task HOẶC PO mới được xóa task

    @PreAuthorize("hasRole('PO') or @taskService.getTaskCreator(#taskId) == authentication.name")

    @DeleteMapping("/tasks/{taskId}")

    public String deleteTask(@PathVariable UUID taskId) {

        return "Tác vụ " + taskId + " đã được xóa.";

    }

}

Giải thích từng annotation

Method

Annotation

Ý nghĩa

‎⁠createProject⁠

‎⁠hasRole('PO')⁠

Chỉ Product Owner

‎⁠manageSprint⁠

‎⁠hasRole('SM')⁠

Chỉ Scrum Master

‎⁠updateTaskStatus⁠

‎⁠(hasRole('DEV') or hasRole('QA')) and @taskService.isTaskOwner(...)⁠

Phải là DEV/QA VÀ phải là owner của task đó

‎⁠deleteTask⁠

‎⁠hasRole('PO') or @taskService.getTaskCreator(...) == authentication.name⁠

PO xóa được hết HOẶC người tạo task xóa task của mình



Lưu ý cấu hình

Để các annotation trên hoạt động, cần thêm ‎⁠@EnableMethodSecurity⁠ vào class config:@Configuration

@EnableMethodSecurity

public class SecurityConfig {

    // ...

}

Và ‎⁠TaskService⁠ phải là Spring Bean (có ‎⁠@Service⁠) để SpEL gọi được qua ‎⁠@taskService⁠.

Copy vào file `.md` rồi nộp!

