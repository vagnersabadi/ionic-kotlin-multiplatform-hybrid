import { KMPRouter } from '../../plugins/kmp-router/kmp-router.plugin';

export async function openKMP() {
  try {
    const result = await KMPRouter.navigateTo({ route: '/kmp-home', params: { source: 'ionic' } });
    console.log('KMP result', result);
  } catch (e) {
    console.error('navigateTo failed', e);
  }
}
