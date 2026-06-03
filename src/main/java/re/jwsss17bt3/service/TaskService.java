package re.jwsss17bt3.service;



import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class TaskService {

    private final Map<UUID, String> taskOwners = new HashMap<>();

    public TaskService() {
        // Dữ liệu giả lập
        UUID task1 = UUID.fromString("11111111-1111-1111-1111-111111111111");
        UUID task2 = UUID.fromString("22222222-2222-2222-2222-222222222222");
        taskOwners.put(task1, "dev_user");
        taskOwners.put(task2, "qa_user");
    }

    public boolean isTaskOwner(UUID taskId, String username) {
        return username.equals(taskOwners.get(taskId));
    }

    public String getTaskCreator(UUID taskId) {
        return taskOwners.get(taskId);
    }
}

