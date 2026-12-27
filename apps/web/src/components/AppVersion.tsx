import { Text } from "@artemdev04/design-system";
import { useVersion } from "@/api/generated";

export function AppVersion() {
  const { data } = useVersion();

  return (
    <Text
      size="sm"
      className="fixed bottom-2 right-3 text-text-secondary pointer-events-none"
    >
      web v{__APP_VERSION__}
      {data?.version ? ` · core v${data.version}` : " · core unreachable"}
    </Text>
  );
}
