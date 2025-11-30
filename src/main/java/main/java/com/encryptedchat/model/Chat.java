package main.java.com.encryptedchat.model;


import jakarta.persistence.Entity;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Id;

import java.util.ArrayList;
import java.util.List;

@Entity
public class Chat {
    @Id
    private long id;
    @ManyToMany
    private List<User> participants;
    @OneToMany
    private List<Message> messages;
    private String name;
    private String type;
    private String privateKey;

    public Chat() {}

    public Chat(long id, List<User> participants, String name, String type) {
        this.id = id;
        this.participants = participants;
        this.name = name;
        this.type = type;

        this.messages = new ArrayList<>();
        setPrivateKey();
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public List<User> getParticipants() { return participants; }
    public void setParticipants(List<User> participants) {
        this.participants = participants;
        for (User u : participants) {
            if (u.getChats() == null) {
                u.setChats(new ArrayList<>());
                u.getChats().add(this);
            } else if (!u.getChats().contains(this)) {
                u.getChats().add(this);
            }
        }
    }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getPrivateKey() { return privateKey; }
    public List<Message> getMessages() { return messages; }
    public void setMessages(List<Message> messages) { this.messages = messages; }

    public void setPrivateKey() {
        StringBuilder combinedPrivateKey = new StringBuilder();
        participants
                .stream()
                .map(User::getId)
                .forEach(combinedPrivateKey::append);
        this.privateKey = combinedPrivateKey.toString();
    }

    public void addToMessages(Message message) {
        this.messages.add(message);
    }
}