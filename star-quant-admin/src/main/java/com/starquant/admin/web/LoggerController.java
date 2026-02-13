package com.starquant.admin.web;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "日志管理")
@Slf4j
@CrossOrigin
@RequestMapping("/api/logger")
@RestController
@RequiredArgsConstructor
public class LoggerController {
}
