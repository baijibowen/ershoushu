package com.campus.booktrade.service;

import com.campus.booktrade.dto.MessageDTO;
import com.campus.booktrade.dto.MessageRequest;
import com.campus.booktrade.entity.Book;
import com.campus.booktrade.entity.Message;
import com.campus.booktrade.entity.User;
import com.campus.booktrade.repository.MessageRepository;
import com.campus.booktrade.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MessageService {

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private BookService bookService;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public MessageDTO createMessage(MessageRequest request, User user) {
        Book book = bookService.findEntityById(request.getBookId());
        Message message = Message.builder()
                .book(book)
                .user(user)
                .parentId(request.getParentId())
                .replyToId(request.getReplyToId())
                .content(request.getContent())
                .build();
        message = messageRepository.save(message);
        return toDTO(message);
    }

    public Page<MessageDTO> getMessagesByBookId(Long bookId, Pageable pageable) {
        return messageRepository.findByBookIdOrderByCreatedAtDesc(bookId, pageable).map(this::toDTO);
    }

    public Page<MessageDTO> getMessagesByUserId(Long userId, Pageable pageable) {
        return messageRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable).map(this::toDTO);
    }

    private MessageDTO toDTO(Message message) {
        MessageDTO dto = new MessageDTO();
        dto.setId(message.getId());
        dto.setBookId(message.getBook().getId());
        dto.setUserId(message.getUser().getId());
        dto.setUserName(message.getUser().getName());
        dto.setUserAvatar(message.getUser().getAvatar());
        dto.setParentId(message.getParentId());
        dto.setReplyToId(message.getReplyToId());
        if (message.getReplyToId() != null) {
            messageRepository.findById(message.getReplyToId()).ifPresent(replyMsg ->
                    dto.setReplyToName(replyMsg.getUser().getName()));
        }
        dto.setContent(message.getContent());
        dto.setCreatedAt(message.getCreatedAt());
        return dto;
    }
}
