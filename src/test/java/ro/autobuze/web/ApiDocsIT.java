package ro.autobuze.web;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import ro.autobuze.TestcontainersConfiguration;

/** Documentația API (D-074): doar endpoint-urile JSON din C-001…C-004, fără paginile Thymeleaf. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ApiDocsIT {

    @Autowired
    MockMvc mvc;

    @Test
    void theSpecListsTheJsonEndpointsOfTheContracts() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/statii'].get").exists())                 // C-003
                .andExpect(jsonPath("$.paths['/api/statii/aproape'].get").exists())         // C-003
                .andExpect(jsonPath("$.paths['/api/statii/{stopId}/plecari'].get").exists()) // C-002
                .andExpect(jsonPath("$.paths['/api/planificator'].get").exists())           // C-004
                .andExpect(jsonPath("$.paths['/admin/import'].post").exists())              // C-001
                .andExpect(jsonPath("$.paths['/admin/import'].post.parameters[?(@.in == 'header')]").exists())
                .andExpect(jsonPath("$.paths['/admin/import'].post.description", containsString("C-001")))
                .andExpect(jsonPath("$.paths['/api/planificator'].get.description", containsString("C-004")));
    }

    @Test
    void theSpecLeavesOutTheHtmlPages() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(jsonPath("$.paths['/statie/{stopId}']").doesNotExist())
                .andExpect(jsonPath("$.paths['/admin']").doesNotExist())
                .andExpect(jsonPath("$.paths['/admin/importa']").doesNotExist())
                .andExpect(jsonPath("$.paths['/raport']").doesNotExist())
                .andExpect(jsonPath("$.paths['/planificator']").doesNotExist());
    }

    @Test
    void swaggerUiIsServed() throws Exception {
        mvc.perform(get("/swagger-ui.html"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", containsString("swagger-ui/index.html")));
    }
}
