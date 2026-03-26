package com.github.codebymad.irisbankingai.controller;

import com.github.codebymad.irisbankingai.service.LLMConfigurator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping(value = "/api/v1")
@CrossOrigin(origins = "http://localhost:4200")
public class Query {

    @Autowired
    @Qualifier("ollama")
    private LLMConfigurator llmConfigurator;

    @PostMapping(value = "/query", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public Object query(@RequestBody Map<String,String> query){
        log.info("request: {}", query.get("question"));
        Map<String, Object> generate = llmConfigurator.generate(query);
        String intent = ((JsonNode)generate.get("response")).get("intent").toString();
        log.info("intent: {}", intent);
        switch (intent){
            case "UPDATE_PROFILE" :
                /**
                 * Verify the entities are captured like phone / address
                 * if yes then
                 *   ask LLM to geenrate a message to confirm with USER
                 *   if confirms then call TOOLS LAYER. updated profile
                 *   if doesnt then ask LLM to geenrate a message to confirm to the user
                 *      & if confirm then clear context. exit
                 */
        }
        return generate;
    }
}
