package main.java.com.encryptedchat.database;


import main.java.com.encryptedchat.model.Chat;
import main.java.com.encryptedchat.model.Message;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface MessageRepository extends CrudRepository<Message, Long> {
    List<Message> findByChat(Chat chat);
}

