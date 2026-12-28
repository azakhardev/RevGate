import { Text } from "@artemdev04/design-system";
import { useTranslation } from "react-i18next";
import { GitHubLoginButton } from "@/components/GitHubLoginButton";
import { APP_NAME } from "@/utils/config";

export function LoginPage() {
  const { t } = useTranslation();

  return (
    <div className="flex min-h-screen flex-col items-center justify-center gap-6 p-8">
      <Text as="h1" size="4xl" weight="bold" align="center">
        {APP_NAME}
      </Text>
      <Text size="base" align="center" className="max-w-md text-text-secondary">
        {t("auth.description")}
      </Text>
      <GitHubLoginButton />
    </div>
  );
}
