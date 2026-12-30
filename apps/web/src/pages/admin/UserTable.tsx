import type { ReactNode } from "react";
import {
  Icon,
  Table,
  TableBody,
  TableHead,
  TableHeader,
} from "@artemdev04/design-system";
import { ArrowDown, ArrowUp, ArrowUpDown } from "lucide-react";
import { useTranslation } from "react-i18next";
import type { UserResponse, UsersDirection, UsersSort } from "@/api/model";
import { useSession } from "@/hooks/useSession";
import { UserRow } from "@/pages/admin/UserRow";
import { CELL_CLASS } from "@/utils/table";

export type UserOrder = { sort: UsersSort; direction: UsersDirection };

export function UserTable({
  users,
  order,
  onOrderChange,
}: {
  users: UserResponse[];
  order: UserOrder;
  onOrderChange: (order: UserOrder) => void;
}) {
  const { t } = useTranslation();
  const { data: currentUser } = useSession();
  const sortProps = { order, onOrderChange };

  return (
    <Table className="min-w-2xl text-sm">
      <TableHeader>
        <tr>
          <SortableHead sort="LOGIN" {...sortProps}>
            {t("users.login")}
          </SortableHead>
          <SortableHead sort="ROLE" {...sortProps}>
            {t("users.role")}
          </SortableHead>
          <TableHead className={CELL_CLASS}>{t("users.status")}</TableHead>
          <SortableHead sort="LAST_LOGIN" {...sortProps}>
            {t("users.lastLogin")}
          </SortableHead>
        </tr>
      </TableHeader>
      <TableBody>
        {users.map((user) => (
          <UserRow
            key={user.id}
            user={user}
            isCurrentUser={user.id === currentUser?.id}
          />
        ))}
      </TableBody>
    </Table>
  );
}

function SortableHead({
  sort,
  order,
  onOrderChange,
  children,
}: {
  sort: UsersSort;
  order: UserOrder;
  onOrderChange: (order: UserOrder) => void;
  children: ReactNode;
}) {
  const active = order.sort === sort;
  const ascending = order.direction === "ASC";

  return (
    <TableHead
      className={CELL_CLASS}
      aria-sort={active ? (ascending ? "ascending" : "descending") : undefined}
    >
      <button
        type="button"
        className="inline-flex items-center gap-1 font-bold hover:text-primary"
        onClick={() =>
          onOrderChange({
            sort,
            direction: active && ascending ? "DESC" : "ASC",
          })
        }
      >
        {children}
        <Icon
          as={active ? (ascending ? ArrowUp : ArrowDown) : ArrowUpDown}
          size="xs"
          color="inherit"
          className={active ? "" : "opacity-40"}
        />
      </button>
    </TableHead>
  );
}
