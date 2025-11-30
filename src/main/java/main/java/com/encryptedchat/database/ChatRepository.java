package main.java.com.encryptedchat.database;


import main.java.com.encryptedchat.model.Chat;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface ChatRepository extends CrudRepository<Chat, Long> {
}