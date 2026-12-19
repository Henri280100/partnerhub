import axios from 'axios';

/** Local Spring Boot API. CORS already allows the Vite origin. */
export const api = axios.create({
  baseURL: 'http://localhost:8080',
});

export type SpringPage<T> = {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
};

export function readError(error: unknown): string {
  if (axios.isAxiosError(error)) {
    const data = error.response?.data;
    if (typeof data === 'string' && data.trim()) {
      return data;
    }
    if (data && typeof data === 'object') {
      const record = data as Record<string, unknown>;
      for (const key of ['message', 'detail']) {
        const value = record[key];
        if (typeof value === 'string' && value.trim()) {
          return value;
        }
      }
    }
    if (error.response) {
      return `Request failed (${error.response.status})`;
    }
    return error.message || 'Cannot reach the API';
  }
  if (error instanceof Error) {
    return error.message;
  }
  return 'Request failed';
}

export function formatTimestamp(value: string | null | undefined): string {
  if (!value) {
    return '—';
  }
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) {
    return value;
  }
  return date.toLocaleString();
}
