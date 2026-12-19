import { Badge } from '@mantine/core';

function statusColor(status: string): string {
  switch (status) {
    case 'SUCCESS':
      return 'green';
    case 'ERROR':
    case 'PARTIAL_OR_ERROR':
      return 'red';
    case 'RUNNING':
    case 'ALREADY_RUNNING':
      return 'yellow';
    case 'IDLE':
      return 'gray';
    default:
      return 'brand';
  }
}

export function StatusBadge({ status }: { status: string | null | undefined }) {
  const value = status && status.trim() ? status : 'UNKNOWN';
  return (
    <Badge color={statusColor(value)} variant="light">
      {value}
    </Badge>
  );
}

export function SourceBadge({ source }: { source: string | null | undefined }) {
  const value = source && source.trim() ? source : '—';
  return (
    <Badge color={value === '—' ? 'gray' : 'brand'} variant={value === 'S4' ? 'filled' : 'light'}>
      {value}
    </Badge>
  );
}
