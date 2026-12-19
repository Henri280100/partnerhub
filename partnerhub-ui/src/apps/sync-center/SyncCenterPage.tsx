import { useEffect, useState } from 'react';
import { Alert, Button, Code, Group, Paper, SimpleGrid, Stack, Text, Title } from '@mantine/core';
import { api, readError } from '../../shared/api/client';
import { StatusBadge } from '../../shared/ui/badges';

type SyncKind = 'partners' | 'products';

export function SyncCenterPage() {
  const [pending, setPending] = useState<SyncKind | null>(null);
  const [result, setResult] = useState<Record<string, unknown> | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [partnerStatus, setPartnerStatus] = useState('…');
  const [productStatus, setProductStatus] = useState('…');
  const [statusError, setStatusError] = useState<string | null>(null);

  useEffect(() => {
    let cancelled = false;
    Promise.all([
      api.get<{ status?: string }>('/api/sync/partners/status'),
      api.get<{ status?: string }>('/api/sync/products/status'),
    ])
      .then(([partners, products]) => {
        if (cancelled) {
          return;
        }
        setPartnerStatus(partners.data.status ?? 'UNKNOWN');
        setProductStatus(products.data.status ?? 'UNKNOWN');
        setStatusError(null);
      })
      .catch((err: unknown) => {
        if (!cancelled) {
          setStatusError(readError(err));
        }
      });
    return () => {
      cancelled = true;
    };
  }, [pending]);

  async function run(kind: SyncKind) {
    setPending(kind);
    setError(null);
    try {
      const response = await api.post<Record<string, unknown>>(`/api/sync/${kind}`, undefined, {
        params: { destination: 'S4HANA', top: 20 },
      });
      setResult(response.data);
    } catch (err) {
      setResult(null);
      setError(readError(err));
    } finally {
      setPending(null);
    }
  }

  return (
    <Stack gap="md">
      <div>
        <Title order={2}>Sync Center</Title>
        <Text c="dimmed" mt={4} maw={720}>
          These calls reach S/4 through the configured destination. While the sandbox is offline, ERROR is the
          expected result. A second click during a run returns ALREADY_RUNNING.
        </Text>
      </div>
      {statusError && <Alert color="red">{statusError}</Alert>}
      <SimpleGrid cols={{ base: 1, sm: 2 }}>
        <Paper withBorder p="md" radius="md">
          <Group justify="space-between" mb="md">
            <Text fw={600}>Partners</Text>
            <StatusBadge status={partnerStatus} />
          </Group>
          <Button loading={pending === 'partners'} disabled={pending !== null} onClick={() => void run('partners')}>
            Sync partners
          </Button>
        </Paper>
        <Paper withBorder p="md" radius="md">
          <Group justify="space-between" mb="md">
            <Text fw={600}>Products</Text>
            <StatusBadge status={productStatus} />
          </Group>
          <Button loading={pending === 'products'} disabled={pending !== null} onClick={() => void run('products')}>
            Sync products
          </Button>
        </Paper>
      </SimpleGrid>
      {error && <Alert color="red">{error}</Alert>}
      {result && (
        <Paper withBorder p="md" radius="md">
          <Group mb="sm">
            <Text fw={600}>Last response</Text>
            <StatusBadge status={String(result.status ?? 'UNKNOWN')} />
          </Group>
          <Code block>{JSON.stringify(result, null, 2)}</Code>
        </Paper>
      )}
    </Stack>
  );
}
