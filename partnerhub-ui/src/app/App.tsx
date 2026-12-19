import { useState } from 'react';
import { PartnerListPage } from '../apps/partners/PartnerListPage';
import { ProductListPage } from '../apps/products/ProductListPage';
import { SyncCenterPage } from '../apps/sync-center/SyncCenterPage';
import { homeTiles, type AppId } from './catalog';
import { HomeLauncher } from './HomeLauncher';
import { ShellLayout } from './ShellLayout';

type OpenTab = {
  id: AppId;
  title: string;
};

export default function App() {
  const [tabs, setTabs] = useState<OpenTab[]>([]);
  const [activeId, setActiveId] = useState<'home' | AppId>('home');

  function openApp(id: AppId) {
    const tile = homeTiles.find((item) => item.id === id);
    if (!tile) {
      return;
    }
    setTabs((current) =>
      current.some((tab) => tab.id === id) ? current : [...current, { id, title: tile.title }],
    );
    setActiveId(id);
  }

  function select(id: string) {
    if (id === 'home' || homeTiles.some((tile) => tile.id === id)) {
      setActiveId(id as 'home' | AppId);
    }
  }

  function closeTab(id: string) {
    setTabs((current) => current.filter((tab) => tab.id !== id));
    setActiveId((current) => (current === id ? 'home' : current));
  }

  return (
    <ShellLayout activeId={activeId} tabs={tabs} onSelect={select} onClose={closeTab}>
      {activeId === 'home' && <HomeLauncher onOpen={openApp} />}
      {activeId === 'partners' && <PartnerListPage />}
      {activeId === 'products' && <ProductListPage />}
      {activeId === 'sync' && <SyncCenterPage />}
    </ShellLayout>
  );
}
