import { test, expect } from '@playwright/test';
test('login page renders account and password fields', async ({ page }) => {
  await page.goto('/login');
  await expect(page.getByText('登录管理系统')).toBeVisible();
  await expect(page.getByLabel('账号')).toBeVisible();
  await expect(page.getByLabel('公司')).toBeVisible();
  await expect(page.getByLabel('密码')).toBeVisible();
  await expect(page.getByRole('button', { name: '登录' })).toBeVisible();
});
