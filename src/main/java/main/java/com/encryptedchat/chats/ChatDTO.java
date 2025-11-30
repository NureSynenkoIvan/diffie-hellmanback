package main.java.com.encryptedchat.chats;

import java.util.List;

public class ChatDTO {
    private Long id;
    private String name;
    private List<ParticipantDTO> participants;

    public ChatDTO(Long id, String name, List<ParticipantDTO> participants) {
        this.id = id;
        this.name = name;
        this.participants = participants;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<ParticipantDTO> getParticipants() {
        return participants;
    }
}