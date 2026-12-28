import axios, { type AxiosRequestConfig } from "axios";
import { API_URL } from "@/utils/config";

export const apiClient = axios.create({
  baseURL: API_URL,
  withCredentials: true, // Sends the HttpOnly session cookie
  withXSRFToken: true, // Copies the XSRF-TOKEN cookie to the X-XSRF-TOKEN header
});

// Orval Mutator
export const customInstance = <T>(
  url: string,
  options?: AxiosRequestConfig,
): Promise<T> => {
  const source = axios.CancelToken.source();
  const promise = apiClient({
    url,
    ...options,
    cancelToken: source.token,
  }).then(({ data }) => data);

  // @ts-expect-error -- Orval používá .cancel() pro zrušení requestu v React Query
  promise.cancel = () => {
    source.cancel("Query was cancelled");
  };

  return promise;
};

export type ErrorType<Error> = import("axios").AxiosError<Error>;
export type BodyType<BodyData> = BodyData;
