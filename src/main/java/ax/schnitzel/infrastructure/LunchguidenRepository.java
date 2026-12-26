package ax.schnitzel.infrastructure;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ax.schnitzel.domain.model.Restaurant;

public class LunchguidenRepository {

	/** Logging utility */
	private final static Logger LOG = LoggerFactory.getLogger(LunchguidenRepository.class);

	/** Lunchguiden URI */
	private static final String URL = "https://www.aland.com/lunch/";

	/** Jsoup user-agent header */
	private static final String USER_AGENT = "schnitzel.ax";

	/** 60 second HTTP request and read timeout */
	private static final int TIMEOUT = 60000;

	/** Date format used in the Lunchguiden URL (e.g. 20261226/6 for a Saturday) */
	private static final DateTimeFormatter URL_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd/w");

	/**
	 * @return list of restaurants and their schnitzel dishes of the day
	 * @throws IOException
	 */
	public List<Restaurant> getRestaurants() throws IOException {
		final String today = LocalDate.now().format(URL_DATE_FORMAT);
		final String urlToday = URL + today;
		LOG.info("Requesting today's lunch menu from {}", urlToday);
		Document lunchguiden = Jsoup.connect(urlToday).timeout(TIMEOUT).userAgent(USER_AGENT).get();
		return parse(lunchguiden);
	}

	/**
	 * @param lunchguiden a Lunchguiden jsoup Document
	 * @return list of restaurants and their schnitzel dishes of the day
	 */
	List<Restaurant> parse(Document lunchguiden) {

		return lunchguiden.getElementsByClass("restaurant").stream()
				.filter(element -> StringUtils.containsIgnoreCase(element.toString(), "schnitzel"))
				.map(restaurantElement -> {

					final Restaurant restaurant = new Restaurant();
					restaurant.setId(restaurantElement.id());
					restaurant.setName(restaurantElement.getElementsByClass("restaurant-name").get(0).text());

					LOG.info("Setting up {}", restaurant.getName());

					List<String> dishes = new ArrayList<>();

					restaurantElement.getElementsByClass("dish-title").forEach(dish -> {
						String title = dish.getElementsByClass("title").get(0).text();

						// Jsoup Elements are never null; only append when non-empty
						Elements text = dish.getElementsByClass("text");
						if (!text.isEmpty()) {
							title += " " + text.text();
						}

						Elements attributes = dish.getElementsByClass("attributes");
						if (!attributes.isEmpty()) {
							title += " " + attributes.text();
						}

						if (StringUtils.containsIgnoreCase(title, "schnitzel")) {
							dishes.add(title);
							LOG.info("Adding \"{}\" to {}", title, restaurant.getName());
						}
					});

					restaurant.setDishes(dishes);
					return restaurant;
				})
				.toList();
	}

}
