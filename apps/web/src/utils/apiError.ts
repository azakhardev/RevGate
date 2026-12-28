import { isAxiosError } from "axios";
import en from "@/i18n/locales/en.json";

/** Codes from ErrorCode.java in core that have a translation, plus UNKNOWN. */
export type ErrorCode = keyof typeof en.errors;

export function toErrorCode(value: unknown): ErrorCode {
  return typeof value === "string" && Object.hasOwn(en.errors, value)
    ? (value as ErrorCode)
    : "UNKNOWN";
}

export function getErrorCode(error: unknown): ErrorCode {
  return toErrorCode(
    isAxiosError(error) ? error.response?.data?.code : undefined,
  );
}
