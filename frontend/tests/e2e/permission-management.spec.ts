import { test, expect } from '@playwright/test';
test('protected permission route redirects without session', async ({ page }) => {
  await page.goto('/permission/menus');
  await expect(page).toHaveURL(/\/login$/);
});
