import { FormControl, FormGroup } from '@angular/forms';
import { adultValidator, amountValidator, cinValidator, passwordMatchValidator } from './validators';

describe('validators', () => {
  it('rejects a minor birth date', () => {
    const today = new Date();
    const value = `${today.getFullYear() - 10}-01-01`;
    expect(adultValidator(new FormControl(value))).toEqual({ adult: true });
  });

  it('accepts an adult birth date', () => {
    expect(adultValidator(new FormControl('1990-04-12'))).toBeNull();
  });

  it('accepts a two-decimal amount', () => {
    expect(amountValidator(new FormControl('10,50'))).toBeNull();
    expect(amountValidator(new FormControl('0.001'))).toEqual({ amount: true });
  });

  it('checks the national id shape', () => {
    expect(cinValidator(new FormControl('AB1234'))).toBeNull();
    expect(cinValidator(new FormControl('12'))).toEqual({ cin: true });
  });

  it('requires matching passwords', () => {
    const group = new FormGroup({
      password: new FormControl('Secret12'),
      confirm: new FormControl('Secret13'),
    });
    expect(passwordMatchValidator(group)).toEqual({ passwordMatch: true });
  });
});
