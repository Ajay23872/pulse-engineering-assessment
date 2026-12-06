
import { beforeEach, afterEach, describe, it, expect, vi } from "vitest";
import request from "supertest";
import { app } from "../src/app.js";
import {
  users,
  calls,
  sessions,
  otps
} from "../src/store.js";

const TOKEN = "test-token";
const START_TIME = 1000000;

const headers = {
  Authorization: `Bearer ${TOKEN}`
};

function startCall() {
  return request(app)
    .post("/calls")
    .set(headers)
    .send({ listener_id: "listener-1" });
}

describe("Pulse call billing", () => {

  beforeEach(() => {
    calls.clear();
    sessions.clear();
    otps.clear();

    users.get("caller-1")!.balance = 5;
    sessions.set(TOKEN, "caller-1");

    vi.spyOn(Date, "now")
      .mockReturnValue(START_TIME);
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  it("charges only once for two heartbeats in the same minute", async () => {
    const call = await startCall();

    expect(call.status).toBe(201);
    expect(call.body.balance).toBe(4);

    vi.spyOn(Date, "now")
      .mockReturnValue(START_TIME + 15000);

    const first = await request(app)
      .post(`/calls/${call.body.id}/heartbeat`)
      .set(headers);

    vi.spyOn(Date, "now")
      .mockReturnValue(START_TIME + 30000);

    const second = await request(app)
      .post(`/calls/${call.body.id}/heartbeat`)
      .set(headers);

    expect(first.body.totalCharged).toBe(1);
    expect(second.body.totalCharged).toBe(1);
    expect(second.body.balance).toBe(4);
  });

  it("auto-ends at zero balance without extra debit", async () => {
    users.get("caller-1")!.balance = 2;

    const call = await startCall();

    expect(call.body.balance).toBe(1);

    vi.spyOn(Date, "now")
      .mockReturnValue(START_TIME + 75000);

    const heartbeat = await request(app)
      .post(`/calls/${call.body.id}/heartbeat`)
      .set(headers);

    expect(heartbeat.body.status).toBe("ended");
    expect(heartbeat.body.balance).toBe(0);
    expect(heartbeat.body.totalCharged).toBe(2);
    expect(heartbeat.body.endReason)
      .toBe("insufficient_balance");

    vi.spyOn(Date, "now")
      .mockReturnValue(START_TIME + 90000);

    const repeated = await request(app)
      .post(`/calls/${call.body.id}/heartbeat`)
      .set(headers);

    expect(repeated.body.balance).toBe(0);
    expect(repeated.body.totalCharged).toBe(2);
  });

  it("charges two rupees for a 61-second call", async () => {
    const call = await startCall();

    vi.spyOn(Date, "now")
      .mockReturnValue(START_TIME + 61000);

    const ended = await request(app)
      .post(`/calls/${call.body.id}/end`)
      .set(headers);

    expect(ended.body.elapsedSeconds).toBe(61);
    expect(ended.body.totalCharged).toBe(2);
    expect(ended.body.balance).toBe(3);
    expect(ended.body.status).toBe("ended");
  });

  it("prevents duplicate active calls and charges", async () => {
    const first = await startCall();
    const second = await startCall();

    expect(first.body.id).toBe(second.body.id);
    expect(second.body.balance).toBe(4);
    expect(calls.size).toBe(1);
  });

  it("rejects calls when wallet balance is zero", async () => {
    users.get("caller-1")!.balance = 0;

    const call = await startCall();

    expect(call.status).toBe(400);
    expect(calls.size).toBe(0);
    expect(users.get("caller-1")!.balance).toBe(0);
  });

  it("does not charge again after a call has ended", async () => {
    const call = await startCall();

    const first = await request(app)
      .post(`/calls/${call.body.id}/end`)
      .set(headers);

    vi.spyOn(Date, "now")
      .mockReturnValue(START_TIME + 120000);

    const second = await request(app)
      .post(`/calls/${call.body.id}/end`)
      .set(headers);

    expect(first.body.totalCharged).toBe(1);
    expect(second.body.totalCharged).toBe(1);
    expect(second.body.balance).toBe(4);
  });

  it("rejects unauthorized wallet access", async () => {
    const response = await request(app)
      .get("/wallet");

    expect(response.status).toBe(401);
  });

  it("charges only one rupee at exactly 60 seconds", async () => {
    const call = await startCall();

    vi.spyOn(Date, "now")
      .mockReturnValue(START_TIME + 60000);

    const response = await request(app)
      .post(`/calls/${call.body.id}/end`)
      .set(headers);

    expect(response.body.elapsedSeconds).toBe(60);
    expect(response.body.totalCharged).toBe(1);
    expect(response.body.balance).toBe(4);
  });

  it("does not overdraw on a delayed heartbeat", async () => {
    users.get("caller-1")!.balance = 2;

    const call = await startCall();

    vi.spyOn(Date, "now")
      .mockReturnValue(START_TIME + 300000);

    const response = await request(app)
      .post(`/calls/${call.body.id}/heartbeat`)
      .set(headers);

    expect(response.body.status).toBe("ended");
    expect(response.body.balance).toBe(0);
    expect(response.body.totalCharged).toBe(2);
  });

  it("does not create another call when a request is retried", async () => {
    users.get("caller-1")!.balance = 1;

    const body = {
      listener_id: "listener-1",
      request_id: "unique-start-request"
    };

    const first = await request(app)
      .post("/calls")
      .set(headers)
      .send(body);

    expect(first.body.status).toBe("ended");
    expect(first.body.balance).toBe(0);

    const second = await request(app)
      .post("/calls")
      .set(headers)
      .send(body);

    expect(second.status).toBe(200);
    expect(second.body.id).toBe(first.body.id);
    expect(second.body.totalCharged).toBe(1);
    expect(second.body.balance).toBe(0);
    expect(calls.size).toBe(1);
  });
});
