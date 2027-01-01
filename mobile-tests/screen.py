"""How the tests find and use the app's controls.

Every control has the same name as the website's data-testid; on Android it is the resource-id.
"""

from appium.webdriver.common.appiumby import AppiumBy
from selenium.webdriver.support.ui import WebDriverWait

TIMEOUT = 10


def _selector(name):
    return f'new UiSelector().resourceId("{name}")'


def _find(driver, name):
    """The element with this name, scrolling down or up to it when it is off the screen."""
    found = driver.find_elements(AppiumBy.ANDROID_UIAUTOMATOR, _selector(name))
    if found:
        return found[0]
    scroll = f"new UiScrollable(new UiSelector().scrollable(true)).scrollIntoView({_selector(name)})"
    found = driver.find_elements(AppiumBy.ANDROID_UIAUTOMATOR, scroll)
    return found[0] if found else None


def element(driver, name, timeout=TIMEOUT):
    """Waits for the element to appear and returns it."""
    return WebDriverWait(driver, timeout).until(
        lambda d: _find(d, name), message=f"'{name}' did not appear"
    )


def tap(driver, name):
    element(driver, name).click()


def type_into(driver, name, text):
    element(driver, name).send_keys(text)
    if driver.is_keyboard_shown():
        driver.hide_keyboard()


def text_of(driver, name):
    return element(driver, name).text


def expect_text(driver, name, expected, timeout=TIMEOUT):
    """Waits until the element shows exactly this text."""
    WebDriverWait(driver, timeout).until(
        lambda d: element(d, name).text == expected,
        message=f"'{name}' should show '{expected}', it shows '{text_of(driver, name)}'",
    )


def is_on_screen(driver, name):
    return bool(driver.find_elements(AppiumBy.ANDROID_UIAUTOMATOR, _selector(name)))


def choose(driver, list_name, value):
    """Opens a drop-down list and picks a value, e.g. choose(app, "currency-select", "EUR")."""
    tap(driver, list_name)
    tap(driver, f"{list_name}-option-{value}")
