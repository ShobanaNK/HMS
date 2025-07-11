package com.hms.poc.ai.tools;

// 2️⃣  Custom renderer

import gg.jte.CodeResolver;
import gg.jte.ContentType;
import gg.jte.TemplateEngine;
import gg.jte.output.StringOutput;
import gg.jte.resolve.DirectoryCodeResolver;
import org.springframework.ai.template.TemplateRenderer;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.Map;

@Component          // or @Configuration -> @Bean
public class JteTemplateRenderer implements TemplateRenderer {

    private final TemplateEngine engine;

    public JteTemplateRenderer() {
        // pre-compile templates found under src/main/resources/prompts
        CodeResolver codeResolver = new DirectoryCodeResolver(Path.of("src/main/resources/prompts"));
        /*this.engine = TemplateEngine.createPrecompiled(
                Path.of("src/main/resources/prompts/"),
                ContentType.Plain
        );
*/
        this.engine = TemplateEngine.create(codeResolver, ContentType.Plain);
    }

    @Override
    public String apply(String templateName, Map<String, Object> model) {
        var out = new StringOutput();
        engine.render(templateName, model, out);
        return out.toString();
    }
}
