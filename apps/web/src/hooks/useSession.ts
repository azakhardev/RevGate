import { useCurrentUser } from "@/api/generated";
import { getErrorCode } from "@/utils/apiError";

/** The logged-in user. Core rejects the request when there is no valid session. */
export function useSession() {
  return useCurrentUser({
    query: {
      // Only repeat failures without a clear answer from core, such as a lost connection
      retry: (count, error) => getErrorCode(error) === "UNKNOWN" && count < 1,
      retryOnMount: false,
    },
  });
}
