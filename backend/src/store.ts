
export interface User {
  id: string;
  phone: string;
  balance: number;
}

export interface Listener {
  id: string;
  name: string;
}

export interface OTP {
  code: string;
  expiresAt: number;
}

export interface Call {
  id: string;
  requestId?: string;
  userId: string;
  listenerId: string;
  startedAt: number;
  endedAt: number | null;
  chargedMinutes: number;
  status: "connected" | "ended";
  endReason: "user_ended" | "insufficient_balance" | null;
}

export const users = new Map<string, User>();

export const listeners = new Map<string, Listener>();

export const otps = new Map<string, OTP>();

export const sessions = new Map<string, string>();

export const calls = new Map<string, Call>();

// Seed caller
users.set("caller-1", {
  id: "caller-1",
  phone: "+910000000001",
  balance: 0
});

// Seed listener
listeners.set("listener-1", {
  id: "listener-1",
  name: "Asha"
});
