import { useEffect, useState } from "react";
import { Button, Text } from "@artemdev04/design-system";
import { keepPreviousData } from "@tanstack/react-query";
import { useTranslation } from "react-i18next";
import { useUsers } from "@/api/generated";
import { UsersState, type UsersParams } from "@/api/model";
import { ErrorAlert } from "@/components/ErrorAlert";
import { ListSkeleton } from "@/components/ListSkeleton";
import { OptionSelect } from "@/components/OptionSelect";
import { PageHeader } from "@/components/PageHeader";
import { PageNavigation } from "@/components/PageNavigation";
import { SearchInput } from "@/components/SearchInput";
import { useDebouncedValue } from "@/hooks/useDebouncedValue";
import { UserTable, type UserOrder } from "@/pages/admin/UserTable";
import { getErrorCode } from "@/utils/apiError";

export function UsersPage() {
  const { t } = useTranslation();
  const [search, setSearch] = useState("");
  const [state, setState] = useState<UsersState>();
  const [order, setOrder] = useState<UserOrder>({
    sort: "LOGIN",
    direction: "ASC",
  });
  const [page, setPage] = useState(0);
  const debouncedSearch = useDebouncedValue(search.trim());

  return (
    <div className="flex flex-col gap-6">
      <PageHeader
        title={t("users.title")}
        description={t("users.description")}
      />
      <div className="flex flex-col gap-4">
        <div className="flex flex-wrap items-center gap-3">
          <SearchInput
            label={t("users.search")}
            value={search}
            onChange={(value) => {
              setSearch(value);
              setPage(0);
            }}
          />
          <OptionSelect<UsersState | "">
            className="h-10"
            label={t("users.status")}
            value={state ?? ""}
            onChange={(value) => {
              setState(value || undefined);
              setPage(0);
            }}
            options={[
              { value: "", label: t("users.allStatuses") },
              ...Object.values(UsersState).map((value) => ({
                value,
                label: t(`users.states.${value}`),
              })),
            ]}
          />
        </div>
        <Users
          params={{ search: debouncedSearch, state, page, ...order }}
          onOrderChange={(newOrder) => {
            setOrder(newOrder);
            setPage(0);
          }}
          onPageChange={setPage}
        />
      </div>
    </div>
  );
}

function Users({
  params,
  onOrderChange,
  onPageChange,
}: {
  params: UsersParams & UserOrder & { page: number };
  onOrderChange: (order: UserOrder) => void;
  onPageChange: (page: number) => void;
}) {
  const { t } = useTranslation();
  const { data, error, isPending, isPlaceholderData, refetch } = useUsers(
    params,
    {
      // Keeps the current rows visible while the next page or search loads
      query: { placeholderData: keepPreviousData },
    },
  );

  // The last page disappears when its only user no longer matches the filter
  const lastPage = Math.max((data?.totalPages ?? 1) - 1, 0);
  const isBeyondLastPage = !isPlaceholderData && params.page > lastPage;
  useEffect(() => {
    if (isBeyondLastPage) onPageChange(lastPage);
  }, [isBeyondLastPage, lastPage, onPageChange]);

  if (isPending) return <ListSkeleton label={t("users.loading")} />;

  if (error) {
    return (
      <div className="flex flex-col items-start gap-4">
        <ErrorAlert code={getErrorCode(error)} />
        <Button variant="outline" onClick={() => refetch()}>
          {t("common.tryAgain")}
        </Button>
      </div>
    );
  }

  const { items = [], totalPages = 0, totalEntries = 0 } = data;

  return (
    <>
      <Text size="sm" className="text-text-secondary" aria-live="polite">
        {t("users.count", { count: totalEntries })}
      </Text>
      {items.length > 0 && (
        <UserTable users={items} order={params} onOrderChange={onOrderChange} />
      )}
      <PageNavigation
        page={params.page}
        totalPages={totalPages}
        onPageChange={onPageChange}
      />
    </>
  );
}
