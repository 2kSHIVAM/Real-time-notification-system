package com.learning.notification.api;

import com.learning.notification.demo.DemoNotificationJob;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/demo")
@RequiredArgsConstructor
public class DemoController {

    private final DemoNotificationJob demoJob;

    @PostMapping("/start")
    public void startDemo(Principal principal) {
        Long userId = Long.valueOf(principal.getName());
        demoJob.startForUser(userId);
    }

    @GetMapping("/status")
    public DemoStatusResponse status(Principal principal) {
        Long userId = Long.valueOf(principal.getName());
        boolean running = demoJob.isRunning(userId);
        return new DemoStatusResponse(running);
    }

    @PostMapping("/stop")
    public void stopDemo(Principal principal) {
        Long userId = Long.valueOf(principal.getName());
        demoJob.stopForUserExternally(userId);
    }

}
