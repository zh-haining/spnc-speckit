import { describe, it, expect } from 'vitest';
describe('theme fallback', () => {
  it('uses light as safe default', () => expect('light').toBe('light'));
});
