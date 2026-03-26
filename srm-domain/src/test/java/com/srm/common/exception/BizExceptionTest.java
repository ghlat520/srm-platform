package com.srm.common.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for BizException.
 */
class BizExceptionTest {

    @Test
    void defaultCodeIs400() {
        BizException ex = new BizException("validation error");
        assertEquals(400, ex.getCode());
        assertEquals("validation error", ex.getMessage());
    }

    @Test
    void customCodeIsPreserved() {
        BizException ex = new BizException(404, "resource not found");
        assertEquals(404, ex.getCode());
        assertEquals("resource not found", ex.getMessage());
    }

    @Test
    void isRuntimeException() {
        assertInstanceOf(RuntimeException.class, new BizException("test"));
    }

    @Test
    void messageIsPreservedInChainedConstructor() {
        BizException ex = new BizException(422, "unprocessable entity");
        assertEquals(422, ex.getCode());
        assertTrue(ex.getMessage().contains("unprocessable"));
    }
}
