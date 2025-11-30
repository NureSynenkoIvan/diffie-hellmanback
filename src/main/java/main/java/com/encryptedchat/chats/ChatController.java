package main.java.com.encryptedchat.chats;

import main.java.com.encryptedchat.database.UserRepository;
import main.java.com.encryptedchat.encryption.MessageEncryptionService;
import main.java.com.encryptedchat.model.Chat;
import main.java.com.encryptedchat.model.Message;
import main.java.com.encryptedchat.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import javax.crypto.SecretKey;
import java.util.*;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/api")
@CrossOrigin
public class ChatController {
    private static class ChatEncryptionData {
        public int p1;
        public int p2;
        public int secretKey;
        public int publicKey;
        public int sharedSecret;

        public ChatEncryptionData() {}
    }

    HashMap<Long, ChatEncryptionData> userIdsAndSecretKeys = new HashMap<>();

    @Autowired
    private ChatService chatService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private long i = 0l;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private MessageEncryptionService messageEncryptionService;

    @GetMapping("/user")
    public User getUser(@RequestParam("username") String username) {
        return chatService.getUserByUsername(username);
    }

    @GetMapping("user/chats")
    public List<ChatDTO> getChats(@RequestParam("userId") Long userId) {
        Optional<User> user = userRepository.findById(userId);
        List<Chat> userChats = user.get().getChats();
        return new ArrayList<>(userChats.stream().map(this::toDTO).toList());
    }

    public ChatDTO toDTO(Chat chat) {
        return new ChatDTO(
                chat.getId(),
                chat.getName(),
                chat.getParticipants().stream().map(this::toDTO).toList()
        );
    }

    public ParticipantDTO toDTO(User user) {
        return new ParticipantDTO(user.getId(), user.getUsername(), user.getProfilePicture());
    }

    @PostMapping("/user/chats")
    public ResponseEntity addChat(@RequestParam("userId") Long userId, @RequestBody Chat chat) {
        try {
            chatService.postChat(chat);
            return ResponseEntity.ok().build();

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestParam("username") String username,
                                   @RequestParam("password") String password) {
        User user = userRepository.findByUsername(username).orElse(null);

        if (user == null) {
            return ResponseEntity.status(401).body("Invalid credentials");
        }

        return ResponseEntity.ok(Map.of(
                "userId", user.getId(),
                "token", UUID.randomUUID().toString()
        ));
    }

    @PutMapping("/user/chats")
    public ResponseEntity updateChat(@RequestParam("userId") Long userId, @RequestBody Chat chat) {
        try {
            chatService.validateChat(userId, chat);
            chatService.updateChat(chat);
            return ResponseEntity.ok().build();

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/user")
    public ResponseEntity deleteUser(
            @RequestParam("userId") Long userId) {
        try {
            chatService.deleteUser(userId);
            return ResponseEntity.ok().build();
        }catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/chat")
    public Chat getChat(@RequestParam("userId") Long userId, @RequestParam("chatId") Long chatId) {
        return chatService.getChat(userId, chatId);
    }

    @GetMapping("chat/messages")
    public List<MessageDTO> getMessages(@RequestParam("userId") Long userId, @RequestParam("chatId") Long chatId) {
        Chat chat = chatService.getChat(userId, chatId);
        List<Message> messages = chatService.getMessagesByChat(chat);

        ChatEncryptionData encryptionData;
        encryptionData = userIdsAndSecretKeys.get(userId);

        int sharedSecret;
        if (encryptionData != null)
            sharedSecret = encryptionData.sharedSecret;
        else {
            sharedSecret = 0;
            return new ArrayList<MessageDTO>();
        }
        var messagesDTOS = messages
                .stream()
                .map(m -> {
                    var encrypted = MessageEncryptionService.encrypt(m.getContent(), sharedSecret+"");
                    return new MessageDTO(m, encrypted);})
                .collect(Collectors.toList());

        return messagesDTOS;
    }

    @GetMapping("/chat/users")
    public List<User> getUsers(@RequestParam("userId") Long chatId) {
        return chatService.getUsersForChat(chatId);
    }

    @PostMapping("chat/messages")
    public ResponseEntity addMessage(
            @RequestParam("userId") Long userId,
            @RequestParam("chatId") Long chatId,
            @RequestBody String content) {
        try {
            Chat chat = chatService.getChat(userId, chatId);
            User user = userRepository.findById(userId).orElse(null);
            if (user != null) {
                int sharedSecret = userIdsAndSecretKeys
                        .get(user.getId())
                        .sharedSecret;
                String decrypted = MessageEncryptionService.decrypt(content, sharedSecret+"");
                chatService.postMessage(chat, user, decrypted);
            }
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Can't add message");
        }
    }

    @DeleteMapping("/chat")
    public ResponseEntity deleteChat(
            @RequestParam("userId") Long userId,
            @RequestParam("chatId") Long chatId) {
        try {
            chatService.deleteChat(userId, chatId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/register")
    public ResponseEntity register(
            @RequestParam ("username") String username,
            @RequestParam ("passwordHash") String passwordHash
    ) {
        System.out.println(passwordEncoder.encode(passwordHash));
        User user = new User();
        user.setId(i);
        i++;
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(passwordHash));
        userRepository.save(user);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/key")
    public ResponseEntity getParams(@RequestParam("userId") Long userId) {
        Map<String, Integer> params = messageEncryptionService.generateParams();
            int secretKey = params.remove("secretKey");
            putToCache(params, userId, secretKey);

        return ResponseEntity.ok().body(params);
    }

    private void putToCache(Map<String, Integer> params, Long userId, int secretKey) {
        ChatEncryptionData encryptionData = new ChatEncryptionData();
        encryptionData.secretKey = secretKey;

        int publicKey = (int) Math.pow(params.get("p2"), secretKey) % params.get("p1");
        params.put("publicKey", publicKey);
        encryptionData.p1 = params.get("p1");
        encryptionData.p2 = params.get("p2");
        encryptionData.publicKey = publicKey;
        userIdsAndSecretKeys.put(userId, encryptionData);
    }

    @PostMapping("/key")
    public ResponseEntity setSharedSecret(@RequestParam("userId") Long userId,
                                          @RequestBody Map<String, Integer> clientPublicKey) {
        ChatEncryptionData enc = userIdsAndSecretKeys.get(userId);
        if (enc != null) {
            enc.sharedSecret = calculateSharedSecret(enc, clientPublicKey.get("publicKey"));
        }
        return ResponseEntity.ok().build();
    }

    private int calculateSharedSecret(ChatEncryptionData enc, int clientPublicKey) {
        return (int) (Math.pow(clientPublicKey, enc.secretKey) % enc.p1);
    }

    /*
    @DeleteMapping("/message")
    public ResponseEntity deleteMessage(@RequestParam("userId") String userId,
                                        @RequestParam("chatId") String chatId,
                                        @RequestParam("messageId") String messageId) {
        try {
            chatService.deleteMessage(userId, chatId, messageId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }*/

}