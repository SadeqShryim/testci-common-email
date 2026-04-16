package org.apache.commons.mail;

import java.util.Map;

/**
 * Concrete subclass of Email used for testing.
 * Email is abstract so we need this to instantiate it in tests.
 * 
 * @author Sadeq Shryim
 */
public class EmailConcrete extends Email {

    /**
     * Simple setMsg implementation required by the abstract contract.
     */
    @Override
    public Email setMsg(String msg) throws EmailException {
        if (msg == null || msg.isEmpty()) {
            throw new EmailException("Invalid message supplied");
        }
        setContent(msg, EMAIL_BODY);
        return this;
    }

    /**
     * Expose headers map for test verification.
     */
    public Map<String, String> getHeaders() {
        return this.headers;
    }
}
