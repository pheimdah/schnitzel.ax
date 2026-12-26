package ax.schnitzel.application;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import ax.schnitzel.domain.service.SchnitzelService;
import ax.schnitzel.infrastructure.LunchguidenRepository;

/**
 * The application's entry point. A plain batch job: no web server, no
 * framework magic — fetch the day's restaurants and render them to HTML.
 */
public class Application {

	/**
	 * @param args command-line arguments (unused)
	 */
	public static void main(final String[] args) throws IOException {

		// Manual wiring of the small dependency graph
		final SchnitzelService schnitzelService = new SchnitzelService(new LunchguidenRepository());

		final TemplateEngine templateEngine = new TemplateEngine();
		final ClassLoaderTemplateResolver templateResolver = new ClassLoaderTemplateResolver();
		templateResolver.setPrefix("templates/");
		templateResolver.setSuffix(".html");
		templateEngine.setTemplateResolver(templateResolver);

		// Fetch restaurants, store in Thymeleaf context
		final Context context = new Context();
		context.setVariable("restaurants", schnitzelService.getRestaurants());

		// Generate today's index.html from the home template
		final Path output = Paths.get("output");
		Files.createDirectories(output);
		Files.writeString(output.resolve("index.html"),
				templateEngine.process("home", context),
				StandardCharsets.UTF_8);
	}
}
