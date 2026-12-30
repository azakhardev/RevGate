import { useState } from "react";
import {
  Avatar,
  AvatarFallback,
  AvatarImage,
  Badge,
  Switch,
  TableCell,
  TableRow,
  toast,
} from "@artemdev04/design-system";
import { useQueryClient } from "@tanstack/react-query";
import { useTranslation } from "react-i18next";
import {
  getCurrentUserQueryKey,
  getUsersQueryKey,
  useUpdateUserRole,
  useUpdateUserStatus,
} from "@/api/generated";
import { UserResponseRole, type UserResponse } from "@/api/model";
import { OptionSelect } from "@/components/OptionSelect";
import { OwnAccountDialog } from "@/pages/admin/OwnAccountDialog";
import { getErrorCode } from "@/utils/apiError";
import { CELL_CLASS } from "@/utils/table";

type Change = Pick<UserResponse, "role" | "state">;

export function UserRow({
  user: { id = 0, login = "", avatarUrl, role = "USER", state, lastLoginAt },
  isCurrentUser,
}: {
  user: UserResponse;
  isCurrentUser: boolean;
}) {
  const { t, i18n } = useTranslation();
  const queryClient = useQueryClient();
  const [unconfirmed, setUnconfirmed] = useState<Change>();
  const mutation = {
    // Reloading the current user lets the route wrappers redirect admins who removed their own access
    onSuccess: () =>
      queryClient.invalidateQueries({
        queryKey: isCurrentUser ? getCurrentUserQueryKey() : getUsersQueryKey(),
      }),
    onError: (error: unknown) =>
      toast({
        variant: "error",
        title: t("users.changeFailed", { login }),
        description: t(`errors.${getErrorCode(error)}`),
      }),
  };
  const updateRole = useUpdateUserRole({ mutation });
  const updateStatus = useUpdateUserStatus({ mutation });
  const isSaving = updateRole.isPending || updateStatus.isPending;

  function save(change: Change) {
    if (change.role) updateRole.mutate({ id, data: { role: change.role } });
    if (change.state)
      updateStatus.mutate({ id, data: { state: change.state } });
  }

  // Admins cannot undo a change to their own account
  const requestChange = isCurrentUser ? setUnconfirmed : save;

  return (
    <TableRow>
      <TableCell className={CELL_CLASS}>
        <div className="flex items-center gap-3">
          <Avatar size="sm" className="size-8 text-xs">
            <AvatarImage src={avatarUrl ?? undefined} alt="" />
            <AvatarFallback>{login.slice(0, 2).toUpperCase()}</AvatarFallback>
          </Avatar>
          <strong>{login}</strong>
          {isCurrentUser && <Badge variant="outline">{t("users.you")}</Badge>}
        </div>
      </TableCell>
      <TableCell className={CELL_CLASS}>
        <OptionSelect
          className="h-8"
          label={t("users.roleOf", { login })}
          disabled={isSaving}
          value={role}
          onChange={(newRole) => requestChange({ role: newRole })}
          options={Object.values(UserResponseRole).map((value) => ({
            value,
            label: t(`roles.${value}`),
          }))}
        />
      </TableCell>
      <TableCell className={CELL_CLASS}>
        <div className="flex items-center gap-2">
          <Switch
            className="h-6 w-11"
            aria-label={t("users.activeOf", { login })}
            disabled={isSaving}
            checked={state === "ACTIVE"}
            onCheckedChange={(checked) =>
              requestChange({ state: checked ? "ACTIVE" : "DISABLED" })
            }
          />
          {state && t(`users.states.${state}`)}
        </div>
      </TableCell>
      <TableCell className={`${CELL_CLASS} whitespace-nowrap`}>
        {lastLoginAt &&
          new Date(lastLoginAt).toLocaleString(i18n.resolvedLanguage, {
            dateStyle: "medium",
            timeStyle: "short",
          })}
        {unconfirmed && (
          <OwnAccountDialog
            description={
              unconfirmed.role
                ? t("users.ownAccount.role", {
                    role: t(`roles.${unconfirmed.role}`),
                  })
                : t("users.ownAccount.disable")
            }
            onCancel={() => setUnconfirmed(undefined)}
            onConfirm={() => {
              setUnconfirmed(undefined);
              save(unconfirmed);
            }}
          />
        )}
      </TableCell>
    </TableRow>
  );
}
