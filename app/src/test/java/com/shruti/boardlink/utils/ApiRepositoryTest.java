package com.shruti.boardlink.utils;

import org.junit.Test;

import static org.junit.Assert.assertNotNull;

public class ApiRepositoryTest {

    @Test
    public void testApiRepositoryCreation() {

        ApiRepository repository = new ApiRepository();

        assertNotNull(repository);
    }

    @Test
    public void testApiServiceAvailability() {

        ApiRepository repository = new ApiRepository();

        assertNotNull(repository.getApiService());
    }
}
