import { Button, Icon } from "@artemdev04/design-system";
import { useTranslation } from "react-i18next";
import { Link } from "react-router-dom";
import { GitHubLogo } from "@/components/GitHubLogo";

// TODO(E1-2): replace the link with the GitHub OAuth login
export function GitHubLoginButton() {
  const { t } = useTranslation();

  return (
    <Button asChild className="bg-[#24292f] text-white hover:bg-[#32383f]">
      <Link to="/dashboard">
        <Icon as={GitHubLogo} color="inherit" size="sm" className="mr-2" />
        {t("auth.loginWithGitHub")}
      </Link>
    </Button>
  );
}
