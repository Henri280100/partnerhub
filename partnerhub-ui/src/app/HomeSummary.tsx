import { useEffect, useState } from 'react';
import { Alert, Card, SimpleGrid, Skeleton, Text } from '@mantine/core';
import { api, readError, type SpringPage } from '../shared/api/client';
import { StatusBadge } from '../shared/ui/badges';

type SyncStatus = { status?: string };

export function HomeSummary() {
  const [partners, setPartners] = useState<number | null>(null);
  const [products, setProducts] = useState<number | null>(null);
  const [partnerSync, setPartnerSync] = useState('UNKNOWN');
  const [productSync, setProductSync] = useState('UNKNOWN');
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let cancelled = false;
    async function load() {
      setLoading(true);
      setError(null);
      try {
        const [partnerPage, productPage, partnerStatus, productStatus] = await Promise.all([
          api.get<SpringPage<unknown>>('/api/partners', { params: { page: 0, size: 1 } }),
          api.get<SpringPage<unknown>>('/api/products', { params: { page: 0, size: 1 } }),
          api.get<SyncStatus>('/api/sync/partners/status'),
          api.get<SyncStatus>('/api/sync/products/status'),
        ]);
        if (cancelled) {
          return;
        }
        setPartners(partnerPage.data.totalElements ?? 0);
        setProducts(productPage.data.totalElements ?? 0);
        setPartnerSync(partnerStatus.data.status ?? 'UNKNOWN');
        setProductSync(productStatus.data.status ?? 'UNKNOWN');
      } catch (err) {
        if (!cancelled) {
          setError(readError(err));
        }
      } finally {
        if (!cancelled) {
          setLoading(false);
        }
      }
    }
    void load();
    return () => {
      cancelled = true;
    };
  }, []);

  if (error) {
    return (
      <Alert color="red" title="Summary unavailable">
        {error}
      </Alert>
    );
  }

  return (
    <SimpleGrid cols={{ base: 1, xs: 2, md: 4 }}>
      <SummaryCard label="Partners" value={loading ? null : String(partners ?? 0)} hint="Local catalog" />
      <SummaryCard label="Products" value={loading ? null : String(products ?? 0)} hint="Local catalog" />
      <SummaryCard label="Partner sync" value={loading ? null : partnerSync} hint="Current run status" status />
      <SummaryCard label="Product sync" value={loading ? null : productSync} hint="Current run status" status />
    </SimpleGrid>
  );
}

function SummaryCard({
  label,
  value,
  hint,
  status,
}: {
  label: string;
  value: string | null;
  hint: string;
  status?: boolean;
}) {
  return (
    <Card withBorder padding="md" radius="md" shadow="xs">
      <Text size="xs" tt="uppercase" fw={700} c="dimmed">
        {label}
      </Text>
      {value === null ? (
        <Skeleton height={28} mt="sm" />
      ) : status ? (
        <div style={{ marginTop: 8 }}>
          <StatusBadge status={value} />
        </div>
      ) : (
        <Text fz={28} fw={700} c="brand.7" lh={1.2} mt={4}>
          {value}
        </Text>
      )}
      <Text size="xs" c="dimmed" mt="xs">
        {hint}
      </Text>
    </Card>
  );
}
