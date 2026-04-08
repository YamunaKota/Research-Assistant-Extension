package com.research.researchassistant;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class ResearchService {
    @Value("${gemini.api.url}")
    String geminiApiUrl;
    @Value("${gemini.api.key}")
    String geminiApiKey;
    private final WebClient webClient;
    private final ObjectMapper objectMapper;
    public ResearchService(){
        this.webClient=WebClient.builder().build();
        this.objectMapper=new ObjectMapper();
    }

    public String processContent(ResearchRequest request){
        //build prompt
        String prompt = buildPrompt(request);
        //query the API
        Map<String,Object> requestBody=Map.of(
            "contents",new Object[]{
                Map.of("parts",new Object[]{
                    Map.of("text",prompt)
                })
            }
        );
        String response = webClient.post()
        .uri(geminiApiUrl+geminiApiKey)
        .bodyValue(requestBody).retrieve()
        .bodyToMono(String.class).block();
        //parse the response
        //return response


        return extractTextFromResponse(response);
    }
    public String extractTextFromResponse(String response){
        try{
            GeminiResponse geminiResponse=objectMapper.readValue(response, GeminiResponse.class);
            if(geminiResponse.getCandidates()!=null && !geminiResponse.getCandidates().isEmpty()){
                GeminiResponse.Candidate firsCandidate = geminiResponse.getCandidates().get(0);
                if(firsCandidate.getContent()!=null &&
                              firsCandidate.getContent().getParts()!=null &&
                            !firsCandidate.getContent().getParts().get(0).getText().isEmpty()){
                                return firsCandidate.getContent().getParts().get(0).getText();

                            }
                

            }
            return "No content found in response";
 
        }catch(Exception e){
            return ("Error parsing Response"+e.getMessage());
        }
        
    }
    public String buildPrompt(ResearchRequest request){
        StringBuilder prompt =new StringBuilder();
        switch(request.getOperation()){
            case "summarize":
                prompt.append("provide a clear and consice summary of the following text in a few sentences:\n");
                break;
            case "":
                prompt.append("Based on the related content suggest related topics and further reading.Format the response with clear headings and bullet points\n");
                break;
            default:
                throw new IllegalArgumentException("Unknown Operation : "+request.getOperation());
        }
        prompt.append(request.getContent());
        return prompt.toString();
    }

}
