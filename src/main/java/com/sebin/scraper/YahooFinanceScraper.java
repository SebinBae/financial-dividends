package com.sebin.scraper;


import com.sebin.model.ScrapedResult;
import com.sebin.model.Company;
import com.sebin.model.Dividend;
import com.sebin.model.constants.Month;
import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class YahooFinanceScraper implements Scraper{

    // "https://finance.yahoo.com/quote/COKE/history/?period1=1605588005&period2=1763354397&frequency=1mo"
    private static final String URL = "https://finance.yahoo.com/quote/%s/history/?period1=%d&period2=%d&frequency=1mo";
    private static final String SUMMARY_URL = "https://finance.yahoo.com/quote/%s?p=%s";

    private static final long START_TIME = 86400; // 60 * 60 * 24
    // 날짜 계산 공식
    // period 2는 현재 시간을 밀리초로 가져온 결과 /1000 값임
    // period 1은 시작날짜고 1년은 31536000초임.

    @Override
    public ScrapedResult scrap(Company company){

        var scrapResult = new ScrapedResult();
        scrapResult.setCompany(company);

        try{
            long now = System.currentTimeMillis() / 1000;

            String url = String.format(URL, company.getTicker(), START_TIME, now);
            // 데이터 너무 많은 이슈로 서버응답이 없어져서 5년치 + Monthly 데이터만 가져옴
            // https://jsoup.org/apidocs/ 에서 jsoup api docs 찾아 볼 수 있음.
            Connection connection = Jsoup.connect(url);
            Document document = connection.get();

            // jsoup에서는 공백은 각각 다른 클래스의미를 가짐. But 나는 하나의 테이블 태그만 고름 -> 아래와 같이 작성해야 함.
            // table.table.yf-1jecxey.noDl.hideOnPrint -> 태그 + 클래스 조합임.
            Element table = document.selectFirst("table.table.yf-1jecxey.noDl.hideOnPrint");
            Element tbody = table.selectFirst("tbody");

            // Parsing 예시 ex)Oct 25, 2024 0.25 Dividend
            Elements rows = tbody.select("tr");

            List<Dividend> dividends = new ArrayList<>();
            for (Element row : rows) {

                Element eventTd = row.selectFirst("td.event");
                if (eventTd != null && eventTd.text().contains("Dividend")) {

                    // ex) Oct 25, 2024 0.25 Dividend
                    String[] splits = row.selectFirst("td").text().split(" ");
                    // Oct -> enum 클래스 Month의 정적 메소드로 정수형으로 변환
                    int month = Month.strToNumber(splits[0]);
                    // "25," -> "25" -> 25로 변환
                    int day = Integer.parseInt(splits[1].replace(",", ""));
                    // 2024
                    int year = Integer.parseInt(splits[2]);

                    String dividendValue = eventTd.selectFirst("span").text();

                    if(month < 0){
                        throw new RuntimeException("Unexpected Month enum value -> " + splits[0]);
                    }
                    dividends.add(Dividend.builder().date(LocalDateTime.of(year, month, day, 0,0)).dividend(dividendValue).build());

                }
            }
            scrapResult.setDividends(dividends);

        }catch (IOException e){
            e.printStackTrace();
        }


        return scrapResult;


    }

    @Override
    public Company scrapCompanyByTicker(String ticker){

        String url = String.format(SUMMARY_URL, ticker, ticker);

        try {
            Document document = Jsoup.connect(url).get();
            Element titleEle = document.getElementsByTag("h1").get(1);
            //System.out.println(titleEle + " 이것은 titleEle");
            String fullTitle = titleEle.text();
            //System.out.println(titleEle + " 이것은 fullTitle");
            String companyName = companyNameParser(fullTitle);

            return Company.builder().ticker(ticker).name(companyName).build();

        }catch (IOException e){
            e.printStackTrace();
        }

        return null;
    }

    private String companyNameParser(String fullName){
        char[] arr = fullName.toCharArray();
        StringBuilder br = new StringBuilder();
        for(char c : arr){
            if(c != '('){
                br.append(c);
            }else {
                break;
            }
        }

        return br.toString();
    }

}
