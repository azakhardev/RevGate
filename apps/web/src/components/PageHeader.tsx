import { Text } from "@artemdev04/design-system";

export function PageHeader({
  title,
  description,
}: {
  title: string;
  description: string;
}) {
  return (
    <div>
      <Text as="h1" size="xl" weight="bold">
        {title}
      </Text>
      <Text size="sm" className="text-text-secondary">
        {description}
      </Text>
    </div>
  );
}
