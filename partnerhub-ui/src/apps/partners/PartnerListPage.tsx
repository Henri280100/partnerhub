import { useEffect, useState } from 'react';
import {
  Alert,
  Button,
  Center,
  Group,
  Loader,
  Pagination,
  Paper,
  Stack,
  Table,
  Text,
  TextInput,
  Title,
} from '@mantine/core';
import { api, formatTimestamp, readError, type SpringPage } from '../../shared/api/client';
import { ConfirmDialog } from '../../shared/ui/ConfirmDialog';
import { SourceBadge } from '../../shared/ui/badges';
import { PartnerFormModal, type Partner } from './PartnerFormModal';

function categoryLabel(code: string | null): string {
  if (code === '1') {
    return 'Person';
  }
  if (code === '2') {
    return 'Organization';
  }
  return code ?? '—';
}

export function PartnerListPage() {
  const [rows, setRows] = useState<Partner[]>([]);
  const [total, setTotal] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [page, setPage] = useState(0);
  const [query, setQuery] = useState('');
  const [appliedQuery, setAppliedQuery] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [reloadKey, setReloadKey] = useState(0);
  const [editorOpen, setEditorOpen] = useState(false);
  const [editing, setEditing] = useState<Partner | null>(null);
  const [pendingDelete, setPendingDelete] = useState<Partner | null>(null);
  const [deleting, setDeleting] = useState(false);

  useEffect(() => {
    const handle = window.setTimeout(() => {
      setAppliedQuery(query.trim());
      setPage(0);
    }, 300);
    return () => window.clearTimeout(handle);
  }, [query]);

  useEffect(() => {
    let cancelled = false;
    async function load() {
      setLoading(true);
      setError(null);
      try {
        const response = await api.get<SpringPage<Partner>>('/api/partners', {
          params: {
            page,
            size: 20,
            sortBy: 'name',
            ...(appliedQuery ? { q: appliedQuery } : {}),
          },
        });
        if (cancelled) {
          return;
        }
        const content = response.data.content ?? [];
        if (page > 0 && content.length === 0 && (response.data.totalElements ?? 0) > 0) {
          setPage(page - 1);
          return;
        }
        setRows(content);
        setTotal(response.data.totalElements ?? 0);
        setTotalPages(response.data.totalPages ?? 0);
      } catch (err) {
        if (!cancelled) {
          setRows([]);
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
  }, [page, appliedQuery, reloadKey]);

  async function confirmDelete() {
    if (!pendingDelete) {
      return;
    }
    setDeleting(true);
    try {
      await api.delete(`/api/partners/${encodeURIComponent(pendingDelete.id)}`);
      setPendingDelete(null);
      setReloadKey((value) => value + 1);
    } catch (err) {
      setError(readError(err));
      setPendingDelete(null);
    } finally {
      setDeleting(false);
    }
  }

  return (
    <Stack gap="md">
      <Group justify="space-between" align="flex-end" wrap="wrap">
        <div>
          <Title order={2}>Partners</Title>
          <Text c="dimmed" size="sm" mt={4}>
            {loading ? 'Loading local catalog…' : `${total} partner${total === 1 ? '' : 's'}`}
          </Text>
        </div>
        <Group>
          <TextInput
            placeholder="Search id or name"
            aria-label="Search partners"
            value={query}
            onChange={(event) => setQuery(event.currentTarget.value)}
            w={220}
          />
          <Button variant="default" onClick={() => setReloadKey((value) => value + 1)}>
            Refresh
          </Button>
          <Button
            onClick={() => {
              setEditing(null);
              setEditorOpen(true);
            }}
          >
            New
          </Button>
        </Group>
      </Group>
      <Text c="dimmed" size="sm">
        Local create and edit stay in the hub database. They are not written back to S/4.
      </Text>
      {error && <Alert color="red">{error}</Alert>}
      {loading && rows.length === 0 && !error && (
        <Center py="xl">
          <Loader color="brand" />
        </Center>
      )}
      {!loading && !error && rows.length === 0 && (
        <Paper withBorder p="xl" radius="md">
          <Stack align="center" gap="xs">
            <Text fw={600}>{appliedQuery ? 'No matches' : 'No partners yet'}</Text>
            <Text c="dimmed" size="sm" ta="center">
              {appliedQuery
                ? `Nothing in the local catalog matches “${appliedQuery}”.`
                : 'Create a local partner, or sync from S/4 when the destination is available.'}
            </Text>
          </Stack>
        </Paper>
      )}
      {rows.length > 0 && (
        <Paper withBorder radius="md" shadow="xs">
          <Table.ScrollContainer minWidth={860}>
            <Table striped highlightOnHover verticalSpacing="sm">
              <Table.Thead>
                <Table.Tr>
                  <Table.Th>ID</Table.Th>
                  <Table.Th>Name</Table.Th>
                  <Table.Th>Category</Table.Th>
                  <Table.Th>Source</Table.Th>
                  <Table.Th>Last synced</Table.Th>
                  <Table.Th />
                </Table.Tr>
              </Table.Thead>
              <Table.Tbody>
                {rows.map((row) => (
                  <Table.Tr key={row.id}>
                    <Table.Td>{row.id}</Table.Td>
                    <Table.Td>{row.name}</Table.Td>
                    <Table.Td>{categoryLabel(row.category)}</Table.Td>
                    <Table.Td>
                      <SourceBadge source={row.source} />
                    </Table.Td>
                    <Table.Td>{formatTimestamp(row.lastSyncedAt)}</Table.Td>
                    <Table.Td>
                      <Group gap="xs" wrap="nowrap" justify="flex-end">
                        <Button
                          size="compact-xs"
                          variant="light"
                          onClick={() => {
                            setEditing(row);
                            setEditorOpen(true);
                          }}
                        >
                          Edit
                        </Button>
                        <Button size="compact-xs" variant="light" color="red" onClick={() => setPendingDelete(row)}>
                          Delete
                        </Button>
                      </Group>
                    </Table.Td>
                  </Table.Tr>
                ))}
              </Table.Tbody>
            </Table>
          </Table.ScrollContainer>
        </Paper>
      )}
      {totalPages > 1 && (
        <Group justify="flex-end">
          <Pagination total={totalPages} value={page + 1} onChange={(value) => setPage(value - 1)} />
        </Group>
      )}
      <PartnerFormModal
        key={`${editing?.id ?? 'new'}-${editorOpen ? 'open' : 'closed'}`}
        opened={editorOpen}
        partner={editing}
        onClose={() => setEditorOpen(false)}
        onSaved={() => {
          setEditorOpen(false);
          setReloadKey((value) => value + 1);
        }}
      />
      <ConfirmDialog
        opened={pendingDelete !== null}
        title="Delete partner"
        message={
          pendingDelete
            ? `Delete ${pendingDelete.name} (${pendingDelete.id})? This only removes the local catalog row.`
            : ''
        }
        confirmLabel="Delete"
        loading={deleting}
        onCancel={() => setPendingDelete(null)}
        onConfirm={() => void confirmDelete()}
      />
    </Stack>
  );
}
