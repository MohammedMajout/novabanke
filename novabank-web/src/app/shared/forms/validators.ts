import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';

export function patternValidator(pattern: RegExp, errorKey: string): ValidatorFn {
  return (control: AbstractControl): ValidationErrors | null => {
    const value = String(control.value ?? '');
    if (!value) return null;
    return pattern.test(value) ? null : { [errorKey]: true };
  };
}

export const usernameValidator = patternValidator(
  /^[a-zA-Z0-9._-]+$/,
  'username',
);

export const passwordValidator = patternValidator(/^(?=.*[A-Za-z])(?=.*\d).+$/, 'password');

export const cinValidator = patternValidator(/^[A-Za-z0-9]{6,12}$/, 'cin');

export const phoneValidator = patternValidator(/^\+?[0-9]{8,15}$/, 'phone');

export const accountNumberValidator = patternValidator(/^NB[0-9]{12}$/, 'accountNumber');

export const parameterKeyValidator = patternValidator(/^[A-Z0-9_.]+$/, 'parameterKey');

export const periodValidator = patternValidator(/^\d{4}-(0[1-9]|1[0-2])$/, 'period');

export function amountValidator(control: AbstractControl): ValidationErrors | null {
  const raw = String(control.value ?? '').trim().replace(',', '.');
  if (!raw) return null;
  if (!/^\d+(\.\d{1,2})?$/.test(raw)) return { amount: true };
  return Number(raw) >= 0.01 ? null : { amount: true };
}

export function adultValidator(control: AbstractControl): ValidationErrors | null {
  const value = String(control.value ?? '');
  if (!value) return null;
  const birth = new Date(`${value}T00:00:00`);
  if (Number.isNaN(birth.getTime())) return { adult: true };
  const today = new Date();
  let age = today.getFullYear() - birth.getFullYear();
  const month = today.getMonth() - birth.getMonth();
  if (month < 0 || (month === 0 && today.getDate() < birth.getDate())) age -= 1;
  return age >= 18 ? null : { adult: true };
}

export const passwordMatchValidator: ValidatorFn = (group: AbstractControl): ValidationErrors | null => {
  const password = group.get('password')?.value;
  const confirm = group.get('confirm')?.value;
  if (!password || !confirm) return null;
  return password === confirm ? null : { passwordMatch: true };
};

export function parseAmount(raw: string): number {
  return Number(raw.trim().replace(',', '.'));
}
