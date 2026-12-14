package net.jwsi.datahub.auth.config;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import net.jwsi.datahub.auth.service.WritePermission;
import net.jwsi.datahub.common.api.ApiException;
import net.jwsi.datahub.common.api.ApiExceptionHandler;
import net.jwsi.datahub.master.controller.DeviceController;
import net.jwsi.datahub.master.service.DeviceService;
import net.jwsi.datahub.situation.controller.RuleController;
import net.jwsi.datahub.situation.service.RuleService;

class WritePermissionInterceptorTest {
    private final WritePermission permission = mock(WritePermission.class);
    private final DeviceService devices = mock(DeviceService.class);
    private final RuleService rules = mock(RuleService.class);
    private final MockMvc mvc = MockMvcBuilders
            .standaloneSetup(new DeviceController(devices), new RuleController(rules))
            .addInterceptors(new WritePermissionInterceptor(permission))
            .setControllerAdvice(new ApiExceptionHandler())
            .build();

    private void deny(String menuUrl) {
        doThrow(new ApiException(HttpStatus.FORBIDDEN, "권한 없음")).when(permission).require(menuUrl);
    }

    @Test
    void saveWithoutPermissionIsForbiddenBeforeValidation() throws Exception {
        deny("/ops/device");

        mvc.perform(post("/api/device/save").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());

        verify(devices, never()).save(any());
    }

    @Test
    void saveWithPermissionReachesValidation() throws Exception {
        mvc.perform(post("/api/device/save").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());

        verify(permission).require("/ops/device");
    }

    @Test
    void ruleReloadNeedsWritePermission() throws Exception {
        deny("/ops/rule");

        mvc.perform(post("/api/rule/reload")).andExpect(status().isForbidden());

        verify(rules, never()).evict();
    }

    @Test
    void readingIsNotGuarded() throws Exception {
        mvc.perform(get("/api/device/list")).andExpect(status().isOk());

        verify(permission, never()).require(any());
    }
}
