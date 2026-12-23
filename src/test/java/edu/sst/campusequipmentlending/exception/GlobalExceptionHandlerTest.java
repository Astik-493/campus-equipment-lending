package edu.sst.campusequipmentlending.exception;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.json.JsonCompareMode.STRICT;

class GlobalExceptionHandlerTest {
    // Only registered in this test, never in the running application.
    @RestController
    static class FailingController {
        @GetMapping("/test-failure")
        public void fail() {
            throw new IllegalStateException("Simulated private diagnostic");
        }
    }

    @Test
    void unexpectedFailureReturnsOnlyTheSafeErrorBody() throws Exception {
        var mvc = MockMvcBuilders.standaloneSetup(new FailingController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        mvc.perform(get("/test-failure"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().json("""
                        {
                          "status": 500,
                          "message": "Internal server error",
                          "path": "/test-failure",
                          "errors": {}
                        }
                        """, STRICT));
    }
}
