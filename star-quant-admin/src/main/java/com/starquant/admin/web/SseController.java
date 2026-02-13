package com.starquant.admin.web;

import com.starquant.admin.config.SseSessionManager;
import com.starquant.core.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Tag(name = "服务端推送")
@Slf4j
@CrossOrigin
@RequestMapping("/api/sse")
@RestController
@RequiredArgsConstructor
public class SseController {

    private final SseSessionManager session;

    @Operation(summary = "建立连接")
    @GetMapping(value = "/subscribe/{id}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter subscribe(@PathVariable("id") String id) {
        return session.connect(id);
    }

    @Operation(summary = "发送事件")
    @PostMapping(value = "/send/{id}")
    public R<Void> send(@PathVariable("id") String id, String text) {
        session.send(id, text);
        return R.empty();
    }

    @Operation(summary = "关闭连接")
    @GetMapping(value = "/close/{id}")
    public R<Void> close(@PathVariable("id") String id) {
        session.close(id);
        return R.empty();
    }
}
