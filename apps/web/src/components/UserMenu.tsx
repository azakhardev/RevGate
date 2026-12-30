import {
  Avatar,
  AvatarFallback,
  AvatarImage,
  Dropdown,
  DropdownItem,
  DropdownMenu,
  DropdownTrigger,
  Icon,
  Separator,
  Text,
  toast,
} from "@artemdev04/design-system";
import { useQueryClient } from "@tanstack/react-query";
import { Check, ChevronDown, LogOut } from "lucide-react";
import { useTranslation } from "react-i18next";
import { useNavigate } from "react-router-dom";
import { useLogout } from "@/api/generated";
import { useSession } from "@/hooks/useSession";
import { LANGUAGES, saveLanguage } from "@/i18n";
import { getErrorCode } from "@/utils/apiError";

// Each language is written in itself, so users can find theirs
function languageName(code: string) {
  return new Intl.DisplayNames(code, { type: "language" }).of(code) ?? code;
}

/** Shows who is logged in and offers their language and logout. */
export function UserMenu() {
  const { t, i18n } = useTranslation();
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const { data: user } = useSession();
  const { mutate: logout, isPending } = useLogout({
    mutation: {
      onSuccess: () => {
        queryClient.clear(); // Removes data that belongs to the logged-out user
        navigate("/login", { replace: true });
      },
      onError: (error) =>
        toast({
          variant: "error",
          title: t("auth.logoutFailed"),
          description: t(`errors.${getErrorCode(error)}`),
        }),
    },
  });

  if (!user?.login || !user.role) return null;

  return (
    <Dropdown>
      <DropdownTrigger
        aria-label={t("layout.userMenu", { login: user.login })}
        className="flex items-center gap-2 border-transparent bg-transparent p-1 pr-2 hover:bg-border aria-expanded:bg-border"
      >
        <Avatar size="sm" className="size-8 text-xs">
          <AvatarImage src={user.avatarUrl ?? undefined} alt="" />
          <AvatarFallback>
            {user.login.slice(0, 2).toUpperCase()}
          </AvatarFallback>
        </Avatar>
        <Text as="span" size="sm" weight="medium" className="hidden sm:block">
          {user.login}
        </Text>
        <ChevronDown className="size-4 text-text-secondary" />
      </DropdownTrigger>

      <DropdownMenu position="bottom-end" className="w-56 rounded-md shadow-lg">
        <div className="px-2 py-1">
          <Text size="sm" weight="medium" className="truncate">
            {user.login}
          </Text>
          <Text size="xs" className="text-text-secondary">
            {t(`roles.${user.role}`)}
          </Text>
        </div>
        <Separator />
        <Text size="xs" className="px-2 pt-1 text-text-secondary">
          {t("layout.language")}
        </Text>
        {LANGUAGES.map((code) => (
          <DropdownItem
            key={code}
            variant="radio"
            showIcon={code === i18n.resolvedLanguage}
            icon={<Icon as={Check} size="xs" color="inherit" />}
            active={code === i18n.resolvedLanguage}
            className="rounded-sm text-sm"
            onClick={() => saveLanguage(code)}
          >
            {languageName(code)}
          </DropdownItem>
        ))}
        <Separator />
        <DropdownItem
          className="justify-start rounded-sm text-sm"
          disabled={isPending}
          onClick={() => logout()}
        >
          <Icon as={LogOut} size="xs" color="inherit" />
          {t("auth.logout")}
        </DropdownItem>
      </DropdownMenu>
    </Dropdown>
  );
}
