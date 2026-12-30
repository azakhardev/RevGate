import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
} from "@artemdev04/design-system";

/** Design system Select for choosing one of a few options. */
export function OptionSelect<T extends string>({
  label,
  options,
  value,
  onChange,
  disabled,
  className = "",
}: {
  label: string;
  options: { value: T; label: string }[];
  value: T;
  onChange: (value: T) => void;
  disabled?: boolean;
  className?: string;
}) {
  const selectedLabel = options.find((o) => o.value === value)?.label;

  return (
    <Select
      className="w-fit"
      value={value}
      onSelect={(selected) => {
        if (selected !== value) onChange(selected as T);
      }}
    >
      <SelectTrigger
        aria-label={`${label}: ${selectedLabel}`}
        disabled={disabled}
        className={`px-3 py-0 text-sm text-text disabled:cursor-not-allowed disabled:opacity-50 [&_svg]:size-4 ${className}`}
      >
        {selectedLabel}
      </SelectTrigger>
      <SelectContent aria-label={label} className="p-1 text-sm">
        {options.map((option) => (
          <SelectItem
            key={option.value}
            value={option.value}
            className="rounded-sm px-2 py-1.5"
          >
            {option.label}
          </SelectItem>
        ))}
      </SelectContent>
    </Select>
  );
}
