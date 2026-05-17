describe('News Browsing', () => {
  it('should display news cards on home page', () => {
    cy.visit('/home')
    cy.get('.news-card, [class*="card"]').should('have.length.at.least', 1)
  })
})
