import { HttpErrorResponse } from '@angular/common/http';
import { messageFrom } from './error-messages';

describe('messageFrom', () => {
  it('translates a known problem code', () => {
    const error = new HttpErrorResponse({
      status: 422,
      error: { code: 'INSUFFICIENT_FUNDS', detail: 'Solde insuffisant' },
    });
    expect(messageFrom(error)).toBe('Solde insuffisant.');
  });

  it('keeps the server detail when the amount is part of the message', () => {
    const error = new HttpErrorResponse({
      status: 422,
      error: { code: 'DAILY_LIMIT_EXCEEDED', detail: 'Plafond journalier dépassé (plafond : 5000)' },
    });
    expect(messageFrom(error)).toContain('5000');
  });

  it('explains a network failure', () => {
    expect(messageFrom(new HttpErrorResponse({ status: 0 }))).toContain('serveur');
  });
});
