import { Button, Label, Text } from "@artemdev04/design-system";
import { useHealth } from "@/api/generated";

export function HomePage() {
  const { data, isLoading } = useHealth();
  return (
    <main className="min-h-screen flex flex-col items-center justify-center gap-4 p-8">
      <Text as="h1" size="2xl" weight="bold">
        RevGate Web — OK
      </Text>
      <Text size="base" className="text-text-secondary">
        Design system, Tailwind CSS, React Router and TanStack Query are ready.
      </Text>

      <Button className="border-2">Design System Check</Button>
      <Label>CI-Check</Label>
      <Text>
        Server status check:{" "}
        {!isLoading ? JSON.stringify(data, null, 2) : "Loading"}
      </Text>
    </main>
  );
}
