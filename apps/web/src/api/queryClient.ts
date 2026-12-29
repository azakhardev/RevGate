import { QueryCache, QueryClient } from "@tanstack/react-query";
import { getCurrentUserQueryKey } from "@/api/generated";
import { getErrorCode } from "@/utils/apiError";

const currentUserKey = getCurrentUserQueryKey();

export const queryClient = new QueryClient({
  queryCache: new QueryCache({
    // The session ended while using the app: reloading the user lets RequireAuth redirect to login
    onError: (error, query) => {
      const code = getErrorCode(error);
      if (
        (code === "UNAUTHENTICATED" || code === "ACCOUNT_DISABLED") &&
        query.queryKey[0] !== currentUserKey[0]
      ) {
        queryClient.invalidateQueries({ queryKey: currentUserKey });
      }
    },
  }),
  defaultOptions: {
    queries: {
      // Only repeat failures without a clear answer from core, such as a lost connection
      retry: (count, error) => getErrorCode(error) === "UNKNOWN" && count < 1,
    },
  },
});
