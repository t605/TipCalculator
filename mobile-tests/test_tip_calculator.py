"""Tests of the Android app on a real phone or an emulator."""

import re

from selenium.webdriver.support.ui import WebDriverWait

from conftest import PACKAGE
from screen import choose, element, expect_text, is_on_screen, tap, text_of, type_into


def test_starts_empty(app):
    expect_text(app, "tip-amount", "0.00")
    expect_text(app, "total", "0.00")
    expect_text(app, "currency-select", "USD ▾")
    expect_text(app, "convert-select", "No conversion ▾")
    assert not is_on_screen(app, "split-body"), "the split section should be closed"


def test_tip_and_total(app):
    type_into(app, "bill-input", "321.00")
    type_into(app, "tip-input", "10")
    expect_text(app, "tip-amount", "32.10")
    expect_text(app, "total", "353.10")


def test_split_between_two(app):
    type_into(app, "bill-input", "321.00")
    type_into(app, "tip-input", "10")
    tap(app, "split-toggle")
    type_into(app, "people-input", "2")
    expect_text(app, "tip-per-person", "16.05")
    expect_text(app, "total-per-person", "176.55")


def test_rounding_note(app):
    type_into(app, "bill-input", "10")
    tap(app, "split-toggle")
    type_into(app, "people-input", "3")
    expect_text(app, "total-per-person", "3.33")
    expect_text(app, "split-rounding-note", "Rounded: 1 person pays 3.34 USD")


def test_tip_above_100_is_an_error(app):
    type_into(app, "bill-input", "100")
    type_into(app, "tip-input", "101")
    expect_text(app, "tip-error", "Tip must be from 0 to 100%")
    expect_text(app, "total", "—")


def test_six_people_is_an_error(app):
    tap(app, "split-toggle")
    type_into(app, "people-input", "6")
    expect_text(app, "people-error", "Number of people must be from 1 to 5")


def test_clear_all_changes(app):
    type_into(app, "bill-input", "50")
    type_into(app, "tip-input", "20")
    tap(app, "clear-button")
    expect_text(app, "total", "0.00")


def test_euro_uses_a_comma(app):
    choose(app, "currency-select", "EUR")
    type_into(app, "bill-input", "1234.5")
    expect_text(app, "total", "1.234,50")


def test_conversion_shows_the_rate(app):
    """Needs internet on the phone."""
    type_into(app, "bill-input", "100")
    choose(app, "convert-select", "ILS")
    WebDriverWait(app, 20).until(
        lambda d: "rates of" in text_of(d, "rates-note"), message="no exchange rate arrived"
    )
    assert re.match(r"^1 USD = \d+\.\d{4} ILS", text_of(app, "rates-note"))
    assert text_of(app, "converted-total") != "—"


def test_share_opens_the_share_sheet(app):
    type_into(app, "bill-input", "100")
    tap(app, "share-button")
    WebDriverWait(app, 10).until(
        lambda d: d.current_package != PACKAGE, message="the share sheet did not open"
    )
    app.back()
    element(app, "share-button")


def test_version_is_shown(app):
    assert re.match(r"^Version \d+\.\d+\.\d+$", text_of(app, "app-version"))
