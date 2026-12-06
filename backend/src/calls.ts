
import { Router } from "express";
import { randomUUID } from "node:crypto";
import {
  users,
  listeners,
  calls
} from "./store.js";
import type { Call } from "./store.js";
import { requireAuth } from "./auth.js";
import {
  settleBilling,
  getCallResponse,
  RATE_PER_MINUTE
} from "./billing.js";

export const callsRouter = Router();

callsRouter.use(requireAuth);

// Start a call
callsRouter.post("/", (req, res) => {
  const user = users.get(res.locals.userId)!;
  const { listener_id, request_id } = req.body;

  if (
    request_id !== undefined &&
    (typeof request_id !== "string" ||
      request_id.length === 0 ||
      request_id.length > 100)
  ) {
    return res.status(400).json({
      error: "Invalid request ID"
    });
  }

  if (request_id) {
    const previousCall = [...calls.values()].find(
      (call) =>
        call.userId === user.id &&
        call.requestId === request_id
    );

    if (previousCall) {
      settleBilling(previousCall, user);

      return res.json(
        getCallResponse(previousCall, user)
      );
    }
  }

  const listener = listeners.get(listener_id);

  if (!listener) {
    return res.status(404).json({
      error: "Listener not found"
    });
  }

  // Prevent duplicate active calls
  const existingCall = [...calls.values()].find(
    (call) =>
      call.userId === user.id &&
      call.status === "connected"
  );

  if (existingCall) {
    settleBilling(existingCall, user);

    return res.json(
      getCallResponse(existingCall, user)
    );
  }

  // Check wallet balance
  if (user.balance < RATE_PER_MINUTE) {
    return res.status(400).json({
      error: "Insufficient wallet balance"
    });
  }

  const now = Date.now();

  const call: Call = {
    id: randomUUID(),
    requestId: request_id,
    userId: user.id,
    listenerId: listener.id,
    startedAt: now,
    endedAt: null,
    chargedMinutes: 0,
    status: "connected",
    endReason: null
  };

  calls.set(call.id, call);

  // Charge the first minute immediately
  settleBilling(call, user, now);

  res.status(201).json(
    getCallResponse(call, user, now)
  );
});

// Heartbeat
callsRouter.post("/:id/heartbeat", (req, res) => {
  const user = users.get(res.locals.userId)!;
  const call = calls.get(req.params.id);

  if (!call || call.userId !== user.id) {
    return res.status(404).json({
      error: "Call not found"
    });
  }

  const now = Date.now();

  settleBilling(call, user, now);

  res.json(
    getCallResponse(call, user, now)
  );
});

// End call
callsRouter.post("/:id/end", (req, res) => {
  const user = users.get(res.locals.userId)!;
  const call = calls.get(req.params.id);

  if (!call || call.userId !== user.id) {
    return res.status(404).json({
      error: "Call not found"
    });
  }

  const now = Date.now();

  if (call.status === "connected") {
    settleBilling(call, user, now);

    if (call.status === "connected") {
      call.status = "ended";
      call.endedAt = now;
      call.endReason = "user_ended";
    }
  }

  res.json(
    getCallResponse(call, user, now)
  );
});
