package re.jwsss17bt3.controller;



import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class ProjectManagementController {

    @PreAuthorize("hasRole('PO')")
    @PostMapping("/projects")
    public String createProject() {
        return "Dự án mới đã được tạo bởi Product Owner.";
    }

    @PreAuthorize("hasRole('SM')")
    @PutMapping("/sprints/{id}")
    public String manageSprint(@PathVariable UUID id) {
        return "Sprint " + id + " đã được quản lý bởi Scrum Master.";
    }

    @PreAuthorize("(hasRole('DEV') or hasRole('QA')) and @taskService.isTaskOwner(#taskId, authentication.name)")
    @PutMapping("/tasks/{taskId}/status")
    public String updateTaskStatus(@PathVariable UUID taskId) {
        return "Trạng thái tác vụ " + taskId + " đã được cập nhật.";
    }

    @PreAuthorize("hasRole('PO') or @taskService.getTaskCreator(#taskId) == authentication.name")
    @DeleteMapping("/tasks/{taskId}")
    public String deleteTask(@PathVariable UUID taskId) {
        return "Tác vụ " + taskId + " đã được xóa.";
    }
}

