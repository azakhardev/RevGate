import { Text } from "@artemdev04/design-system";
import { useVersion } from "@/api/generated";

export function AppVersion() {
  const { data } = useVersion();

  // The React Query devtools button covers the corner in development

  return (
    <Text
      size="xs"
      className={`rounded-sm px-2 text-text-secondary pointer-events-none text-nowrap`}
    >
      web v{__APP_VERSION__}
      {data?.version ? ` · core v${data.version}` : " · core unreachable"}
    </Text>
  );
}
