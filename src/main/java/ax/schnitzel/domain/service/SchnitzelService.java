package ax.schnitzel.domain.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ax.schnitzel.domain.model.Restaurant;
import ax.schnitzel.infrastructure.LunchguidenRepository;

public class SchnitzelService {

	/** Logging utility */
	private final static Logger LOG = LoggerFactory.getLogger(SchnitzelService.class);

	/**
	 * Injected dependency used to fetch restaurants and their schnitzel dishes of
	 * the day
	 */
	private final LunchguidenRepository lunchguiden;

	/**
	 * @param lunchguiden injected dependency used to fetch restaurants and their
	 *            schnitzel dishes of the day
	 */
	public SchnitzelService(final LunchguidenRepository lunchguiden) {
		this.lunchguiden = lunchguiden;
	}

	/** @return today's restaurants and their dishes */
	public List<Restaurant> getRestaurants() {
		try {
			return lunchguiden.getRestaurants();
		}
		catch (Exception e) {
			LOG.error(e.getMessage(), e);
			return null;
		}
	}
}
