import { useCurrentUser } from "@/api/generated";

/** The logged-in user. Core rejects the request when there is no valid session. */
export function useSession() {
  return useCurrentUser({ query: { retryOnMount: false } });
}
