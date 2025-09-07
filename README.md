# Assessment: The currency exchange rate

### Summary
Middleware system serve the rate for internal scope.

### Guides
This app should be packing and running via docker container.
* Check `src/main/resources/application.properties` for the `server.port`; it's default to 8008
* Run command: `chmod +x run-by-docker.sh && ./run-by-docker.sh`
* Open swagger ui at `http://localhost:8008/api/swagger-ui/index.html`

The batch job is default to run every hour, in `application.properties` also possible for customize by `scraping-schedule` or turn off by `scraping-enabled`
