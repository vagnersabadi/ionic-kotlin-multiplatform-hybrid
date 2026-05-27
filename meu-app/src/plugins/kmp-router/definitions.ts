export interface KMPRouterPlugin {
  navigateTo(options: {
    route: string;
    params?: Record<string, unknown>;
  }): Promise<{ completed: boolean; data?: Record<string, unknown> }>;
}
