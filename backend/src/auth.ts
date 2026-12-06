
import { Router } from "express";
import type { Request, Response, NextFunction } from "express";
import { randomInt, randomUUID } from "node:crypto";
import { users, otps, sessions } from "./store.js";

export const authRouter = Router();

// Request OTP
authRouter.post("/otp/request", (req, res) => {
  const { phone } = req.body;

  const user = [...users.values()].find(
    (u) => u.phone === phone
  );

  if (!user) {
    return res.status(404).json({
      error: "User not found"
    });
  }

  const code = randomInt(100000, 1000000).toString();

  otps.set(phone, {
    code,
    expiresAt: Date.now() + 120000
  });

  if (process.env.NODE_ENV !== "production") {
  console.log(`Mock OTP for ${phone}: ${code}`);
}

  res.json({
    message: "OTP generated successfully",
    expiresIn: 120,
    ...(process.env.NODE_ENV !== "production"
      ? { devCode: code }
      : {})
  });
});

// Verify OTP
authRouter.post("/otp/verify", (req, res) => {
  const { phone, code } = req.body;

  const otp = otps.get(phone);

  if (!otp || otp.expiresAt <= Date.now()) {
    return res.status(400).json({
      error: "OTP expired or unavailable"
    });
  }

  if (otp.code !== code) {
    return res.status(400).json({
      error: "Invalid OTP"
    });
  }

  const user = [...users.values()].find(
    (u) => u.phone === phone
  );

  if (!user) {
    return res.status(404).json({
      error: "User not found"
    });
  }

  const token = randomUUID();

  sessions.set(token, user.id);
  otps.delete(phone);

  res.json({
    message: "Login successful",
    token,
    userId: user.id,
    balance: user.balance
  });
});

// Authentication middleware
export function requireAuth(
  req: Request,
  res: Response,
  next: NextFunction
) {
  const header = req.headers.authorization;

  if (!header || !header.startsWith("Bearer ")) {
    res.status(401).json({
      error: "Authentication required"
    });
    return;
  }

  const token = header.slice(7);
  const userId = sessions.get(token);

  if (!userId || !users.has(userId)) {
    res.status(401).json({
      error: "Invalid token"
    });
    return;
  }

  res.locals.userId = userId;
  next();
}
