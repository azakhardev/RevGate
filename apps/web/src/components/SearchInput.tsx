import { useRef } from "react";
import { Icon, IconButton, Input } from "@artemdev04/design-system";
import { Search, X } from "lucide-react";
import { useTranslation } from "react-i18next";

export function SearchInput({
  label,
  value,
  onChange,
}: {
  label: string;
  value: string;
  onChange: (value: string) => void;
}) {
  const { t } = useTranslation();
  const inputRef = useRef<HTMLInputElement>(null);

  return (
    <div className="w-full max-w-sm">
      <Input
        ref={inputRef}
        className="h-10 text-sm"
        icon={<Icon as={Search} size="xs" />}
        suffix={
          value && (
            <IconButton
              size="xs"
              aria-label={t("common.clearSearch")}
              onClick={() => {
                onChange("");
                inputRef.current?.focus();
              }}
            >
              <Icon as={X} size="xs" />
            </IconButton>
          )
        }
        aria-label={label}
        placeholder={label}
        value={value}
        onChange={(event) => onChange(event.target.value)}
      />
    </div>
  );
}
