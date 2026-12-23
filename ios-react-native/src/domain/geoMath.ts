/**
 * Pure TypeScript parity port of shared/src/commonMain/kotlin/com/mostajel/shared/domain/SharedGeoMath.kt
 */
const EARTH_RADIUS_KM = 6371.0;

function toRadians(deg: number): number {
  return (deg * Math.PI) / 180.0;
}

function toDegrees(rad: number): number {
  return (rad * 180.0) / Math.PI;
}

export function haversineKm(lat1: number, lng1: number, lat2: number, lng2: number): number {
  const dLat = toRadians(lat2 - lat1);
  const dLng = toRadians(lng2 - lng1);
  const rLat1 = toRadians(lat1);
  const rLat2 = toRadians(lat2);
  const a =
    Math.sin(dLat / 2) ** 2 +
    Math.cos(rLat1) * Math.cos(rLat2) * Math.sin(dLng / 2) ** 2;
  const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(Math.max(0, 1 - a)));
  return Math.round(EARTH_RADIUS_KM * c * 10) / 10;
}

export function computeBearingDeg(lat1: number, lng1: number, lat2: number, lng2: number): number {
  if (Math.abs(lat2 - lat1) < 1e-6 && Math.abs(lng2 - lng1) < 1e-6) return 0;
  const phi1 = toRadians(lat1);
  const phi2 = toRadians(lat2);
  const dLambda = toRadians(lng2 - lng1);
  const y = Math.sin(dLambda) * Math.cos(phi2);
  const x =
    Math.cos(phi1) * Math.sin(phi2) -
    Math.sin(phi1) * Math.cos(phi2) * Math.cos(dLambda);
  return ((toDegrees(Math.atan2(y, x)) + 360) % 360);
}

export function calculateTowingRangeSar(
  baseSar: number,
  perKmSar: number,
  distanceKm: number,
): [number, number] {
  const safeDistance = Math.max(0, distanceKm);
  const minSar = Math.round(baseSar + safeDistance * perKmSar);
  const maxSar = minSar + 55;
  return [minSar, maxSar];
}

export function estimateArrivalMinutes(distanceKm: number, avgSpeedKmh = 35): number {
  if (distanceKm <= 0.4) return 3;
  return Math.max(4, Math.min(90, Math.round((distanceKm / avgSpeedKmh) * 60 + 3)));
}
