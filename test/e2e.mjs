// Works the Petclinic with the add-on in a browser. node e2e.mjs <folder for pictures> <file with the calls>
import fs from "node:fs";
import { chromium } from "playwright-core";

const [, , pictures, sent] = process.argv;
const base = "http://localhost:8080/petclinic";
const ok = (what, isTrue, more = "") => {
  if (!isTrue) throw new Error(`Not true: ${what} ${more}`);
  console.log(`  ok: ${what}`);
};
const calls = () => fs.readFileSync(sent, "utf8").trim().split("\n").filter(Boolean).map((line) => JSON.parse(line)).filter((call) => call.method === "POST");
const browser = await chromium.launch({ channel: "chrome" });
let page;
const pets = async (user) => {
  page = await (await browser.newContext({ viewport: { width: 1280, height: 900 } })).newPage();
  page.setDefaultTimeout(60000);
  await page.goto(`${base}/login`, { timeout: 180000 });
  await page.locator("input[name=username]").waitFor({ timeout: 180000 });
  await page.screenshot({ path: `${pictures}/login.png` });
  await page.locator("input[name=username]").fill(user);
  await page.locator("input[name=password]").fill(user);
  await page.locator("input[name=password]").press("Enter");
  await page.waitForURL((url) => !url.pathname.endsWith("/login"));
  await page.goto(`${base}/pets`);
  await page.getByText("Bella", { exact: true }).first().waitFor();
  await page.addStyleTag({ content: "vaadin-dev-tools, copilot-main { display: none !important }" });
};
try {
  await pets("admin");
  const button = page.getByRole("button", { name: "Ask Automatio" });
  ok("without a row the button rests", await button.isDisabled());
  await page.getByText("Bella", { exact: true }).first().click();
  await button.click();
  const about = page.getByLabel("Sent along with the question");
  await about.waitFor();
  const text = await about.inputValue();
  fs.writeFileSync(`${pictures}/record.txt`, text);
  ok("the record is there as text, with the type", text.includes("Bella") && text.includes("Beagle"), text);
  ok("no ids and no system attributes", !/[0-9a-f]{8}-[0-9a-f]{4}|version|created/i.test(text), text);
  await about.fill(text.split("\n").filter((line) => !line.startsWith("Owner")).join("\n"));
  await page.getByLabel("Your question").fill("Which inherited diseases should a vet look for in this breed?");
  await page.waitForTimeout(1000);
  await page.screenshot({ path: `${pictures}/dialog.png` });
  await page.getByRole("button", { name: "Ask", exact: true }).click();
  await page.locator("vaadin-markdown a").first().waitFor();
  await page.waitForTimeout(1000);
  await page.screenshot({ path: `${pictures}/answer.png` });
  ok("the links of the answer are there", (await page.locator("vaadin-markdown a[href^=https]").count()) > 1);
  const { goal } = calls()[0].body;
  fs.writeFileSync(`${pictures}/goal.txt`, goal);
  ok("it was asked once, with the record", calls().length === 1 && goal.includes("Beagle") && goal.includes("inherited diseases"), goal);
  ok("what the person took out was not sent", text.includes("Owner") && !goal.includes("Owner"), goal);

  await pets("joy");
  await page.getByText("Bella", { exact: true }).first().click();
  ok("a role without the permission does not see the button", (await page.getByRole("button", { name: "Ask Automatio" }).count()) === 0);
  console.log("PASS");
} catch (error) {
  await page.screenshot({ path: `${pictures}/failed.png` });
  fs.writeFileSync(`${pictures}/failed.html`, await page.content());
  throw error;
} finally {
  await browser.close();
}
