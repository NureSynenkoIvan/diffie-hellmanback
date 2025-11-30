package main.java.com.encryptedchat.chats;

public  class ParticipantDTO {
    private Long id;
    private String username;
    private String profilePicture;

    public ParticipantDTO(Long id, String username, String profilePicture) {
        this.id = id;
        this.username = username;
        this.profilePicture = profilePicture;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getProfilePicture() {
        return profilePicture;
    }
}