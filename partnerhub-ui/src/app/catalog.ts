export const homeTiles = [
  {
    id: 'partners',
    title: 'Partners',
    kicker: 'BP',
    description: 'Create, edit, and review business partners in the local catalog.',
  },
  {
    id: 'products',
    title: 'Products',
    kicker: 'PR',
    description: 'Manage the product catalog without a live S/4 connection.',
  },
  {
    id: 'sync',
    title: 'Sync Center',
    kicker: 'SY',
    description: 'Run partner and product sync. Errors are expected while S/4 is offline.',
  },
] as const;

export type AppId = (typeof homeTiles)[number]['id'];
