import { Button, Icon } from "@artemdev04/design-system";
import { useTranslation } from "react-i18next";
import { GitHubLogo } from "@/components/GitHubLogo";
import { API_URL } from "@/utils/config";

// A full page load, because core redirects the browser to GitHub
export function GitHubLoginButton() {
  const { t } = useTranslation();

  return (
    <Button asChild className="bg-[#24292f] text-white hover:bg-[#32383f]">
      <a href={`${API_URL}/oauth2/authorization/github`}>
        <Icon as={GitHubLogo} color="inherit" size="sm" className="mr-2" />
        {t("auth.loginWithGitHub")}
      </a>
    </Button>
  );
}
