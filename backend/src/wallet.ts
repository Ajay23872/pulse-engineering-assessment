
import { Router } from "express";
import { users } from "./store.js";
import { requireAuth } from "./auth.js";

export const walletRouter = Router();

walletRouter.use(requireAuth);

// Get wallet balance
walletRouter.get("/", (_req, res) => {
  const user = users.get(res.locals.userId)!;

  res.json({
    balance: user.balance,
    currency: "INR"
  });
});

// Mock wallet top-up
walletRouter.post("/topups", (req, res) => {
  const { amount } = req.body;

  if (
    typeof amount !== "number" ||
    !Number.isSafeInteger(amount) ||
    amount <= 0 ||
    amount > 10000
  ) {
    return res.status(400).json({
      error: "Invalid top-up amount"
    });
  }

  const user = users.get(res.locals.userId)!;

  if (!Number.isSafeInteger(user.balance + amount)) {
    return res.status(400).json({
      error: "Wallet limit exceeded"
    });
  }

  user.balance += amount;

  res.json({
    message: "Top-up successful",
    amount,
    balance: user.balance,
    currency: "INR"
  });
});
