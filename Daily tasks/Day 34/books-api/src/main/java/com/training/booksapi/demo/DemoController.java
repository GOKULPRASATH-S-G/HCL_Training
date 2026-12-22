package com.training.booksapi.demo;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "Demo", description = "Demonstrations for the course. Not part of the core API.")
@RestController
@RequestMapping("/api/v1/demo")
public class DemoController {

    private final VersionConflictDemo versionConflictDemo;

    public DemoController(VersionConflictDemo versionConflictDemo) {
        this.versionConflictDemo = versionConflictDemo;
    }

    @Operation(summary = "Demonstrate an optimistic locking conflict (@Version)",
            description = "Two readers load the same book. One saves first, and the other's save is rejected. "
                    + "The title is restored at the end.")
    @PostMapping("/version-conflict/{bookId}")
    public Map<String, Object> versionConflict(@PathVariable Long bookId) {
        return versionConflictDemo.run(bookId);
    }
}
