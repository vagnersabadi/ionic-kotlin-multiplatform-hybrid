export class KMPRouterWeb {
  async navigateTo(options: { route: string; params?: Record<string, unknown> }) {
    console.warn('KMPRouter: web fallback called', options);
    return { completed: false };
  }
}
