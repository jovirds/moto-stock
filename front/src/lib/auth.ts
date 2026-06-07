import type { AppRole } from "@/types/auth";
import { getToken as getStoredToken } from "./auth-storage";

type JwtPayload = {
  sub?: string;
  role?: AppRole | string;
  authorities?: string[];
  exp?: number;
};

export function getToken() {
  return getStoredToken();
}

export function decodeTokenPayload(): JwtPayload | null {
  const token = getToken();

  if (!token) {
    return null;
  }

  try {
    const payload = token.split(".")[1];

    if (!payload) {
      return null;
    }

    return JSON.parse(atob(toBase64(payload)));
  } catch {
    return null;
  }
}

export function isAuthenticated() {
  const token = getToken();
  const payload = decodeTokenPayload();

  if (!token || !payload) {
    return false;
  }

  if (!payload.exp) {
    return true;
  }

  return payload.exp * 1000 > Date.now();
}

export function getAuthenticatedRole(): AppRole | null {
  const payload = decodeTokenPayload();

  if (!payload) {
    return null;
  }

  if (payload.role) {
    return normalizeRole(payload.role);
  }

  if (payload.authorities && payload.authorities.length > 0) {
    return normalizeRole(payload.authorities[0]);
  }

  return null;
}

export function hasAnyRole(allowedRoles: AppRole[]) {
  const role = getAuthenticatedRole();

  if (!role) {
    return false;
  }

  return allowedRoles.includes(role);
}

function normalizeRole(role: string): AppRole | null {
  const normalizedRole = role.replace("ROLE_", "") as AppRole;

  if (["ADMIN", "MANAGER", "EMPLOYEE"].includes(normalizedRole)) {
    return normalizedRole;
  }

  return null;
}

function toBase64(value: string) {
  const normalized = value.replace(/-/g, "+").replace(/_/g, "/");
  const padding = normalized.length % 4;

  if (!padding) {
    return normalized;
  }

  return normalized + "=".repeat(4 - padding);
}
