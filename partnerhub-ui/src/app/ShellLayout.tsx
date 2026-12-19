import { useEffect, useState, type ReactNode } from 'react';
import { AppShell, Badge, Button, Group, Text, Title } from '@mantine/core';
import { api } from '../shared/api/client';

export type ShellTab = {
  id: string;
  title: string;
};

type HealthState = 'checking' | 'up' | 'down';

export function ShellLayout({
  activeId,
  tabs,
  onSelect,
  onClose,
  children,
}: {
  activeId: string;
  tabs: ShellTab[];
  onSelect: (id: string) => void;
  onClose: (id: string) => void;
  children: ReactNode;
}) {
  const [health, setHealth] = useState<HealthState>('checking');

  useEffect(() => {
    let cancelled = false;
    api
      .get<{ status?: string }>('/api/health')
      .then((response) => {
        if (!cancelled) {
          setHealth(response.data.status === 'UP' ? 'up' : 'down');
        }
      })
      .catch(() => {
        if (!cancelled) {
          setHealth('down');
        }
      });
    return () => {
      cancelled = true;
    };
  }, []);

  const healthColor = health === 'up' ? 'green' : health === 'down' ? 'red' : 'gray';
  const healthLabel = health === 'checking' ? 'API checking' : health === 'up' ? 'API online' : 'API offline';

  return (
    <AppShell
      header={{ height: 108 }}
      padding="md"
      styles={{ main: { background: 'var(--mantine-color-gray-0)' } }}
    >
      <AppShell.Header>
        <Group h={64} px="md" justify="space-between" bg="brand.8" wrap="nowrap">
          <div>
            <Text size="xs" tt="uppercase" fw={700} c="brand.1" style={{ letterSpacing: '0.08em' }}>
              PartnerHub
            </Text>
            <Title order={3} c="white">
              Workspace
            </Title>
          </div>
          <Badge color={healthColor} variant="light" size="lg">
            {healthLabel}
          </Badge>
        </Group>
        <Group
          h={44}
          px="sm"
          gap={6}
          bg="brand.9"
          wrap="nowrap"
          style={{ overflowX: 'auto' }}
          role="navigation"
          aria-label="Open apps"
        >
          <Button
            size="compact-sm"
            variant={activeId === 'home' ? 'white' : 'subtle'}
            color="brand"
            c={activeId === 'home' ? 'brand.8' : 'white'}
            onClick={() => onSelect('home')}
            aria-current={activeId === 'home' ? 'page' : undefined}
          >
            Home
          </Button>
          {tabs.map((tab) => {
            const active = activeId === tab.id;
            return (
              <Group key={tab.id} gap={0} wrap="nowrap" bg={active ? 'white' : 'transparent'} style={{ borderRadius: 8 }}>
                <Button
                  size="compact-sm"
                  variant="subtle"
                  color="brand"
                  c={active ? 'brand.8' : 'white'}
                  onClick={() => onSelect(tab.id)}
                  aria-current={active ? 'page' : undefined}
                >
                  {tab.title}
                </Button>
                <Button
                  size="compact-sm"
                  variant="subtle"
                  color="brand"
                  c={active ? 'brand.8' : 'white'}
                  aria-label={`Close ${tab.title}`}
                  onClick={() => onClose(tab.id)}
                >
                  ×
                </Button>
              </Group>
            );
          })}
        </Group>
      </AppShell.Header>
      <AppShell.Main>{children}</AppShell.Main>
    </AppShell>
  );
}
