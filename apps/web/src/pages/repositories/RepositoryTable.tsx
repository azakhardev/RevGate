import { useState } from "react";
import {
  Badge,
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
  Text,
} from "@artemdev04/design-system";
import { useTranslation } from "react-i18next";
import type { GitHubRepositoryResponse } from "@/api/model";
import { SearchInput } from "@/components/SearchInput";
import en from "@/i18n/locales/en.json";
import { CELL_CLASS } from "@/utils/table";

type Visibility = keyof typeof en.repositories.visibilities;

export function RepositoryTable({
  repositories,
}: {
  repositories: GitHubRepositoryResponse[];
}) {
  const { t } = useTranslation();
  const [search, setSearch] = useState("");
  const query = search.trim().toLowerCase();
  const matching = repositories.filter(({ owner, name }) =>
    `${owner}/${name}`.toLowerCase().includes(query),
  );

  return (
    <div className="flex flex-col gap-4">
      <SearchInput
        label={t("repositories.search")}
        value={search}
        onChange={setSearch}
      />
      {matching.length === 0 ? (
        <Text className="text-text-secondary">{t("repositories.noMatch")}</Text>
      ) : (
        <Table className="text-sm">
          <TableHeader>
            <TableHead className={CELL_CLASS}>
              {t("repositories.name")}
            </TableHead>
            <TableHead className={CELL_CLASS}>
              {t("repositories.visibility")}
            </TableHead>
            <TableHead className={CELL_CLASS}>
              {t("repositories.defaultBranch")}
            </TableHead>
          </TableHeader>
          <TableBody>
            {matching.map((repository) => (
              <TableRow key={repository.id}>
                <TableCell className={CELL_CLASS}>
                  <a
                    href={repository.url}
                    target="_blank"
                    rel="noreferrer"
                    className="hover:underline"
                  >
                    <span className="text-text-secondary">
                      {repository.owner}/
                    </span>
                    <strong>{repository.name}</strong>
                  </a>
                </TableCell>
                <TableCell className={CELL_CLASS}>
                  <Badge variant="outline">
                    {t(
                      `repositories.visibilities.${repository.visibility as Visibility}`,
                    )}
                  </Badge>
                </TableCell>
                <TableCell className={CELL_CLASS}>
                  {repository.defaultBranch}
                </TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      )}
    </div>
  );
}
