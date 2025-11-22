package com.sebin.controller;

import com.sebin.model.ScrapedResult;
import com.sebin.service.FinanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/finance")
@RequiredArgsConstructor
public class financeController {

    private final FinanceService financeService;

    // 배당금 조회하는 로직
    @GetMapping("/dividend/{companyName}")
    public ResponseEntity<ScrapedResult> searchFinance(@PathVariable String companyName){
        ScrapedResult scrapedResult = financeService.getDividendByCompanyName(companyName);

        return ResponseEntity.ok(scrapedResult);
    }

}
