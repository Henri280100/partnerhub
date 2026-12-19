import { Badge, Card, SimpleGrid, Stack, Text, Title } from '@mantine/core';
import { homeTiles, type AppId } from './catalog';
import { HomeSummary } from './HomeSummary';

export function HomeLauncher({ onOpen }: { onOpen: (id: AppId) => void }) {
  return (
    <Stack gap="lg">
      <div>
        <Title order={2}>My Home</Title>
        <Text c="dimmed" mt={4}>
          Open an app. It stays available as a tab until you close it.
        </Text>
      </div>
      <HomeSummary />
      <SimpleGrid cols={{ base: 1, sm: 2, lg: 3 }}>
        {homeTiles.map((tile) => (
          <Card
            key={tile.id}
            withBorder
            padding="lg"
            radius="md"
            shadow="sm"
            className="home-tile"
            tabIndex={0}
            role="button"
            aria-label={`Open ${tile.title}`}
            onClick={() => onOpen(tile.id)}
            onKeyDown={(event) => {
              if (event.key === 'Enter' || event.key === ' ') {
                event.preventDefault();
                onOpen(tile.id);
              }
            }}
          >
            <Badge variant="light" mb="sm">
              {tile.kicker}
            </Badge>
            <Text fw={600} size="lg">
              {tile.title}
            </Text>
            <Text c="dimmed" size="sm" mt="xs">
              {tile.description}
            </Text>
          </Card>
        ))}
      </SimpleGrid>
    </Stack>
  );
}
