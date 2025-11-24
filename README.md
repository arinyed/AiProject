# AI Testing Project

UI test automation suite for the Neotech HRM web application. The framework wraps Selenium + TestNG with opinionated utilities for driver management, configuration, and Allure-based reporting so you can focus on writing page objects and readable scenarios.

## Features
- Centralized configuration loader that merges `config/configuration.txt` with environment overrides in `config/environment.properties`.
- WebDriver factory (`DriverManager`) that supports Chrome, Firefox, and Edge, including optional headless runs and automatic driver binaries via WebDriverManager.
- Reusable `BaseTest` that wires TestNG listeners, driver lifecycle, and base URL handling.
- Page Object Model coverage for the login, retry-login, and dashboard screens.
- Test listeners that push console logs, Allure attachments, and persist failure screenshots under `target/screenshots`.

## Tech Stack
- Java 17
- Maven 3.9+
- Selenium 4.18
- TestNG 7.10
- WebDriverManager 5.7
- Allure TestNG 2.26
- Log4j 2.22

## Project Structure
```
src/
├── main/java/com/neotech/aist
│   ├── config       # Configuration loading & driver enums
│   ├── core         # DriverManager, BaseTest, TestListeners
│   └── ui/pages     # Page objects built with Selenium WebDriver
├── test/java/com/neotech/aist
│   ├── smoke        # High-level smoke scenarios
│   └── ui/login     # UI tests targeting login flows
config/              # configuration.txt + environment overrides
target/              # Maven build artifacts, allure results, screenshots
```

## Getting Started
1. Install prerequisites
   - JDK 17
   - Apache Maven 3.9 or newer
   - Google Chrome / Firefox / Edge (match the browsers you intend to run)
   - Allure Command-Line (`brew install allure`, `choco install allure`, etc.) for HTML reports
2. Clone the repo and install dependencies:
   ```bash
   git clone <repo-url>
   cd AiProject
   mvn -q dependency:resolve
   ```

## Configuration
- `config/configuration.txt` holds defaults such as `baseUrl`, `browser`, `adminUsername`, `adminPassword`, and timing settings like `implicitWaitSeconds`.
- `config/environment.properties` can override any key per environment. Set `activeEnvironment=dev` (or `qa`, etc.) and define environment-specific keys in the form `dev.baseUrl=https://...`.
- Boolean toggles include `headless=true` to run browsers without UI and `takeScreenshots=true` (screenshots are always saved on failure by default).
- Credentials used in the login tests should be supplied via the config files or your preferred secret-management strategy.

## Running Tests
- Execute the full suite:
  ```bash
  mvn test
  ```
- Run a specific class or method:
  ```bash
  mvn -Dtest=LoginTests test
  mvn -Dtest=LoginTests#shouldLoginSuccessfully test
  ```
- Choose browsers by setting the `browser` key in `config/configuration.txt` (values: `CHROME`, `FIREFOX`, `EDGE`). The TestNG `@Parameters({"browser"})` override can be supplied via a TestNG XML file if you want to keep multiple suites.
- Test results are written to `target/surefire-reports`, while Allure artifacts land in `target/allure-results`. Screenshots from failed tests are saved to `target/screenshots/<test>-<timestamp>.png` and attached to Allure automatically.

## Allure Reporting
1. Run the tests to populate `target/allure-results`.
2. Serve an ad-hoc report:
   ```bash
   allure serve target/allure-results
   ```
   This command builds the report, launches a local server, and opens your browser.
3. Generate a static report:
   ```bash
   allure generate target/allure-results -o target/allure-report --clean
   ```
   Open `target/allure-report/index.html` (or `target/site/allure-maven-plugin/index.html` if you prefer `mvn allure:report`).

## Troubleshooting
- **CDP warnings**: Selenium emits `Unable to find CDP implementation` if the local Chrome version is newer than the bundled devtools client. Tests still run, but you can add a browser-specific `selenium-devtools-vXX` dependency if needed.
- **Driver downloads blocked**: Ensure your network allows WebDriverManager to reach browser driver hosts, or manually place driver binaries on the PATH.
- **Allure command missing**: Install the Allure CLI and make sure `allure --version` works before using `serve` or `generate`.

## Contributing
1. Create a feature branch.
2. Add/modify tests alongside code.
3. Run `mvn test`.
4. Submit a pull request describing the motivation and risks.

Feel free to adapt the framework for additional modules (API, data generation, etc.). Contributions that expand coverage or improve stability are always welcome.
