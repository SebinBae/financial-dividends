package com.sebin.scraper;

import com.sebin.model.ScrapedResult;
import com.sebin.model.Company;

public interface Scraper {
    Company scrapCompanyByTicker(String ticker);
    ScrapedResult scrap(Company company);
}
