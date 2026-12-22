import { AbstractControl, FormGroup } from '@angular/forms';
import { ProblemDetail } from '../models/problem-detail';

const MESSAGES: Record<string, string> = {
  required: 'Champ obligatoire',
  email: 'Adresse e-mail invalide',
  username: 'Lettres, chiffres, point, tiret et underscore uniquement',
  password: 'Au moins une lettre et un chiffre',
  passwordMatch: 'Les mots de passe ne correspondent pas',
  cin: '6 à 12 lettres ou chiffres',
  phone: 'Numéro de téléphone invalide',
  adult: 'Le client doit avoir au moins 18 ans',
  amount: 'Montant invalide : minimum 0,01 et 2 décimales',
  accountNumber: 'Format attendu : NB suivi de 12 chiffres',
  parameterKey: 'Majuscules, chiffres, point et underscore uniquement',
  period: 'Format attendu : AAAA-MM',
};

export function fieldError(control: AbstractControl | null | undefined): string | null {
  if (!control || !(control.dirty || control.touched) || !control.errors) return null;
  const [key, value] = Object.entries(control.errors)[0];
  if (key === 'server' && typeof value === 'string') return value;
  if (key === 'minlength') {
    return `Au moins ${(value as { requiredLength: number }).requiredLength} caractères`;
  }
  if (key === 'maxlength') {
    return `Au plus ${(value as { requiredLength: number }).requiredLength} caractères`;
  }
  return MESSAGES[key] ?? 'Valeur invalide';
}

export function applyServerErrors(form: FormGroup, problem: ProblemDetail | null): void {
  for (const error of problem?.errors ?? []) {
    const control = form.get(error.field);
    if (!control) continue;
    control.setErrors({ server: error.message });
    control.markAsTouched();
  }
}
