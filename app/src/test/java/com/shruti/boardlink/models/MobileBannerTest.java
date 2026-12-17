
package com.shruti.boardlink.models;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class MobileBannerTest {

    @Test
    public void testMobileBannerGettersAndSetters() {

        MobileBanner banner = new MobileBanner();

        banner.setBannerId("BN101");
        banner.setTitle("Welcome to BoardLink");
        banner.setDescription("Explore available boards");
        banner.setImageUrl("https://example.com/banner.png");
        banner.setTargetUrl("https://example.com");
        banner.setActive(true);

        assertEquals("BN101", banner.getBannerId());
        assertEquals("Welcome to BoardLink", banner.getTitle());
        assertEquals("Explore available boards", banner.getDescription());
        assertEquals("https://example.com/banner.png", banner.getImageUrl());
        assertEquals("https://example.com", banner.getTargetUrl());
        assertEquals(true, banner.isActive());
    }
}
