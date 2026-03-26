package com.github.codebymad.irisbankingai.service;

import java.util.Map;

public interface LLMConfigurator {

    Map<String,Object> generate(Map<String,String> prompt);

}
