package dev.samples.circle;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;
import static org.junit.jupiter.api.Assertions.*;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc
@SpringBootTest(properties="spring.datasource.url=jdbc:h2:mem:circle;DB_CLOSE_DELAY=-1")
class CircleApiTest {
    @Autowired MockMvc api;

    @Autowired org.springframework.jdbc.core.JdbcTemplate db;
    @Autowired CircleApi service;

    @Test void sameOrderCannotAddTwoTerms() throws Exception {
        String base = "/api/demo/lin/photo";
        api.perform(get(base)).andExpect(jsonPath("$.lesson.article").doesNotExist());
        var request = new CircleApi.Request("token1");
        long id = service.checkout("lin","photo",request);
        assertEquals(id,service.checkout("lin","photo",request));
        api.perform(post("/api/demo/yu/photo/orders/"+id+"/simulate")).andExpect(status().isNotFound());
        service.simulate("lin","photo",id);
        long first = service.read("lin","photo").until();
        service.simulate("lin","photo",id);
        assertEquals(first,service.read("lin","photo").until());
        api.perform(get(base)).andExpect(jsonPath("$.lesson.article").isNotEmpty());
        assertFalse(service.read("lin","writing").active());
        long renew = service.checkout("lin","photo",new CircleApi.Request("token2"));
        service.simulate("lin","photo",renew);
        assertEquals(first+CircleApi.TERM,service.read("lin","photo").until());
    }

    @Test void expiredReaderOnlySeesPreview() throws Exception {
        db.update("UPDATE memberships SET until_ms=1 WHERE reader='yu' AND club='writing'");
        api.perform(get("/api/demo/yu/writing")).andExpect(jsonPath("$.active").value(false))
            .andExpect(jsonPath("$.lesson.article").doesNotExist());
    }

    @Test void unknownReaderAndBadOrder() throws Exception {
        api.perform(get("/api/demo/abc/photo")).andExpect(status().isNotFound());
        api.perform(post("/api/demo/yu/writing/orders").contentType("application/json").content("{}"))
            .andExpect(status().isBadRequest());
    }
}
