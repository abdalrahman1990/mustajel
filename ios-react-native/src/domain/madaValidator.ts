/**
 * Pure TypeScript parity port of shared/src/commonMain/kotlin/com/mostajel/shared/payments/SharedMadaValidator.kt
 * Zero raw PAN persistence — validate locally before tokenization.
 */
const MADA_PREFIXES = [
  '440647', '440795', '446404', '457865', '457997', '468540',
  '484783', '504300', '508160', '521076', '524130', '529415',
  '535825', '543357', '554180', '588845', '588848', '588850',
  '589206', '604906', '605141', '636120', '968201', '968202',
  '968203', '968204', '968205', '968206', '968207', '968208',
  '968209', '968210', '968211',
];

export function isMadaCardNumber(rawDigits: string): boolean {
  const digits = rawDigits.replace(/\D/g, '');
  if (digits.length < 6) return false;
  const bin6 = digits.slice(0, 6);
  return MADA_PREFIXES.some((prefix) => bin6.startsWith(prefix)) || digits.startsWith('9682');
}

export function passesLuhnCheck(rawDigits: string): boolean {
  const digits = rawDigits.replace(/\D/g, '');
  if (digits.length < 13 || digits.length > 19) return false;
  let sum = 0;
  let alternate = false;
  for (let i = digits.length - 1; i >= 0; i--) {
    let n = Number(digits[i]);
    if (alternate) {
      n *= 2;
      if (n > 9) n -= 9;
    }
    sum += n;
    alternate = !alternate;
  }
  return sum % 10 === 0;
}

export function formatMaskedLast4(rawDigits: string): string {
  const digits = rawDigits.replace(/\D/g, '');
  return digits.length >= 4 ? `•••• ${digits.slice(-4)}` : '••••';
}
