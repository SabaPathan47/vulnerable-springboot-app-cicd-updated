package com.owasp.lab.service;

import com.owasp.lab.model.Comment;
import com.owasp.lab.repository.CommentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommentServiceTest {

    @Mock
    private CommentRepository commentRepository;

    @InjectMocks
    private CommentService commentService;

    @Test
    void save_delegatesToRepository() {
        // NOTE: the comment body is persisted and later rendered without
        // escaping (tracked as a stored-XSS finding in
        // SECURITY_ASSESSMENT_REPORT.md). This test only verifies the
        // save delegation, not output encoding.
        Comment comment = new Comment("alice", "<script>alert(1)</script>");
        when(commentRepository.save(comment)).thenReturn(comment);

        Comment result = commentService.save(comment);

        assertThat(result).isEqualTo(comment);
        verify(commentRepository, times(1)).save(comment);
    }

    @Test
    void findAll_returnsAllComments() {
        Comment c1 = new Comment("alice", "first comment");
        Comment c2 = new Comment("bob", "second comment");
        when(commentRepository.findAll()).thenReturn(List.of(c1, c2));

        List<Comment> result = commentService.findAll();

        assertThat(result).hasSize(2).containsExactly(c1, c2);
    }

    @Test
    void findById_returnsComment_whenPresent() {
        Comment comment = new Comment("carl", "hello");
        comment.setId(5L);
        when(commentRepository.findById(5L)).thenReturn(Optional.of(comment));

        Comment result = commentService.findById(5L);

        assertThat(result).isEqualTo(comment);
    }

    @Test
    void findById_returnsNull_whenAbsent() {
        when(commentRepository.findById(404L)).thenReturn(Optional.empty());

        Comment result = commentService.findById(404L);

        assertThat(result).isNull();
    }
}
