package com.ecommerce.backend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class FileServiceTest {

    @InjectMocks
    private FileService fileService;

    @BeforeEach
    void setup() {
        // set upload dir config via reflection
        var field = org.springframework.util.ReflectionUtils.findField(FileService.class, "uploadDirConfig");
        field.setAccessible(true);
        org.springframework.util.ReflectionUtils.setField(field, fileService, "target/test-uploads");
        fileService.init();
    }

    @Test
    void save_createsFile() throws IOException {
        MockMultipartFile file = new MockMultipartFile("file", "test.txt", "text/plain", "hello".getBytes());
        String filename = fileService.save(file);

        assertNotNull(filename);
        assertFalse(filename.isBlank());
    }
}
