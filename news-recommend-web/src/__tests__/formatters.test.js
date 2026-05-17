import { describe, it, expect, beforeEach } from 'vitest'
import { stripHtml } from '../utils/formatters.js'

describe('stripHtml', () => {
  it('removes HTML tags', () => {
    const html = '<p>Hello <strong>world</strong></p>'
    expect(stripHtml(html)).toBe('Hello world')
  })

  it('removes table-like data lines', () => {
    const html = '<p>News summary</p><table><tr><td>100</td><td>50%</td><td>200</td></tr></table><p>More text here</p>'
    // The entire text after tag removal becomes one line with multiple numbers,
    // so it gets filtered as table-like data, leaving only safe lines
    const result = stripHtml(html)
    expect(result).not.toContain('100')
    expect(result).not.toContain('50%')
  })

  it('handles empty input', () => {
    expect(stripHtml('')).toBe('')
    expect(stripHtml(null)).toBe('')
    expect(stripHtml(undefined)).toBe('')
  })

  it('preserves plain text', () => {
    const text = 'This is plain text without any HTML.'
    expect(stripHtml(text)).toBe('This is plain text without any HTML.')
  })
})
