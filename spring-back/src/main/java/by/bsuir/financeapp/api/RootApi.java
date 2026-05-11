package by.bsuir.financeapp.api;

import by.bsuir.financeapp.service.RootService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class RootApi {

    private final RootService rootService;

    public RootApi(RootService rootService) {
        this.rootService = rootService;
    }

    @GetMapping("/")
    public Map<String, String> root() {
        return rootService.root();
    }
}
