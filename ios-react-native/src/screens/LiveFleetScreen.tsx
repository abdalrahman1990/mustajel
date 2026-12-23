import React, { useMemo, useRef, useState } from 'react';
import {
  Alert,
  Pressable,
  ScrollView,
  StyleSheet,
  Text,
  View,
} from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import MapView, { Marker, Polyline, Region } from 'react-native-maps';
import { Ionicons } from '@expo/vector-icons';
import * as Haptics from 'expo-haptics';
import { useAppState } from '../context/AppStateContext';
import {
  filterAndEnrichFleet,
  FleetCategory,
  LiveTrackedUnit,
  SAUDI_CITY_HUBS,
  SaudiCityCode,
} from '../domain/liveSaudiFleet';
import { strings, t } from '../i18n/translations';

interface Props {
  onOpenOrders: () => void;
}

export const LiveFleetScreen: React.FC<Props> = ({ onOpenOrders }) => {
  const { lang, isRtl, palette, fleet, telemetrySource, customerCoords, createOrder } =
    useAppState();
  const mapRef = useRef<MapView | null>(null);
  const [cityCode, setCityCode] = useState<SaudiCityCode>('RIYADH');
  const [category, setCategory] = useState<FleetCategory>('ALL');
  const [selectedId, setSelectedId] = useState<string | null>('p13');

  const filtered = useMemo(
    () => filterAndEnrichFleet(fleet, category, cityCode, customerCoords.lat, customerCoords.lng),
    [fleet, category, cityCode, customerCoords.lat, customerCoords.lng],
  );

  const selectedUnit: LiveTrackedUnit | undefined =
    filtered.find((u) => u.id === selectedId) ?? filtered[0];

  const initialHub = SAUDI_CITY_HUBS.find((h) => h.code === 'RIYADH')!;
  const initialRegion: Region = {
    latitude: initialHub.centerLat,
    longitude: initialHub.centerLng,
    latitudeDelta: initialHub.latDelta,
    longitudeDelta: initialHub.lngDelta,
  };

  const handleSelectCity = (code: SaudiCityCode) => {
    setCityCode(code);
    const hub = SAUDI_CITY_HUBS.find((h) => h.code === code);
    if (hub && mapRef.current) {
      mapRef.current.animateToRegion(
        {
          latitude: hub.centerLat,
          longitude: hub.centerLng,
          latitudeDelta: hub.latDelta,
          longitudeDelta: hub.lngDelta,
        },
        450,
      );
    }
  };

  const handleDispatchSelected = () => {
    if (!selectedUnit) return;
    void Haptics.notificationAsync(Haptics.NotificationFeedbackType.Success);
    const order = createOrder({
      serviceSlug: selectedUnit.serviceSlug,
      titleAr: selectedUnit.category === 'TOW_TRUCK' ? 'سطحة السيارات' : 'صيانة فورية',
      titleEn: selectedUnit.category === 'TOW_TRUCK' ? 'Car Towing' : 'Rapid Maintenance',
      providerNameAr: selectedUnit.nameAr,
      providerNameEn: selectedUnit.nameEn,
      district: t(lang, selectedUnit.districtAr, selectedUnit.districtEn),
      totalSar: selectedUnit.category === 'TOW_TRUCK' ? 165 : 130,
    });
    Alert.alert(
      t(lang, 'تم إرسال الطلب للمزود', 'Dispatched to Provider'),
      t(
        lang,
        `تم تعيين ${selectedUnit.nameAr} للطلب ${order.orderCode}`,
        `${selectedUnit.nameEn} assigned to ${order.orderCode}`,
      ),
      [{ text: t(lang, 'متابعة الطلب', 'Track Order'), onPress: onOpenOrders }],
    );
  };

  const rowDir = isRtl ? 'row-reverse' : 'row';
  const textAlign = isRtl ? 'right' : 'left';

  return (
    <SafeAreaView style={[styles.safe, { backgroundColor: palette.background }]} edges={['top']}>
      {/* Header + Honest Telemetry Source Badge */}
      <View style={[styles.header, { flexDirection: rowDir }]}>
        <Text style={[styles.title, { color: palette.textPrimary }]}>
          {t(lang, strings.fleet.title.ar, strings.fleet.title.en)}
        </Text>
        <View
          style={[
            styles.sourceBadge,
            {
              backgroundColor:
                telemetrySource === 'LIVE_BACKEND' ? palette.emeraldSoft : palette.goldSoft,
            },
          ]}
        >
          <View
            style={[
              styles.sourceDot,
              {
                backgroundColor:
                  telemetrySource === 'LIVE_BACKEND' ? palette.emeraldVibrant : palette.gold,
              },
            ]}
          />
          <Text
            style={[
              styles.sourceText,
              { color: telemetrySource === 'LIVE_BACKEND' ? palette.emerald : palette.gold },
            ]}
          >
            {telemetrySource === 'LIVE_BACKEND'
              ? t(lang, strings.fleet.liveBackend.ar, strings.fleet.liveBackend.en)
              : t(lang, strings.fleet.simulationMode.ar, strings.fleet.simulationMode.en)}
          </Text>
        </View>
      </View>

      {/* City Hub Chips */}
      <ScrollView
        horizontal
        showsHorizontalScrollIndicator={false}
        contentContainerStyle={styles.chipsScroll}
      >
        {SAUDI_CITY_HUBS.map((hub) => {
          const active = cityCode === hub.code;
          return (
            <Pressable
              key={hub.code}
              onPress={() => handleSelectCity(hub.code)}
              style={[
                styles.chip,
                {
                  backgroundColor: active ? palette.emerald : palette.surface,
                  borderColor: active ? palette.emerald : palette.border,
                },
              ]}
            >
              <Text style={[styles.chipText, { color: active ? '#FFFFFF' : palette.textPrimary }]}>
                {t(lang, hub.labelAr, hub.labelEn)}
              </Text>
            </Pressable>
          );
        })}
      </ScrollView>

      {/* Category Filter */}
      <View style={[styles.categoryRow, { flexDirection: rowDir }]}>
        {(['ALL', 'TOW_TRUCK', 'MAINTENANCE'] as FleetCategory[]).map((cat) => {
          const active = category === cat;
          const label =
            cat === 'ALL'
              ? t(lang, strings.fleet.all.ar, strings.fleet.all.en)
              : cat === 'TOW_TRUCK'
                ? t(lang, strings.fleet.towTrucks.ar, strings.fleet.towTrucks.en)
                : t(lang, strings.fleet.maintenance.ar, strings.fleet.maintenance.en);
          return (
            <Pressable
              key={cat}
              onPress={() => setCategory(cat)}
              style={[
                styles.catBtn,
                {
                  backgroundColor: active ? palette.navy : palette.surface,
                  borderColor: active ? palette.navy : palette.border,
                },
              ]}
            >
              <Text style={[styles.catBtnText, { color: active ? '#FFFFFF' : palette.textPrimary }]}>
                {label}
              </Text>
            </Pressable>
          );
        })}
      </View>

      {/* Live Map (Native Apple MapKit on iOS automatically; Google Maps when key set) */}
      <View style={styles.mapWrap}>
        <MapView
          ref={mapRef}
          style={StyleSheet.absoluteFill}
          initialRegion={initialRegion}
          showsCompass
          showsUserLocation
        >
          {/* Customer Anchor */}
          <Marker
            coordinate={{ latitude: customerCoords.lat, longitude: customerCoords.lng }}
            title={t(lang, 'موقعك الحالي', 'Your Location')}
            pinColor="#0B8274"
          />

          {/* Fleet Units & Route Trails */}
          {filtered.map((unit) => {
            const isSelected = selectedUnit?.id === unit.id;
            const color = unit.category === 'TOW_TRUCK' ? '#0A5C43' : '#0369A1';
            return (
              <React.Fragment key={unit.id}>
                {unit.trail.length >= 2 ? (
                  <Polyline
                    coordinates={unit.trail.map((p) => ({ latitude: p.lat, longitude: p.lng }))}
                    strokeColor={color}
                    strokeWidth={isSelected ? 4 : 2}
                  />
                ) : null}
                <Marker
                  coordinate={{ latitude: unit.lat, longitude: unit.lng }}
                  title={t(lang, unit.nameAr, unit.nameEn)}
                  description={`${unit.etaMins} ${t(lang, 'د', 'm')} • ${unit.speedKmh} ${t(lang, 'كم/س', 'km/h')}`}
                  onPress={() => setSelectedId(unit.id)}
                >
                  <View
                    style={[
                      styles.markerBubble,
                      {
                        backgroundColor: color,
                        borderColor: isSelected ? '#FDE68A' : '#FFFFFF',
                        transform: [{ scale: isSelected ? 1.15 : 1 }],
                      },
                    ]}
                  >
                    <Ionicons
                      name={unit.category === 'TOW_TRUCK' ? 'car-sport' : 'construct'}
                      size={16}
                      color="#FFFFFF"
                    />
                  </View>
                </Marker>
              </React.Fragment>
            );
          })}
        </MapView>

        {/* Bottom Selected Unit Card */}
        {selectedUnit ? (
          <View
            style={[
              styles.bottomCard,
              { backgroundColor: palette.surface, borderColor: palette.border },
            ]}
          >
            <View style={[styles.cardTop, { flexDirection: rowDir }]}>
              <View style={{ flex: 1 }}>
                <Text style={[styles.unitName, { color: palette.textPrimary, textAlign }]}>
                  {t(lang, selectedUnit.nameAr, selectedUnit.nameEn)}
                </Text>
                <Text style={[styles.unitSub, { color: palette.textSecondary, textAlign }]}>
                  {t(lang, selectedUnit.vehicleAr, selectedUnit.vehicleEn)}
                </Text>
              </View>
              <View style={[styles.ratingChip, { backgroundColor: palette.goldSoft }]}>
                <Ionicons name="star" size={14} color={palette.gold} />
                <Text style={[styles.ratingText, { color: palette.gold }]}>
                  {selectedUnit.rating.toFixed(1)}
                </Text>
              </View>
            </View>

            <View style={[styles.statsRow, { flexDirection: rowDir }]}>
              <Text style={[styles.statText, { color: palette.emerald }]}>
                {selectedUnit.etaMins} {t(lang, strings.fleet.etaMin.ar, strings.fleet.etaMin.en)}
              </Text>
              <Text style={[styles.statText, { color: palette.textSecondary }]}>
                {selectedUnit.distanceKm.toFixed(1)} {t(lang, strings.fleet.km.ar, strings.fleet.km.en)}
              </Text>
              <Text style={[styles.statText, { color: palette.textSecondary }]}>
                {selectedUnit.speedKmh} {t(lang, strings.fleet.kmh.ar, strings.fleet.kmh.en)}
              </Text>
            </View>

            <Pressable onPress={handleDispatchSelected} style={styles.dispatchBtn}>
              <Text style={styles.dispatchBtnText}>
                {t(lang, strings.fleet.requestNow.ar, strings.fleet.requestNow.en)}
              </Text>
            </Pressable>
          </View>
        ) : null}
      </View>
    </SafeAreaView>
  );
};

