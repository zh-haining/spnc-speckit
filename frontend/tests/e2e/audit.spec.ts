import { test, expect } from '@playwright/test';
test('audit route is protected', async ({ page }) => {
  await page.goto('/audit-logs');
  await expect(page).toHaveURL(/\/login$/);
});
