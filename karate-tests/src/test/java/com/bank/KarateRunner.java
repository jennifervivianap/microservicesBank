package com.bank;

import com.intuit.karate.junit5.Karate;
import org.junit.jupiter.api.BeforeAll;

public class KarateRunner {

    @BeforeAll
    static void beforeAll() {
        System.setProperty("karate.env", "dev");
    }

    @Karate.Test
    Karate testAll() {
        return Karate.run("classpath:com/bank")
            .relativeTo(getClass())
            .outputCucumberJson(true)
            .outputHtmlReport(true);
    }
}
