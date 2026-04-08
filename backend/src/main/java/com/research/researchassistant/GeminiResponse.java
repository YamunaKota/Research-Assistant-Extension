package com.research.researchassistant;


import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class GeminiResponse {
    
    public  List<Candidate> candidates;
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Candidate {
        private Content content; 

    }
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Content{
        private List<Parts> parts;
    }
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Parts{
        public String text;

    }

    
}
