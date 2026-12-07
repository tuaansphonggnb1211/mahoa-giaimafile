package com.app.test;

/** Chạy toàn bộ kiểm thử: java -cp out:out-test com.app.test.AllTests */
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
