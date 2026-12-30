import axios, { type AxiosRequestConfig } from "axios";
import { API_URL } from "@/utils/config";

export const apiClient = axios.create({
  baseURL: API_URL,
  withCredentials: true, // Sends the HttpOnly session cookie
  withXSRFToken: true, // Copies the XSRF-TOKEN cookie to the X-XSRF-TOKEN header
});

/** Used by the generated API functions, which pass the request and an abort signal in `config`. */
export const customInstance = <T>(
  config: AxiosRequestConfig,
  options?: AxiosRequestConfig,
): Promise<T> =>
  apiClient<T>({ ...config, ...options }).then(({ data }) => data);

export type ErrorType<Error> = import("axios").AxiosError<Error>;
export type BodyType<BodyData> = BodyData;
