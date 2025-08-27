package com.demo.pages;

import com.demo.core.logger.DefaultLogger;
import com.demo.pages.testSite.TestPage;
import com.demo.pages.tools.MailinatorPage;
import com.demo.pages.yourcontrol.YourControlPages;

public class Sites extends DefaultLogger {
    /**
     * Pages
     */
    private static YourControlPages yourControlPages;
    private static MailinatorPage mailinatorPage;

    /**
     * This function return an instance of `YourControlPages`
     */
    public static YourControlPages yourControlPages(){
        if(yourControlPages == null) {
            yourControlPages = new YourControlPages();
        }
        return yourControlPages;
    }

    /**
     * This function returns an instance of `MailinatorPage`
     */

    public static MailinatorPage mailinatorPage() {
        if (mailinatorPage == null) {
            mailinatorPage = new MailinatorPage();
        }
        return mailinatorPage;
    }
}
