package com.vknair.android.tests;

import com.vknair.android.screens.CatalogScreen;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class CatalogTests extends BaseTest {

    @Test
    public void catalogShowsProductsWithPrices() {
        CatalogScreen catalog = catalog();
        assertThat(catalog.visibleTitles()).isNotEmpty().allSatisfy(t -> assertThat(t).isNotBlank());
        assertThat(catalog.visiblePrices()).allSatisfy(p -> assertThat(p).isPositive());
        assertThat(catalog.cartBadge()).isZero();
    }

    @Test
    public void sortsByPriceBothWays() {
        List<BigDecimal> ascending = catalog().sortBy("priceAscCL").visiblePrices();
        assertThat(ascending).hasSizeGreaterThan(1).isSortedAccordingTo(Comparator.naturalOrder());
        List<BigDecimal> descending = catalog().sortBy("priceDesCL").visiblePrices();
        assertThat(descending).isSortedAccordingTo(Comparator.reverseOrder());
        assertThat(descending.getFirst()).isGreaterThanOrEqualTo(ascending.getLast());
    }

    @Test
    public void sortsByNameBothWays() {
        List<String> az = catalog().sortBy("nameAscCL").visibleTitles();
        assertThat(az).hasSizeGreaterThan(1).isSortedAccordingTo(String.CASE_INSENSITIVE_ORDER);
        List<String> za = catalog().sortBy("nameDesCL").visibleTitles();
        assertThat(za).isSortedAccordingTo(String.CASE_INSENSITIVE_ORDER.reversed());
    }
}
