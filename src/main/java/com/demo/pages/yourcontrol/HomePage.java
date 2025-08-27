package com.demo.pages.yourcontrol;

import com.demo.core.base.PageTools;
import com.demo.data.SiteContext;
import com.demo.utils.Constants;
import com.demo.utils.CsvWriter;
import com.demo.utils.PlaywrightTools;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import io.qameta.allure.Step;

import java.util.Random;

import static com.demo.core.config.PlaywrightConfig.getPage;

public class HomePage extends PageTools {
    protected SiteContext siteContext = new SiteContext(1,1);
    private String input = "//input[@id='q']";
    private String searchButton = "//button[@id='search-submit']";
    private String companyBlock = "//div[@class='search-item-block']";
    private String companyLink = "//a[contains(@href, 'contractor/')]";
    private String companyKved = "//div[@id='activity-qa']";
    private String filterKvedSelect = "//button[text()='Види діяльності']";
    private String kvedOption = "//label[@title='%s']";
    private String cross = "//span[contains(@class, 'mdi mdi-close yc-dialog-close')]";
    private String[] requiredKveds = {"10.71", "10.72", "56.10", "56.30", "47.11", "47.29", "47.25", "96.09", "52.11.0", "55.30.2"};

    @Step("Open home page")
    public void openHomePage() {
        PlaywrightTools.openUrl(Constants.BASE_URL_MAP.get(siteContext));
    }

    @Step("Type into input")
    public void typeIntoInput(String value){
        type(value, input);
    }

    @Step("ClickSearchButton")
    public void clickSearchButton(){
        click(searchButton, "Пошук");
    }

    @Step("Select kved")
    public void selectKved(String value){
        click(filterKvedSelect);
        click(kvedOption, value);
    }

    @Step("Select kved")
    public void clickCross(){
        click(cross);
    }

    @Step("Parse")
    public void parse(String kved, String query, int page, int product) {
        int pageNum = page;
        int processed = 0;
        int limit = 25;
        int startIndex = product;
        String csvPath = "target/companies.csv";

        Page mainPage = getPage();  // сохраняем ссылку на основной таб

        try (CsvWriter csv = new CsvWriter(csvPath, true, false)) {
            while (processed < limit) {
                String currentUrl = Constants.BASE_URL_MAP.get(siteContext);
                String nextUrl;

                if (currentUrl.contains("&page=")) {
                    nextUrl = currentUrl.replaceAll("&page=\\d+", "&page=" + pageNum);
                } else {
                    nextUrl = currentUrl + "/search/?country=1&q=" + query +
                            (kved.isEmpty() ? "" : "&k%5B%5D=" + kved) + "&s%5B%5D=1&t=0&page=" + pageNum;
                }

                System.out.println("Navigating to: " + nextUrl);
                mainPage.navigate(nextUrl);

                Locator resultBlocks = mainPage.locator(companyBlock);
                int count = resultBlocks.count();

                if (count == 0) {
                    System.out.println("----------------No more companies. Stopping at page " + pageNum);
                    break;
                }

                for (int i = startIndex; i < count && processed < limit; i++) {
                    Locator block = resultBlocks.nth(i);
                    Locator link = block.locator("xpath=." + companyLink);
                    int companyTypeIndex = i + 1;

                    String companyType = "((" + companyBlock + ")[" + companyTypeIndex + "])" + companyKved;

                    if (isElementVisibleCheck(companyType, 1)) {
                        String companyTypeText = getElementInnerText(companyType);
                        for (String requiredKved : requiredKveds) {
                            if (companyTypeText.contains(requiredKved)) {
                                logInfo("Description of next company is " + requiredKved + ". Opening page...");
                                if (link.isVisible()) {
                                    String href = link.getAttribute("href");
                                    if (href != null) {
                                        if (href.startsWith("/")) {
                                            String baseUrl = mainPage.url().split("/", 4)[0] + "//" +
                                                    mainPage.url().split("/", 4)[2];
                                            href = baseUrl + href;
                                        }

                                        logInfo("-------Start processing company------");

                                        Page newPage = mainPage.context().newPage();
                                        newPage.navigate(href);

                                        CompanyPage companyPage = new CompanyPage(newPage);

                                        String fullName = companyPage.getCompanyFullName();
                                        String shortName = companyPage.getCompanyShortName();
                                        String erdpou = companyPage.getEdrpou();
                                        String location = companyPage.getCompanyLocation();
                                        String managerName = companyPage.getManagerName();
                                        String phones = companyPage.getCompanyPhone();

                                        csv.writeRow(fullName, shortName, managerName,
                                                phones, erdpou, location, href);
                                        csv.flush();

                                        newPage.close();

                                        processed++;
                                        System.out.println("✅ Обработано компаний: " + processed);

                                        mainPage.navigate(nextUrl);
                                    }
                                }
                            }
                        }
                    } else {
                        logInfo("Description of next company is not visible. Skipping it...");
                    }
                }

                startIndex = 0;
                pageNum++;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        PlaywrightTools.sleep(5);
    }




    private void humanPause() {
        try {
            int delay = 1000 + new Random().nextInt(4000); // от 1 до 5 секунд
            Thread.sleep(delay);

            // иногда двигаем мышь случайно
            if (new Random().nextBoolean()) {
                int x = 100 + new Random().nextInt(800);
                int y = 100 + new Random().nextInt(600);
                getPage().mouse().move(x, y);
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

}