const styles = StyleSheet.create({
  safe: { flex: 1 },
  header: {
    paddingHorizontal: 16,
    paddingTop: 8,
    paddingBottom: 6,
    alignItems: 'center',
    justifyContent: 'space-between',
    gap: 8,
  },
  title: { fontSize: 18, fontWeight: '800', flex: 1 },
  sourceBadge: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 6,
    paddingHorizontal: 10,
    paddingVertical: 6,
    borderRadius: 99,
  },
  sourceDot: { width: 7, height: 7, borderRadius: 4 },
  sourceText: { fontSize: 11, fontWeight: '700' },
  chipsScroll: { paddingHorizontal: 16, gap: 8, paddingVertical: 6 },
  chip: {
    height: 36,
    paddingHorizontal: 14,
    borderRadius: 18,
    borderWidth: 1,
    alignItems: 'center',
    justifyContent: 'center',
  },
  chipText: { fontSize: 13, fontWeight: '700' },
  categoryRow: { paddingHorizontal: 16, gap: 8, paddingBottom: 8 },
  catBtn: {
    flex: 1,
    height: 38,
    borderRadius: 12,
    borderWidth: 1,
    alignItems: 'center',
    justifyContent: 'center',
  },
  catBtnText: { fontSize: 12, fontWeight: '700' },
  mapWrap: { flex: 1, position: 'relative' },
  markerBubble: {
    width: 34,
    height: 34,
    borderRadius: 17,
    borderWidth: 2,
    alignItems: 'center',
    justifyContent: 'center',
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 3 },
    shadowOpacity: 0.28,
    shadowRadius: 4,
  },
  bottomCard: {
    position: 'absolute',
    left: 14,
    right: 14,
    bottom: 14,
    borderRadius: 20,
    borderWidth: 1,
    padding: 14,
    gap: 10,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 6 },
    shadowOpacity: 0.16,
    shadowRadius: 12,
    elevation: 6,
  },
  cardTop: { alignItems: 'center', gap: 10 },
  unitName: { fontSize: 16, fontWeight: '800' },
  unitSub: { fontSize: 12, marginTop: 2 },
  ratingChip: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 4,
    paddingHorizontal: 9,
    paddingVertical: 5,
    borderRadius: 10,
  },
  ratingText: { fontSize: 13, fontWeight: '800' },
  statsRow: { justifyContent: 'space-between', paddingVertical: 2 },
  statText: { fontSize: 13, fontWeight: '700' },
  dispatchBtn: {
    height: 46,
    borderRadius: 14,
    backgroundColor: '#0A5C43',
    alignItems: 'center',
    justifyContent: 'center',
  },
  dispatchBtnText: { color: '#FFFFFF', fontSize: 15, fontWeight: '800' },
});
