package main.java.com.encryptedchat.chats;

import main.java.com.encryptedchat.model.Message;

import java.util.Date;

public class MessageDTO {
    private final long id;
    private final String username;
    private final String content;
    private final Date date;

    public MessageDTO(Message message, String newContent) {
        this.id = message.getId();
        this.username = message.getSender().getUsername();
        this.content = newContent;
        this.date = message.getTime();
    }

    public MessageDTO(Message message) {
        this.id = message.getId();
        this.username = message.getSender().getUsername();
        this.content = message.getContent();
        this.date = message.getTime();
    }

    public long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getContent() {
        return content;
    }

    public Date getDate() {
        return date;
    }
}
