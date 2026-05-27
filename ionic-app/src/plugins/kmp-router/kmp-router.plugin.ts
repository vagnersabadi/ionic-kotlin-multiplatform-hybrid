import { registerPlugin } from '@capacitor/core';
import type { KMPRouterPlugin } from './definitions';

const KMPRouter = registerPlugin<KMPRouterPlugin>('KMPRouter', {
  web: () => import('./web').then((m) => new m.KMPRouterWeb()),
});

export { KMPRouter };
