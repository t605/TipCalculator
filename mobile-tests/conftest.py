"""Shared setup for the Appium tests: connect to the phone, restart the app before each test."""

import os
from pathlib import Path

import pytest
from appium import webdriver
from appium.options.android import UiAutomator2Options
from pytest_metadata.plugin import metadata_key

PACKAGE = "io.github.t605.tipcalculator"
SERVER = os.environ.get("APPIUM_SERVER", "http://127.0.0.1:4723")
REPORTS = Path(__file__).parent / "reports"


@pytest.fixture(scope="session")
def driver(request):
    """One connection to the phone for the whole run."""
    options = UiAutomator2Options()
    options.app_package = PACKAGE
    options.app_activity = ".MainActivity"
    options.no_reset = True  # use the app that is already installed
    options.new_command_timeout = 120

    connection = webdriver.Remote(SERVER, options=options)

    # Write the phone's model and Android version into the report.
    info = connection.capabilities
    phone = f"{info.get('deviceManufacturer', '?')} {info.get('deviceModel', '?')}"
    android = str(info.get("platformVersion", "?"))
    request.config.stash[metadata_key]["Phone"] = phone
    request.config.stash[metadata_key]["Android version"] = android
    print(f"\nPhone: {phone}, Android {android}")

    yield connection
    connection.quit()


@pytest.fixture
def app(driver):
    """A freshly started app: every field is empty again."""
    driver.terminate_app(PACKAGE)
    driver.activate_app(PACKAGE)
    return driver


@pytest.hookimpl(hookwrapper=True)
def pytest_runtest_makereport(item, call):
    """When a test fails, keep a screenshot in the report."""
    outcome = yield
    report = outcome.get_result()
    driver = item.funcargs.get("driver") or item.funcargs.get("app")
    if report.when == "call" and report.failed and driver:
        REPORTS.mkdir(exist_ok=True)
        driver.get_screenshot_as_file(str(REPORTS / f"{item.name}.png"))
        html = item.config.pluginmanager.getplugin("html")
        if html:
            report.extras = getattr(report, "extras", []) + [
                html.extras.png(driver.get_screenshot_as_base64())
            ]
