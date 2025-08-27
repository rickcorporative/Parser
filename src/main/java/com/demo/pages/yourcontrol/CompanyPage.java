package com.demo.pages.yourcontrol;

import com.demo.core.base.PageTools;
import com.demo.utils.Constants;
import com.microsoft.playwright.Page;
import io.qameta.allure.Step;

import java.util.*;
import java.util.stream.Collectors;

public class CompanyPage extends PageTools {
    // Локаторы
    private String contactLocator   = "(//tr[th[normalize-space(text())='%s']]//td)[1]";
    private String fullNameLocator  = "(//tr[th[contains(text(), 'батькові фізичної особи')]]//td[@id='count-copy']//a)[1]";
    private String shortNameLocator = "//tr[th[normalize-space(text())='Скорочена назва']]//td//div[1]";
    private String edrpouLocator    = "//tr[th[normalize-space(text())='Код ЄДРПОУ']]//td//div[1]";
    private String managerField     = "//td[@id='file-managers']//a";


    // Стоп-слова для очистки менеджеров
    private static final Set<String> STOPWORDS = Set.of(
            "Відкрити в пошуку", "Открыть в поиске", "Open in search"
    );

    public CompanyPage() { super(); }
    public CompanyPage(Page page) { super(page); }

    // ===== helpers =====
    private String norm(String s) {
        if (s == null) return "";
        String x = s.replace('\u00A0',' ')
                .replace('\u2007',' ')
                .replace('\u202F',' ')
                .replace('\t',' ')
                .replace('\r',' ')
                .replace('\n',' ');
        return x.replaceAll("\\s+", " ").trim();
    }

    private List<String> cleanDistinct(List<String> raw) {
        if (raw == null) return Collections.emptyList();
        LinkedHashSet<String> seen = new LinkedHashSet<>();
        for (String s : raw) {
            String v = norm(s);
            if (!v.isEmpty() && !STOPWORDS.contains(v)) {
                seen.add(v);
            }
        }
        return new ArrayList<>(seen);
    }

    // ===== getters =====
    @Step("Get manager name")
    public String getManagerName() {
        try {
            if (!isFirstElementVisibleCheckEverySecond(managerField, Constants.SMALL_TIMEOUT)) {
                return "Нет имени руководителя";
            }
            List<String> managers = cleanDistinct(getElementsText(managerField));
            return managers.isEmpty() ? "" : String.join("; ", managers);
        } catch (Exception e) {
            return "Нет имени руководителя";
        }
    }

    @Step("Get company location")
    public String getCompanyLocation() {
        try {
            return getElementInnerText(contactLocator, "Адреса:");
        } catch (Exception e) {
            return "";
        }
    }

    @Step("Get company short name")
    public String getCompanyShortName() {
        try {
            if (isElementVisibleCheckEverySecond(shortNameLocator,Constants.SMALL_TIMEOUT)) {
                return norm(getElementInnerText(shortNameLocator));
            } return "Нет сокращенного имени";
        } catch (Exception e) {
            return "Нет сокращенного имени";
        }
    }

    @Step("Get company full name")
    public String getCompanyFullName() {
        try {
            if (isElementVisibleCheckEverySecond(fullNameLocator, Constants.SMALL_TIMEOUT)) {
                return getElementInnerText(fullNameLocator);
            } return "";
        } catch (Exception e) {
            return "";
        }
    }

    @Step("Get edrpou")
    public String getEdrpou() {
        try {
            if (isElementVisibleCheckEverySecond(edrpouLocator,Constants.SMALL_TIMEOUT)) {
                return norm(getElementInnerText(edrpouLocator));
            } return "Без ЄДРПОУ";
        } catch (Exception e) {
            return "Без ЄДРПОУ";
        }
    }

    @Step("Get company phone(s)")
    public String getCompanyPhone() {
        try {
            if (!isFirstElementVisibleCheckEverySecond(contactLocator, Constants.SMALL_TIMEOUT, "Телефон:")) {
                return "";
            }

            List<String> phones = getElementsText(contactLocator, "Телефон:")
                    .stream()
                    .map(this::norm)          // чистим
                    .filter(p -> !p.isEmpty()) // убираем пустые
                    .distinct()                // убираем дубли
                    .collect(Collectors.toList());

            return phones.isEmpty() ? "" : String.join("; ", phones);

        } catch (Exception e) {
            return "Без телефона";
        }
    }
}
