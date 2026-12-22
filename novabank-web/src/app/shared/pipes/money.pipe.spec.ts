import { formatMoney, maskAccount } from '../models/labels';

describe('money formatting', () => {
  it('formats dirhams with the Moroccan locale', () => {
    const formatted = formatMoney(1250.5);
    expect(formatted).toContain('1');
    expect(formatted).toContain('250');
    expect(formatted.replace(/\s/g, ' ')).toContain('MAD');
  });

  it('masks an account number', () => {
    expect(maskAccount('NB123456789012')).toBe('NB ···· 9012');
  });
});
