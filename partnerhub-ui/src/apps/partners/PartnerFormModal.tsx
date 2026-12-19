import { useState } from 'react';
import { Alert, Button, Group, Modal, Select, Stack, TextInput } from '@mantine/core';
import { useForm } from '@mantine/form';
import { api, readError } from '../../shared/api/client';

export type Partner = {
  id: string;
  name: string;
  category: string | null;
  firstName: string | null;
  lastName: string | null;
  fullName: string | null;
  source: string | null;
  lastSyncedAt: string | null;
};

type PartnerFormValues = {
  id: string;
  name: string;
  category: string | null;
  firstName: string;
  lastName: string;
  fullName: string;
};

function toForm(partner: Partner | null): PartnerFormValues {
  return {
    id: partner?.id ?? '',
    name: partner?.name ?? '',
    category: partner?.category ?? null,
    firstName: partner?.firstName ?? '',
    lastName: partner?.lastName ?? '',
    fullName: partner?.fullName ?? '',
  };
}

function validateId(value: string): string | null {
  const id = value.trim();
  if (!id) {
    return 'ID is required';
  }
  if (id.length > 10) {
    return 'ID must be 10 characters or fewer';
  }
  if (!/^[A-Za-z0-9_-]+$/.test(id)) {
    return 'Use letters, numbers, hyphens, or underscores';
  }
  return null;
}

export function PartnerFormModal({
  opened,
  partner,
  onClose,
  onSaved,
}: {
  opened: boolean;
  partner: Partner | null;
  onClose: () => void;
  onSaved: () => void;
}) {
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const form = useForm<PartnerFormValues>({
    mode: 'controlled',
    initialValues: toForm(partner),
    validate: {
      id: validateId,
      name: (value) => (value.trim() ? null : 'Name is required'),
    },
  });

  async function handleSubmit(values: PartnerFormValues) {
    setSaving(true);
    setError(null);
    const payload = {
      id: values.id.trim(),
      name: values.name.trim(),
      category: values.category || null,
      firstName: values.firstName.trim() || null,
      lastName: values.lastName.trim() || null,
      fullName: values.fullName.trim() || null,
    };
    try {
      if (partner) {
        await api.put(`/api/partners/${encodeURIComponent(partner.id)}`, payload);
      } else {
        await api.post('/api/partners', payload);
      }
      onSaved();
    } catch (err) {
      setError(readError(err));
    } finally {
      setSaving(false);
    }
  }

  return (
    <Modal
      opened={opened}
      onClose={onClose}
      title={partner ? `Edit ${partner.id}` : 'New partner'}
      centered
      closeOnClickOutside={!saving}
    >
      <form onSubmit={form.onSubmit((values) => void handleSubmit(values))}>
        <Stack gap="sm">
          <TextInput
            label="ID"
            description="Up to 10 characters. Not written back to S/4."
            required
            disabled={partner !== null}
            {...form.getInputProps('id')}
          />
          <TextInput label="Name" required {...form.getInputProps('name')} />
          <Select
            label="Category"
            placeholder="Unspecified"
            clearable
            data={[
              { value: '1', label: 'Person' },
              { value: '2', label: 'Organization' },
            ]}
            {...form.getInputProps('category')}
          />
          <TextInput label="First name" {...form.getInputProps('firstName')} />
          <TextInput label="Last name" {...form.getInputProps('lastName')} />
          <TextInput label="Full name" {...form.getInputProps('fullName')} />
          {error && <Alert color="red">{error}</Alert>}
          <Group justify="flex-end">
            <Button variant="default" onClick={onClose} disabled={saving}>
              Cancel
            </Button>
            <Button type="submit" loading={saving}>
              Save
            </Button>
          </Group>
        </Stack>
      </form>
    </Modal>
  );
}
