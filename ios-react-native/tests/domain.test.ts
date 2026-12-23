import assert from 'node:assert/strict';
import test from 'node:test';
import {
  calculateTowingRangeSar,
  computeBearingDeg,
  haversineKm,
} from '../src/domain/geoMath.ts';
import {
  computeCheckoutBreakdown,
  computeSlaLateCreditSar,
  validateTransition,
} from '../src/domain/orderRules.ts';
import { isMadaCardNumber, passesLuhnCheck } from '../src/domain/madaValidator.ts';
import { normalizeSaudiPhone, OtpRateLimiter } from '../src/domain/otpRateLimiter.ts';
import {
  advanceUnitTick,
  filterAndEnrichFleet,
  seedSaudiFleet,
} from '../src/domain/liveSaudiFleet.ts';

test('geoMath computes Riyadh Olaya-KAFD distance, east bearing, and towing range', () => {
  const km = haversineKm(24.7136, 46.6753, 24.7648, 46.6408);
  assert.ok(km >= 5.5 && km <= 7.5, `Expected ~6.6km, got ${km}`);

  const east = computeBearingDeg(24.7, 46.6, 24.7, 46.7);
  assert.ok(east >= 88 && east <= 92, `Expected ~90 deg, got ${east}`);

  const [minSar, maxSar] = calculateTowingRangeSar(140, 6, 10);
  assert.equal(minSar, 200);
  assert.equal(maxSar, 255);
});

test('orderRules enforce quote approval and towing before/after photo gates', () => {
  const blockedQuote = validateTransition({
    currentStatus: 'AWAITING_PRICE_APPROVAL',
    targetStatus: 'IN_PROGRESS',
    serviceSlug: 'plumbing',
    priceApproved: false,
    beforePhotosCount: 0,
    afterPhotosCount: 0,
  });
  assert.equal(blockedQuote.allowed, false);

  const blockedAfterPhoto = validateTransition({
    currentStatus: 'IN_PROGRESS',
    targetStatus: 'COMPLETED',
    serviceSlug: 'towing',
    priceApproved: true,
    beforePhotosCount: 1,
    afterPhotosCount: 0,
  });
  assert.equal(blockedAfterPhoto.allowed, false);

  const breakdown = computeCheckoutBreakdown(230, 15, 65, true);
  assert.equal(breakdown.subtotalBeforeVatSar, 200);
  assert.equal(breakdown.vatSar, 30);
  assert.equal(breakdown.remainingGatewayDueSar, 165);
  assert.equal(computeSlaLateCreditSar(200, 15), 30);
  assert.equal(computeSlaLateCreditSar(200, 80), 100);
});

test('madaValidator detects Saudi BIN prefixes and validates Luhn', () => {
  assert.equal(isMadaCardNumber('4406470000000007'), true);
  assert.equal(isMadaCardNumber('4111111111111111'), false);
  assert.equal(passesLuhnCheck('4406470000000007'), true);
  assert.equal(passesLuhnCheck('4406470000000005'), false);
});

test('otpRateLimiter normalizes Saudi mobile numbers and enforces 3/10min limit', () => {
  let clock = 1_000_000;
  const limiter = new OtpRateLimiter(() => clock);
  assert.equal(normalizeSaudiPhone('055 123 4567'), '+966551234567');

  for (let i = 0; i < 3; i++) {
    const res = limiter.requestOtp('551234567');
    assert.equal(res.type, 'sent');
    clock += 1000;
  }
  assert.equal(limiter.requestOtp('551234567').type, 'rate_limited');
});

test('liveSaudiFleet filters Riyadh hubs and advances truck coordinates along route', () => {
  const units = seedSaudiFleet('MST-9042');
  const riyadhTow = filterAndEnrichFleet(units, 'TOW_TRUCK', 'RIYADH', 24.7136, 46.6753);
  assert.ok(riyadhTow.length >= 2);
  assert.equal(riyadhTow[0].assignedOrderCode, 'MST-9042');

  const moved = advanceUnitTick(riyadhTow[0], 0.1, 24.7136, 46.6753);
  assert.notEqual(moved.lat, riyadhTow[0].lat);
  assert.ok(moved.trail.length >= riyadhTow[0].trail.length);
});
