package com.sebin.service;

import com.sebin.entity.CompanyEntity;
import com.sebin.entity.DividendEntity;
import com.sebin.exception.impl.NoCompanyException;
import com.sebin.model.Company;
import com.sebin.model.Dividend;
import com.sebin.model.ScrapedResult;
import com.sebin.model.constants.CacheKey;
import com.sebin.repository.CompanyRepository;
import com.sebin.repository.DividendRepository;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FinanceService {

    private static final Logger log = LogManager.getLogger(FinanceService.class);
    private final CompanyRepository companyRepository;
    private final DividendRepository dividendRepository;

    // 레디스 서버에 저장되는 key & value와 다른 의미임.
    @Cacheable(key = "#companyName", value = CacheKey.KEY_FINANCE)
    public ScrapedResult getDividendByCompanyName(String companyName){

        log.info("search company " + companyName);
        // 1. 회사명을 기준으로 회사 정보를 조회할 것
        CompanyEntity company = this.companyRepository.findByName(companyName).orElseThrow(NoCompanyException::new);
        // 2. 조회된 회사의 ID로 배당금 정보를 조회
        List<DividendEntity> dividendsEntities = this.dividendRepository.findAllByCompanyId(company.getId());
        // 3. 조회된 회사 정보 + 배당금 리스트를 ScrapedResult 타입으로 변환
        // entity -> List로 매핑

        List<Dividend> dividends = new ArrayList<>();
        for(var entity : dividendsEntities){
            dividends.add(Dividend.builder().date(entity.getDate()).dividend(entity.getDividend()).build());
        }
        return new ScrapedResult(Company.builder()
                .ticker(company.getTicker()).name(company.getName()).build(),
                dividends);
    }
}
