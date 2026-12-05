
package com.labresource.platform;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class ElasticsearchTestRunner implements CommandLineRunner {

    @Override
    public void run(String... args) {
        System.out.println(
                "Elasticsearch test skipped for cloud deployment."
        );
    }
}
