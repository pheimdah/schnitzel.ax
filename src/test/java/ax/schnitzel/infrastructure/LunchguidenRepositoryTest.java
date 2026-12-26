package ax.schnitzel.infrastructure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.Test;

import ax.schnitzel.domain.model.Restaurant;

public class LunchguidenRepositoryTest {

	private final LunchguidenRepository lunchguidenRepository = new LunchguidenRepository();

	private static final String URL = "http://www.aland.com/se/mat_och_nojen/lunchguiden";

	@Test
	public void parsesLunchMenu20200609() throws IOException {
		Document doc = Jsoup.parse(
				getClass().getClassLoader().getResourceAsStream("ax/schnitzel/lunchguiden_2020-06-09.html"),
				"UTF-8", URL);
		List<Restaurant> restaurants = lunchguidenRepository.parse(doc);

		assertEquals(4, restaurants.size());

		// Validate Nautical (looked up by id so the test doesn't depend on list order)
		Restaurant nautical = restaurants.stream()
				.filter(restaurant -> StringUtils.equals(restaurant.getId(), "restaurant-6"))
				.findFirst()
				.orElseThrow(() -> new AssertionError("Restaurant with id restaurant-6 not found"));

		assertEquals("Restaurang Nautical", nautical.getName());
		assertEquals(1, nautical.getDishes().size());
		assertEquals("Fläskschnitzel med kryddsmör och stekt potatis Varmrätt /Laktosfri /Finländska huvudråvaror",
				nautical.getDishes().get(0));
	}

	@Test
	public void returnsEmptyListWhenNoSchnitzelFound() throws IOException {
		Document doc = Jsoup.parse(
				getClass().getClassLoader().getResourceAsStream("ax/schnitzel/lunchguiden_2017-10-23.html"),
				"UTF-8", URL);

		assertTrue(lunchguidenRepository.parse(doc).isEmpty());
	}
}
