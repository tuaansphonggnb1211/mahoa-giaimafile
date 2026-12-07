package com.app.test;

public final class AllTests {
    public static void main(String[] args) throws Exception {
        CryptoTest.run();
        IoTest.run();
        ServiceTest.run();
        UiTest.run();
        System.out.println("\nTỔNG KẾT: " + TestSupport.passed() + " PASS, " + TestSupport.failed() + " FAIL");
        System.exit(TestSupport.failed() == 0 ? 0 : 1);
    }
}
