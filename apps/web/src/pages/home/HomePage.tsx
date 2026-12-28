import { Button, Text } from "@artemdev04/design-system";
import { useTranslation } from "react-i18next";
import { useHealth } from "@/api/generated";
import { LogoutButton } from "@/components/LogoutButton";
import { useSession } from "@/hooks/useSession";

export function HomePage() {
  const { t } = useTranslation();
  const { data: user } = useSession();
  const { data, isLoading } = useHealth();
  return (
    <div className="min-h-screen flex flex-col items-center justify-center gap-4 p-8">
      <Text as="h1" size="2xl" weight="bold">
        RevGate Web — OK
      </Text>
      <Text size="base" className="text-text-secondary">
        Design system, Tailwind CSS, React Router and TanStack Query are ready.
      </Text>

      <Button className="border-2">Design System Check</Button>
      <Text>
        Server status check:{" "}
        {!isLoading ? JSON.stringify(data, null, 2) : "Loading"}
      </Text>
      <Text>
        {t("auth.loggedInAs", { login: user?.login, role: user?.role })}
      </Text>
      <LogoutButton />
    </div>
  );
}
