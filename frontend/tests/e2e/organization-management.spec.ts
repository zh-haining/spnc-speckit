import { test, expect } from '@playwright/test';
test('protected organization route redirects without session', async ({ page }) => {
  await page.goto('/organization/departments');
  await expect(page).toHaveURL(/\/login$/);
});
