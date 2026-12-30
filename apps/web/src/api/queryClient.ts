import { MutationCache, QueryCache, QueryClient } from "@tanstack/react-query";
import { getCurrentUserQueryKey } from "@/api/generated";
import { getErrorCode } from "@/utils/apiError";

const currentUserKey = getCurrentUserQueryKey();

// The session ended or the role changed while using the app: reloading the user lets the route
// wrappers (RequireAuth, RequireSuperAdmin) redirect
function reloadRejectedUser(error: unknown) {
  const code = getErrorCode(error);
  if (
    code === "UNAUTHENTICATED" ||
    code === "ACCOUNT_DISABLED" ||
    code === "ACCESS_DENIED"
  ) {
    queryClient.invalidateQueries({ queryKey: currentUserKey });
  }
}

export const queryClient = new QueryClient({
  queryCache: new QueryCache({
    onError: (error, query) => {
      if (query.queryKey[0] !== currentUserKey[0]) reloadRejectedUser(error);
    },
  }),
  mutationCache: new MutationCache({ onError: reloadRejectedUser }),
  defaultOptions: {
    queries: {
      // Only repeat failures without a clear answer from core, such as a lost connection
      retry: (count, error) => getErrorCode(error) === "UNKNOWN" && count < 1,
    },
  },
});
