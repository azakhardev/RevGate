import { Alert, AlertMessage, AlertTitle } from "@artemdev04/design-system";
import { useTranslation } from "react-i18next";
import type { ErrorCode } from "@/utils/apiError";

export function ErrorAlert({
  code,
  title,
}: {
  code?: ErrorCode;
  title?: string;
}) {
  const { t } = useTranslation();

  return (
    <Alert role="alert" variant="error" className="max-w-md">
      {title && <AlertTitle>{title}</AlertTitle>}
      {code && <AlertMessage>{t(`errors.${code}`)}</AlertMessage>}
    </Alert>
  );
}
