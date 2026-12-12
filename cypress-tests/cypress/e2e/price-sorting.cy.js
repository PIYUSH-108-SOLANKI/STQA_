describe('Magento Luma Pants listing', () => {
  it('CYP-01: sorts displayed selling prices in ascending order', () => {
    const cards = '.products-grid .product-item';
    const direction = '[data-role="direction-switcher"]';
    const sellingPrice = '[data-price-type="finalPrice"] .price';

    // Opt out of the storefront's decorative cross-page animation in the test frame.
    cy.intercept({
      method: 'GET',
      hostname: new URL(Cypress.config('baseUrl')).hostname,
      pathname: /^\/(?:promotions\/pants-all\.html)?$/,
    }, (request) => {
      request.continue((response) => {
        if (response.headers['content-type']?.includes('text/html') && typeof response.body === 'string') {
          response.body = response.body.replace(/(@view-transition\s*\{\s*navigation:\s*)auto\b/g, '$1none');
        }
      });
    });

    cy.visit('/');
    cy.contains('a.home-pants', 'Shop Pants').click();
    cy.get('h1 .base').should('have.text', 'Pants');
    cy.get(cards).filter(':visible').should('have.length.at.least', 2);

    cy.get('#sorter').select('price');
    cy.location('search').should((search) => {
      expect(new URLSearchParams(search).get('product_list_order')).to.equal('price');
    });
    cy.get('#sorter').should('have.value', 'price');

    // The switcher's title describes the next direction. The class shows the current one.
    cy.get(direction).then(($switcher) => {
      if ($switcher.hasClass('sort-desc')) {
        cy.wrap($switcher).click();
      }
    });
    cy.get(direction).should('have.class', 'sort-asc');
    cy.get('#sorter').should('have.value', 'price');

    // Cypress retries this callback while the final listing is being rendered.
    cy.get(cards).filter(':visible').should(($cards) => {
      expect($cards.length, 'visible product cards').to.be.at.least(2);

      const prices = $cards.toArray().map((card, index) => {
        // Magento marks the crossed-out regular price as oldPrice. Read only finalPrice.
        const $price = Cypress.$(card).find(sellingPrice).filter(':visible');
        expect($price.length, `selling price on card ${index + 1}`).to.equal(1);
        const displayed = $price.text().trim();
        expect(displayed, `price text on card ${index + 1}`)
          .to.match(/^\$(?:\d+|\d{1,3}(?:,\d{3})+)\.\d{2}$/);
        const value = Number(displayed.replace(/[$,]/g, ''));
        expect(Number.isFinite(value), `numeric price on card ${index + 1}`).to.equal(true);
        return value;
      });

      prices.slice(1).forEach((price, index) => {
        expect(price, `card ${index + 2} should cost at least as much as card ${index + 1}`)
          .to.be.at.least(prices[index]);
      });
    });

    cy.screenshot('CYP-01-pants-sorted-price-ascending', { capture: 'fullPage' });
  });
});
