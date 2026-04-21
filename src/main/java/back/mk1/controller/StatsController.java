package back.mk1.controller;

import back.mk1.security.CurrentUserService;
import back.mk1.service.StatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.Map;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

@RestController
@RequestMapping("/stats")
@RequiredArgsConstructor
public class StatsController {

    private final StatsService statsService;
    private final CurrentUserService currentUserService;

    @GetMapping("/daily")
    public ResponseEntity<Map<String, Object>> daily(@RequestParam("fecha") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        Long uid = currentUserService.getCurrentUserId().orElse(null);
        if (uid == null) return ResponseEntity.status(401).build();
        return ResponseEntity.ok(statsService.daily(uid, fecha));
    }

    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> summary(
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        Long uid = currentUserService.getCurrentUserId().orElse(null);
        if (uid == null) return ResponseEntity.status(401).build();
        validateRange(from, to);
        return ResponseEntity.ok(statsService.summary(uid, from, to));
    }

    @GetMapping("/trend/completion")
    public ResponseEntity<Map<String, Object>> completionTrend(
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(value = "bucket", defaultValue = "day") String bucket
    ) {
        Long uid = currentUserService.getCurrentUserId().orElse(null);
        if (uid == null) return ResponseEntity.status(401).build();
        validateRange(from, to);
        if (!"day".equalsIgnoreCase(bucket) && !"week".equalsIgnoreCase(bucket)) {
            throw new ResponseStatusException(BAD_REQUEST, "bucket must be one of: day, week");
        }
        return ResponseEntity.ok(statsService.completionTrend(uid, from, to, bucket));
    }

    @GetMapping("/metas/performance")
    public ResponseEntity<Map<String, Object>> metasPerformance(
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(value = "sort", defaultValue = "completionRate") String sort
    ) {
        Long uid = currentUserService.getCurrentUserId().orElse(null);
        if (uid == null) return ResponseEntity.status(401).build();
        validateRange(from, to);
        if (!"completionRate".equalsIgnoreCase(sort) && !"completed".equalsIgnoreCase(sort) && !"scheduled".equalsIgnoreCase(sort)) {
            throw new ResponseStatusException(BAD_REQUEST, "sort must be one of: completionRate, completed, scheduled");
        }
        return ResponseEntity.ok(statsService.metasPerformance(uid, from, to, sort));
    }

    @GetMapping("/objetivos/performance")
    public ResponseEntity<Map<String, Object>> objetivosPerformance(
            @RequestParam("from") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam("to") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(value = "sort", defaultValue = "completionRate") String sort,
            @RequestParam(value = "limit", defaultValue = "20") int limit
    ) {
        Long uid = currentUserService.getCurrentUserId().orElse(null);
        if (uid == null) return ResponseEntity.status(401).build();
        validateRange(from, to);
        if (!"completionRate".equalsIgnoreCase(sort) && !"completed".equalsIgnoreCase(sort) && !"scheduled".equalsIgnoreCase(sort)) {
            throw new ResponseStatusException(BAD_REQUEST, "sort must be one of: completionRate, completed, scheduled");
        }
        if (limit <= 0 || limit > 100) {
            throw new ResponseStatusException(BAD_REQUEST, "limit must be between 1 and 100");
        }
        return ResponseEntity.ok(statsService.objetivosPerformance(uid, from, to, sort, limit));
    }

    @GetMapping("/streak")
    public ResponseEntity<Map<String, Object>> streak() {
        Long uid = currentUserService.getCurrentUserId().orElse(null);
        if (uid == null) return ResponseEntity.status(401).build();
        return ResponseEntity.ok(statsService.streak(uid));
    }

    @GetMapping("/calendar")
    public ResponseEntity<Map<String, Object>> calendar(@RequestParam("month") String month) {
        Long uid = currentUserService.getCurrentUserId().orElse(null);
        if (uid == null) return ResponseEntity.status(401).build();
        try {
            YearMonth ym = YearMonth.parse(month);
            return ResponseEntity.ok(statsService.calendar(uid, ym));
        } catch (DateTimeParseException ex) {
            throw new ResponseStatusException(BAD_REQUEST, "month must use YYYY-MM format");
        }
    }

    private void validateRange(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new ResponseStatusException(BAD_REQUEST, "from must be <= to");
        }
    }
}

