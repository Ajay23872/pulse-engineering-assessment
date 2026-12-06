
import { app } from "./app.js";

const PORT = 3000;

app.listen(PORT, "0.0.0.0", () => {
  console.log(`Pulse backend running on port ${PORT}`);
  console.log(`http://localhost:${PORT}`);
});
