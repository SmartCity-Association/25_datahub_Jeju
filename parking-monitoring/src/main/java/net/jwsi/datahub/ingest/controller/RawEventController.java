package net.jwsi.datahub.ingest.controller;

import java.time.Duration;
import java.util.List;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import net.jwsi.datahub.common.api.ApiResponse;
import net.jwsi.datahub.common.code.SensorKind;
import net.jwsi.datahub.ingest.service.RawEventService;
import net.jwsi.datahub.ingest.service.SnapshotService;
import net.jwsi.datahub.ingest.vo.RawEvent;
import net.jwsi.datahub.ingest.vo.RawEventSearch;
import net.jwsi.datahub.ingest.vo.Snapshot;

@RestController
@RequestMapping("/api/event")
@RequiredArgsConstructor
public class RawEventController {
    private final RawEventService rawEventService;
    private final SnapshotService snapshotService;

    @GetMapping("/list")
    public ApiResponse<List<RawEvent>> list(RawEventSearch search) {
        search.checkRange();
        return ApiResponse.page(rawEventService.list(search), rawEventService.count(search));
    }

    @GetMapping("/snapshot")
    public ResponseEntity<byte[]> snapshot(@RequestParam SensorKind sensorKind, @RequestParam long evtNo) {
        Snapshot snapshot = snapshotService.find(sensorKind, evtNo);
        if (snapshot == null) {
            return ResponseEntity.notFound().cacheControl(CacheControl.maxAge(Duration.ofMinutes(1)).cachePrivate()).build();
        }
        return ResponseEntity.ok()
                .contentType(snapshot.type())
                .cacheControl(CacheControl.maxAge(Duration.ofDays(1)).cachePrivate())
                .body(snapshot.bytes());
    }
}
