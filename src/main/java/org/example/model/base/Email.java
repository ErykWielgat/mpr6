package org.example.model.base;

public class Email {
    private final String recipient;
    private final String subject;
    private final String content;

    public Email(String recipient, String subject, String content) {
        this.recipient = recipient;
        this.subject = subject;
        this.content = content;
    }

    public String getRecipient() { return recipient; }
    public String getSubject() { return subject; }
    public String getContent() { return content; }
}