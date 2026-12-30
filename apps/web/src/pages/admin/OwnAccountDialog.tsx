import {
  Button,
  Dialog,
  DialogBody,
  DialogButtons,
  DialogContent,
  DialogHeader,
  Text,
} from "@artemdev04/design-system";
import { useTranslation } from "react-i18next";

/** Asks super admins to confirm a change that removes their own access. */
export function OwnAccountDialog({
  description,
  onCancel,
  onConfirm,
}: {
  description: string;
  onCancel: () => void;
  onConfirm: () => void;
}) {
  const { t } = useTranslation();

  return (
    <Dialog open onOpenChange={onCancel}>
      <DialogContent
        aria-label={t("users.ownAccount.title")}
        className="max-w-md whitespace-normal md:h-fit md:w-full"
      >
        <DialogHeader title={t("users.ownAccount.title")} />
        <DialogBody>
          <Text size="sm">{description}</Text>
        </DialogBody>
        <DialogButtons className="mt-6">
          <Button variant="outline" autoFocus onClick={onCancel}>
            {t("common.cancel")}
          </Button>
          <Button variant="destructive" onClick={onConfirm}>
            {t("common.confirm")}
          </Button>
        </DialogButtons>
      </DialogContent>
    </Dialog>
  );
}
