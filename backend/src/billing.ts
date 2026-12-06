
import type { Call, User } from "./store.js";

export const RATE_PER_MINUTE = 1;

export function settleBilling(
  call: Call,
  user: User,
  now: number = Date.now()
) {
  // Never charge an ended call
  if (call.status === "ended") {
    return;
  }

  const elapsedMs = Math.max(
    0,
    now - call.startedAt
  );

  // Charge for every started minute
  const requiredMinutes = Math.max(
    1,
    Math.ceil(elapsedMs / 60000)
  );

  // Charge only previously unpaid minutes
  const unpaidMinutes = Math.max(
    0,
    requiredMinutes - call.chargedMinutes
  );

  const affordableMinutes = Math.floor(
    user.balance / RATE_PER_MINUTE
  );

  const minutesToCharge = Math.min(
    unpaidMinutes,
    affordableMinutes
  );

  user.balance -= minutesToCharge * RATE_PER_MINUTE;
  call.chargedMinutes += minutesToCharge;

  // Automatically end when balance reaches zero
  if (user.balance === 0) {
    call.status = "ended";
    call.endedAt = now;
    call.endReason = "insufficient_balance";
  }
}

export function getCallResponse(
  call: Call,
  user: User,
  now: number = Date.now()
) {
  const endTime = call.endedAt ?? now;

  return {
    id: call.id,
    listenerId: call.listenerId,
    listenerName: "Asha",
    status: call.status,
    elapsedSeconds: Math.max(
      0,
      Math.floor((endTime - call.startedAt) / 1000)
    ),
    chargedMinutes: call.chargedMinutes,
    totalCharged: call.chargedMinutes * RATE_PER_MINUTE,
    balance: user.balance,
    endReason: call.endReason
  };
}
