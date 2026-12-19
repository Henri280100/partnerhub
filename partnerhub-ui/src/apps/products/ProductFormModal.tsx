import { useState } from 'react';
import { Alert, Button, Group, Modal, Stack, TextInput } from '@mantine/core';
import { useForm } from '@mantine/form';
import { api, readError } from '../../shared/api/client';

export type Product = {
  id: string;
  name: string | null;
  type: string | null;
  groupName: string | null;
  source: string | null;
  lastSyncedAt: string | null;
};

type ProductFormValues = {
  id: string;
  name: string;
  type: string;
  groupName: string;
};

function toForm(product: Product | null): ProductFormValues {
  return {
    id: product?.id ?? '',
    name: product?.name ?? '',
    type: product?.type ?? '',
    groupName: product?.groupName ?? '',
  };
}

function validateId(value: string): string | null {
  const id = value.trim();
  if (!id) {
    return 'ID is required';
  }
  if (id.length > 40) {
    return 'ID must be 40 characters or fewer';
  }
  if (!/^[A-Za-z0-9_-]+$/.test(id)) {
    return 'Use letters, numbers, hyphens, or underscores';
  }
  return null;
}

export function ProductFormModal({
  opened,
  product,
  onClose,
  onSaved,
}: {
  opened: boolean;
  product: Product | null;
  onClose: () => void;
  onSaved: () => void;
}) {
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const form = useForm<ProductFormValues>({
    mode: 'controlled',
    initialValues: toForm(product),
    validate: {
      id: validateId,
      name: (value) => (value.trim() ? null : 'Name is required'),
    },
  });

  async function handleSubmit(values: ProductFormValues) {
    setSaving(true);
    setError(null);
    const payload = {
      id: values.id.trim(),
      name: values.name.trim(),
      type: values.type.trim() || null,
      groupName: values.groupName.trim() || null,
    };
    try {
      if (product) {
        await api.put(`/api/products/${encodeURIComponent(product.id)}`, payload);
      } else {
        await api.post('/api/products', payload);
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
      title={product ? `Edit ${product.id}` : 'New product'}
      centered
      closeOnClickOutside={!saving}
    >
      <form onSubmit={form.onSubmit((values) => void handleSubmit(values))}>
        <Stack gap="sm">
          <TextInput
            label="ID"
            description="Up to 40 characters. Not written back to S/4."
            required
            disabled={product !== null}
            {...form.getInputProps('id')}
          />
          <TextInput label="Name" required {...form.getInputProps('name')} />
          <TextInput label="Type" {...form.getInputProps('type')} />
          <TextInput label="Group" {...form.getInputProps('groupName')} />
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
