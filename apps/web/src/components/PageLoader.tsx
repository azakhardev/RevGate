import { ScreenLoader } from "@artemdev04/design-system";

export function PageLoader({ label }: { label: string }) {
  return (
    <div
      role="status"
      aria-label={label}
      className="flex min-h-screen items-center justify-center"
    >
      <ScreenLoader barHeight={120} />
    </div>
  );
}
