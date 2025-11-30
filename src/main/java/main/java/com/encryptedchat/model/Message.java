package main.java.com.encryptedchat.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

import java.util.Date;

@Entity
public class Message {
    @Id
    private long id;
    @ManyToOne
    private Chat chat;
    @ManyToOne
    private User sender;
    private String content;
    private Date time;

    public Message() {
    }

    public Message(long id, Chat chat, User sender, String content, Date time) {
        this.id = id;
        this.chat = chat;
        this.sender = sender;
        this.content = content;
        this.time = time;
        chat.addToMessages(this);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Date getTime() {
        return time;
    }

    public void setTime(Date time) {
        this.time = time;
    }

    public Chat getChat() {
        return chat;
    }

    public void setChat(Chat chat) {
        this.chat = chat;
    }

    public User getSender() {
        return sender;
    }

    public void setSender(User sender) {
        this.sender = sender;
    }
}
