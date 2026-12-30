import {
  Icon,
  Pagination,
  PaginationContent,
  PaginationItem,
  PaginationNavButton,
  Text,
} from "@artemdev04/design-system";
import { ChevronLeft, ChevronRight } from "lucide-react";
import { useTranslation } from "react-i18next";

/** Switches between pages of a PageResponse; `page` starts at 0, as in core. */
export function PageNavigation({
  page,
  totalPages,
  onPageChange,
}: {
  page: number;
  totalPages: number;
  onPageChange: (page: number) => void;
}) {
  const { t } = useTranslation();

  if (totalPages <= 1) return null;

  return (
    <Pagination aria-label={t("pagination.label")}>
      <PaginationContent>
        <PaginationItem>
          <PaginationNavButton
            disabled={page === 0}
            onClick={() => onPageChange(page - 1)}
          >
            <Icon as={ChevronLeft} size="xs" color="inherit" />
            {t("pagination.previous")}
          </PaginationNavButton>
        </PaginationItem>
        <PaginationItem>
          <Text as="span" size="sm" className="px-2 text-text-secondary">
            {t("pagination.position", { page: page + 1, totalPages })}
          </Text>
        </PaginationItem>
        <PaginationItem>
          <PaginationNavButton
            disabled={page >= totalPages - 1}
            onClick={() => onPageChange(page + 1)}
          >
            {t("pagination.next")}
            <Icon as={ChevronRight} size="xs" color="inherit" />
          </PaginationNavButton>
        </PaginationItem>
      </PaginationContent>
    </Pagination>
  );
}
