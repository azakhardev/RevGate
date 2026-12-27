import { Button, Icon } from "@artemdev04/design-system";
import { useTranslation } from "react-i18next";
import { GitHubLogo } from "@/components/GitHubLogo";

// TODO(E1-2): start the GitHub OAuth login on click
export function GitHubLoginButton() {
  const { t } = useTranslation();

  return (
    <Button className="bg-[#24292f] text-white hover:bg-[#32383f]">
      <Icon as={GitHubLogo} color="inherit" size="sm" className="mr-2" />
      {t("auth.loginWithGitHub")}
    </Button>
  );
}
