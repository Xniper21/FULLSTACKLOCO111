package com.example.smartlogix;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class Collaborator {
    String getData() {
        return "real";
    }
}

class MyService {
    private final Collaborator collaborator;

    MyService(Collaborator collaborator) {
        this.collaborator = collaborator;
    }

    String process() {
        return collaborator.getData().toUpperCase();
    }
}

@ExtendWith(MockitoExtension.class)
public class ExampleMockitoTest {

    @Mock
    Collaborator collaborator;

    @InjectMocks
    MyService myService;

    @Test
    void process_returnsUppercaseFromMock() {
        when(collaborator.getData()).thenReturn("mock");

        String result = myService.process();

        assertEquals("MOCK", result);
        verify(collaborator).getData();
    }
}
