export interface MostajelPalette {
  isDark: boolean;
  background: string;
  surface: string;
  surfaceElevated: string;
  surfaceSoft: string;
  border: string;
  textPrimary: string;
  textSecondary: string;
  emerald: string;
  emeraldDark: string;
  emeraldVibrant: string;
  emeraldSoft: string;
  teal: string;
  tealLight: string;
  tealSoft: string;
  navy: string;
  navyEnd: string;
  sky: string;
  skySoft: string;
  gold: string;
  goldSoft: string;
  indigo: string;
  indigoSoft: string;
  danger: string;
  dangerSoft: string;
  shadowColor: string;
}

export const LightPalette: MostajelPalette = {
  isDark: false,
  background: '#F7F8F6',
  surface: '#FFFFFF',
  surfaceElevated: '#FFFFFF',
  surfaceSoft: '#F1F4F2',
  border: '#E2E8E4',
  textPrimary: '#0C1D18',
  textSecondary: '#556862',
  emerald: '#0A5C43',
  emeraldDark: '#063D2C',
  emeraldVibrant: '#10B981',
  emeraldSoft: '#E7F5EF',
  teal: '#0B8274',
  tealLight: '#14A393',
  tealSoft: '#E3F5F2',
  navy: '#0B212A',
  navyEnd: '#12363E',
  sky: '#0369A1',
  skySoft: '#E8F3FB',
  gold: '#B58320',
  goldSoft: '#FCF5E5',
  indigo: '#4338CA',
  indigoSoft: '#EEF0FC',
  danger: '#C81E1E',
  dangerSoft: '#FDECEC',
  shadowColor: '#5D6F69',
};

export const DarkPalette: MostajelPalette = {
  isDark: true,
  background: '#070D10',
  surface: '#0E171D',
  surfaceElevated: '#121E25',
  surfaceSoft: '#0D161C',
  border: '#1E2F3A',
  textPrimary: '#F2F6F5',
  textSecondary: '#93A8A1',
  emerald: '#10B981',
  emeraldDark: '#063D2C',
  emeraldVibrant: '#34D399',
  emeraldSoft: '#0D2922',
  teal: '#14A393',
  tealLight: '#2DD4BF',
  tealSoft: '#0F2A2B',
  navy: '#0B212A',
  navyEnd: '#12363E',
  sky: '#38BDF8',
  skySoft: '#0E2436',
  gold: '#E5B454',
  goldSoft: '#2B2212',
  indigo: '#818CF8',
  indigoSoft: '#1B1F3A',
  danger: '#F87171',
  dangerSoft: '#341517',
  shadowColor: '#020507',
};
