# Schnitzel.ax

A small static site that lists the schnitzel dishes on the daily lunch menu
of the restaurants on the [Åland lunch guide](https://www.aland.com/lunch/).

- The scraper (`LunchguidenRepository`) fetches today's page from aland.com,
  parses it with Jsoup, and filters for restaurants that serve schnitzel.
- `Application` renders `src/main/resources/templates/home.html` with
  Thymeleaf into `output/index.html`.
- A GitHub Actions workflow (`.github/workflows/app.yml`) runs the tests,
  runs the app, and deploys `output/` to GitHub Pages every weekday morning.

## Running locally

```sh
./gradlew test      # run the test suite
./gradlew run       # generates output/index.html
```

A generated `output/index.html` will contain *Ett fel har uppstått* if the
lunch menu could not be fetched — that is how the app signals a failed scrape
on the deployed page.

## Known fragility

The parser depends on the third-party markup of aland.com, in particular:

- the URL scheme `https://www.aland.com/lunch/yyyyMMdd/w` (one URL per weekday),
- the CSS classes `restaurant`, `restaurant-name`, `dish-title`, `title`,
  `text` and `attributes` on the menu page.

If aland.com changes its markup or URL scheme, the scraper can break silently
(an empty page or a scrape error is published instead of the menu). In that
case the fix belongs in `ax.schnitzel.infrastructure.LunchguidenRepository`.
