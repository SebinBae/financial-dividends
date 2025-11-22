package com.sebin.scheduler;

import com.sebin.entity.CompanyEntity;
import com.sebin.entity.DividendEntity;
import com.sebin.model.Company;
import com.sebin.model.ScrapedResult;
import com.sebin.model.constants.CacheKey;
import com.sebin.repository.CompanyRepository;
import com.sebin.repository.DividendRepository;
import com.sebin.scraper.Scraper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
@EnableCaching
public class ScraperScheduler {

    private final CompanyRepository companyRepository;
    private final Scraper yahooFinanceScraper;
    private final DividendRepository dividendRepository;


    // redis의 finance에 해당되는 데이터는 전부 비운다는 뜻임.
    // redis의 prefix에 해당되던 값인 finance임.

    @CacheEvict(value = CacheKey.KEY_FINANCE, allEntries = true)
    @Scheduled(cron = "${scheduler.cron.yahoo}")
    public void yahooFinanceScheduling(){
        log.info("scraping scheduler is started");
        // 저장된 회사 목록을 조회
        List<CompanyEntity> companies = this.companyRepository.findAll();
        // 회사마다 배당금 정보를 새로 스크래핑
        for(var company : companies){
            ScrapedResult scrapedResult = this.yahooFinanceScraper.scrap(Company.builder().name(company.getName()).ticker(company.getTicker()).build());
            // 스크래핑한 배당금 정보 중 데이터베이스에 없는 값은 저장
            scrapedResult.getDividends().stream().map(e -> new DividendEntity(company.getId(), e))
                    .forEach(e -> { boolean exists = this.dividendRepository.existsByCompanyIdAndDate(e.getCompanyId(), e.getDate());
                        if(!exists){
                            this.dividendRepository.save(e);
                            log.info("insert new dividend -> " + e.toString());
                        }
                    }
                    );

            // 연속적으로 스크래핑 대상 사이트 서버에 요청 날리지 않도록 일시정지
            try {
                Thread.sleep(3000);
            }catch(InterruptedException e){
                e.printStackTrace();
            }
        }


    }

}
