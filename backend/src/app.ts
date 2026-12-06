
import express from "express";
import cors from "cors";
import { authRouter } from "./auth.js";
import { walletRouter } from "./wallet.js";
import { callsRouter } from "./calls.js";

export const app = express();

app.use(cors());
app.use(express.json());

app.get("/health", (_req, res) => {
  res.json({
    status: "ok",
    service: "Pulse Backend"
  });
});

app.use("/auth", authRouter);
app.use("/wallet", walletRouter);
app.use("/calls", callsRouter);
