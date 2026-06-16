package com.testng.project;

import org.testng.annotations.Test;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.AfterClass;
import org.testng.Assert;

public class SampleTest {

    @BeforeClass
    public void setUp() {
        System.out.println("=== SampleTest: Setup completed ===");
    }

    @Test(description = "Verify addition of two numbers")
    public void testAddition() {
        int a = 5;
        int b = 10;
        int result = a + b;
        Assert.assertEquals(result, 15, "Addition result should be 15");
        System.out.println("testAddition: PASSED - " + a + " + " + b + " = " + result);
    }

    @Test(description = "Verify string equality")
    public void testStringEquality() {
        String actual = "TestNG";
        String expected = "TestNG";
        Assert.assertEquals(actual, expected, "Strings should be equal");
        System.out.println("testStringEquality: PASSED - " + actual + " equals " + expected);
    }

    @Test(description = "Verify boolean condition is true")
    public void testBooleanTrue() {
        boolean condition = 10 > 5;
        Assert.assertTrue(condition, "10 should be greater than 5");
        System.out.println("testBooleanTrue: PASSED - 10 > 5 is true");
    }

    @AfterClass
    public void tearDown() {
        System.out.println("=== SampleTest: Teardown completed ===");
    }
}
