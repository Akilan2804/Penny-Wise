import type { CapacitorConfig } from '@capacitor/cli';

const config: CapacitorConfig = {
  appId: 'com.pennywise.app',
  appName: 'PennyWise',
  webDir: 'dist',
  server: {
    androidScheme: 'http',
  },
};

export default config;
