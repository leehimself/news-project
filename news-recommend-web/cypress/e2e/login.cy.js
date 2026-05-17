describe('Login Flow', () => {
  it('should navigate to login page', () => {
    cy.visit('/login')
    cy.contains('登录').should('be.visible')
  })

  it('should show error for invalid credentials', () => {
    cy.visit('/login')
    cy.get('input[type="text"]').type('wronguser')
    cy.get('input[type="password"]').type('wrongpass')
    cy.get('button[type="submit"]').click()
    cy.contains('错误').should('be.visible')
  })
})
