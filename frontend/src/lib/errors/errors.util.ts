import {AxiosError} from "axios";

const DEFAULT_ERROR_MESSAGE = "Something went wrong.";

export function getErrorMessage(error: unknown): string {
  if (!error) {
    return "";
  }

  if (error instanceof AxiosError) {
    return error.response?.data?.message || DEFAULT_ERROR_MESSAGE;
  }

  if (error instanceof Error) {
    return error.message;
  }

  return DEFAULT_ERROR_MESSAGE;
}