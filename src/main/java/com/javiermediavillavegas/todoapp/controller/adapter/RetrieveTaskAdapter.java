package com.javiermediavillavegas.todoapp.controller.adapter;

import com.javiermediavillavegas.todoapp.domain.services.inports.RetrieveTask;
import org.springframework.stereotype.Component;

/** Maps what the client asked for when retrieving a task to the domain. Ids are passed on as the client sent them. */
@Component
public class RetrieveTaskAdapter {

    /**
     * @param requestingUserId the user performing the request
     * @param userId           the user whose tasks are asked for
     * @param taskId           the task to retrieve
     */
    public RetrieveTask.Input toInput(Long requestingUserId, Long userId, Long taskId) {
        return new RetrieveTask.Input(requestingUserId, userId, taskId);
    }
}
