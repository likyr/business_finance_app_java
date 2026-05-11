package by.bsuir.financeapp.service;

import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class RootService {
    public Map<String, String> root() {
        return Map.of("message", "Backend API is running");
    }
}
