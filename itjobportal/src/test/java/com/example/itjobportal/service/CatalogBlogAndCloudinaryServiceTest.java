package com.example.itjobportal.service;

import com.cloudinary.Cloudinary;
import com.example.itjobportal.dto.BlogCreateRequest;
import com.example.itjobportal.dto.BlogUpdateRequest;
import com.example.itjobportal.dto.SkillDTO;
import com.example.itjobportal.entity.Blog;
import com.example.itjobportal.entity.BlogCategory;
import com.example.itjobportal.entity.Skill;
import com.example.itjobportal.repository.BlogCategoryRepository;
import com.example.itjobportal.repository.BlogRepository;
import com.example.itjobportal.repository.SkilllRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CatalogBlogAndCloudinaryServiceTest {

    @Mock
    private SkilllRepository skilllRepository;
    @Mock
    private BlogRepository blogRepository;
    @Mock
    private BlogCategoryRepository categoryRepository;
    @Mock
    private Cloudinary cloudinary;

    @InjectMocks
    private SkillService skillService;
    @InjectMocks
    private BlogService blogService;
    @InjectMocks
    private CloudinaryService cloudinaryService;

    @Test
    void skillService_shouldCreateUpdateSearchAndRejectDuplicates() {
        SkillDTO javaDto = SkillDTO.builder().name("Java").build();
        when(skilllRepository.existsByName("Java")).thenReturn(false, true);
        when(skilllRepository.save(any(Skill.class))).thenAnswer(inv -> {
            Skill s = inv.getArgument(0);
            if (s.getId() == null) s.setId(1L);
            return s;
        });

        SkillDTO created = skillService.createSkill(javaDto);
        assertEquals(1L, created.getId());
        assertEquals("Java", created.getName());

        assertEquals(HttpStatus.CONFLICT,
                assertThrows(ResponseStatusException.class, () -> skillService.createSkill(javaDto)).getStatusCode());

        Skill existing = Skill.builder().id(1L).name("Java").build();
        when(skilllRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(skilllRepository.existsByNameAndIdNot("Java 21", 1L)).thenReturn(false);
        SkillDTO updated = skillService.updateSkill(1L, SkillDTO.builder().name("Java 21").build());
        assertEquals("Java 21", updated.getName());

        when(skilllRepository.findByNameContainingIgnoreCase("java")).thenReturn(List.of(existing));
        when(skilllRepository.findAll()).thenReturn(List.of(existing));
        assertEquals(1, skillService.findByNameContainingIgnoreCase("java").size());
        assertEquals(1, skillService.getAllSkill().size());
    }

    @Test
    void blogService_shouldCreateUpdatePublishAndQueryBlogs() {
        BlogCategory cat = BlogCategory.builder().id(3L).categoryName("Career").build();
        when(categoryRepository.findById(3L)).thenReturn(Optional.of(cat));
        when(blogRepository.save(any(Blog.class))).thenAnswer(inv -> {
            Blog b = inv.getArgument(0);
            if (b.getId() == null) b.setId(10L);
            return b;
        });

        BlogCreateRequest createReq = new BlogCreateRequest();
        createReq.setTitle("Spring Tips");
        createReq.setContent("Body");
        createReq.setCategoryId(3L);

        Blog created = blogService.createBlog(createReq, "https://cdn/blog.png");
        assertEquals(10L, created.getId());
        assertFalse(created.isPublished());

        when(blogRepository.findById(10L)).thenReturn(Optional.of(created));
        BlogUpdateRequest updateReq = new BlogUpdateRequest();
        updateReq.setTitle("Spring Boot 4");
        updateReq.setPublished(true);
        Blog updated = blogService.updateBlog(10L, updateReq, null);
        assertEquals("Spring Boot 4", updated.getTitle());
        assertTrue(updated.isPublished());

        Blog unpublished = blogService.publishBlog(10L, false);
        assertFalse(unpublished.isPublished());

        when(blogRepository.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(created)));
        when(blogRepository.findByCategoryId(eq(3L), any(Pageable.class))).thenReturn(new PageImpl<>(List.of(created)));
        assertEquals(1, blogService.getAllBlogs(0, 10).getContent().size());
        assertEquals(1, blogService.getBlogsByCategory(3L, 0, 10).getContent().size());

        when(blogRepository.existsById(10L)).thenReturn(true);
        blogService.deleteBlog(10L);
        verify(blogRepository).deleteById(10L);
    }

    @Test
    void cloudinaryService_validateImageFile_shouldAcceptValidImagesAndRejectInvalidFiles() {
        MockMultipartFile empty = new MockMultipartFile("file", "empty.png", "image/png", new byte[0]);
        MockMultipartFile pdf = new MockMultipartFile("file", "doc.pdf", "application/pdf", new byte[]{1, 2});
        MockMultipartFile validPng = new MockMultipartFile("file", "logo.png", "image/png", new byte[]{1, 2, 3});
        MockMultipartFile validOctetWebp = new MockMultipartFile("file", "pic.webp", "application/octet-stream", new byte[]{1, 2});

        assertEquals(HttpStatus.BAD_REQUEST,
                assertThrows(ResponseStatusException.class, () -> cloudinaryService.validateImageFile(empty)).getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST,
                assertThrows(ResponseStatusException.class, () -> cloudinaryService.validateImageFile(pdf)).getStatusCode());
        assertDoesNotThrow(() -> cloudinaryService.validateImageFile(validPng));
        assertDoesNotThrow(() -> cloudinaryService.validateImageFile(validOctetWebp));
    }
}
