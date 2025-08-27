package com.demo.utils.mail.read;

import com.demo.data.abstracts.AbstractMailReader;
import com.demo.pages.Sites;
import com.demo.utils.Constants;
import com.demo.utils.PlaywrightTools;
import org.testng.Assert;

public class MailReaderMailinator extends AbstractMailReader {

    public MailReaderMailinator(String email) {
        super(email);
    }

    @Override
    public String getTextFromEmail(String recipient, String subject, int timeoutSec) {
        operMailinatorInNewPage();

        Sites.mailinatorPage().typeEmailIntoInputFieldEmail(recipient);
        PlaywrightTools.sleep(Constants.NANO_TIMEOUT);
        Sites.mailinatorPage().clickGoButton();

        if (!Sites.mailinatorPage().isMessageWithSearchedSubjectInBoxEmailVisible(subject, timeoutSec))
            Assert.fail("No email found with subject: " + subject);
        Sites.mailinatorPage().clickOnMessageWithSearchedSubjectInBoxEmail(subject);

        Sites.mailinatorPage().switchToIframeMessage();
        String messageText = Sites.mailinatorPage().getMessageBodyText();
        logInfo(messageText);
        PlaywrightTools.switchToDefaultContent();
        return messageText;
    }

    //private methods

    private void operMailinatorInNewPage() {
        PlaywrightTools.openUrlInNewWindow(Constants.MAILINATOR_URL);
    }

    private void closeMailinatorTab() {
        PlaywrightTools.closeCurrentTab();
    }
}
