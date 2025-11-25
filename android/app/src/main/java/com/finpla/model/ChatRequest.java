package com.finpla.model;

public class ChatRequest {
    public String prompt;
    public String context;
    
    public ChatRequest(String prompt, String context) {
        this.prompt = prompt;
        this.context = context;
    }
    
    public ChatRequest(String prompt) {
        this.prompt = prompt;
        this.context = "";
    }
}
