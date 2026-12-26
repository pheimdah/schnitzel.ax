package ax.schnitzel.application;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.stream.Stream;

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

		// "Uppdaterad" date in the site's own time zone rather than the
		// build server's (GitHub Actions runners run on UTC)
		context.setVariable("updateDate", LocalDate.now(ZoneId.of("Europe/Helsinki"))
				.format(DateTimeFormatter.ISO_LOCAL_DATE));

		// Generate today's index.html from the home template
		final Path output = Paths.get("output");
		Files.createDirectories(output);
		Files.writeString(output.resolve("index.html"),
				templateEngine.process("home", context),
				StandardCharsets.UTF_8);

		// Copy the static assets (logos, manifest.json) next to index.html so
		// the GitHub Pages deploy serves them instead of returning 404s
		copyStaticResources(output);
	}

	/**
	 * Copies the "static" resources from the classpath into the given output
	 * directory, preserving the directory structure.
	 *
	 * @param output the directory to copy the resources into
	 * @throws IOException if reading or writing files fails
	 */
	private static void copyStaticResources(final Path output) throws IOException {
		final URL staticRoot = Application.class.getClassLoader().getResource("static");
		if (staticRoot == null) {
			throw new IllegalStateException("Static resources are missing from the classpath");
		}
		final Path source = Paths.get(staticRoot.getPath());
		if (!Files.isDirectory(source)) {
			throw new IllegalStateException("Static resources are not readable as a directory: " + staticRoot);
		}
		try (final Stream<Path> paths = Files.walk(source)) {
			paths.filter(Files::isRegularFile).forEach(from -> {
				final Path to = output.resolve(source.relativize(from).toString());
				try {
					Files.createDirectories(to.getParent());
					Files.copy(from, to, StandardCopyOption.REPLACE_EXISTING);
				} catch (final IOException e) {
					throw new UncheckedIOException(e);
				}
			});
		}
	}
}
