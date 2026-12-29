import { useState } from "react";
import { Icon, IconButton } from "@artemdev04/design-system";
import { Moon, Sun } from "lucide-react";
import { useTranslation } from "react-i18next";
import { getTheme, saveTheme } from "@/utils/theme";

export function ThemeButton() {
  const { t } = useTranslation();
  const [theme, setTheme] = useState(getTheme);
  const next = theme === "dark" ? "light" : "dark";

  return (
    <IconButton
      variant="outline"
      size="md"
      aria-label={t(`layout.theme.${next}`)}
      onClick={() => {
        saveTheme(next);
        setTheme(next);
      }}
    >
      <Icon as={next === "dark" ? Moon : Sun} size="sm" />
    </IconButton>
  );
}
