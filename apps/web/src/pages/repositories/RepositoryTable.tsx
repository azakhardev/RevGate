import { useRef, useState } from "react";
import {
  Badge,
  Icon,
  IconButton,
  Input,
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
  Text,
} from "@artemdev04/design-system";
import { Search, X } from "lucide-react";
import { useTranslation } from "react-i18next";
import type { GitHubRepositoryResponse } from "@/api/model";
import en from "@/i18n/locales/en.json";

type Visibility = keyof typeof en.repositories.visibilities;

const CELL_CLASS = "px-4 py-3"; // Roomier than the design system default

export function RepositoryTable({
  repositories,
}: {
  repositories: GitHubRepositoryResponse[];
}) {
  const { t } = useTranslation();
  const [search, setSearch] = useState("");
  const inputRef = useRef<HTMLInputElement>(null);
  const query = search.trim().toLowerCase();
  const matching = repositories.filter(({ owner, name }) =>
    `${owner}/${name}`.toLowerCase().includes(query),
  );

  return (
    <div className="flex flex-col gap-4">
      <div className="max-w-sm">
        <Input
          ref={inputRef}
          className="h-10 text-sm"
          icon={<Icon as={Search} size="xs" />}
          suffix={
            search && (
              <IconButton
                size="xs"
                aria-label={t("repositories.clearSearch")}
                onClick={() => {
                  setSearch("");
                  inputRef.current?.focus();
                }}
              >
                <Icon as={X} size="xs" />
              </IconButton>
            )
          }
          aria-label={t("repositories.search")}
          placeholder={t("repositories.search")}
          value={search}
          onChange={(event) => setSearch(event.target.value)}
        />
      </div>
      {matching.length === 0 ? (
        <Text className="text-text-secondary">{t("repositories.noMatch")}</Text>
      ) : (
        <div className="overflow-x-auto">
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
        </div>
      )}
    </div>
  );
}
