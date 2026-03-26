import { test as base, APIRequestContext, request } from '@playwright/test';

/**
 * Auth credentials for test users.
 * The SRM platform uses stateless JWT (or HTTP Basic in dev mode).
 * Provide credentials via env vars or use defaults for local H2 dev server.
 */
export const TEST_USERS = {
  admin: {
    username: process.env.TEST_ADMIN_USER || 'admin',
    password: process.env.TEST_ADMIN_PASS || 'admin123',
  },
  procurementManager: {
    username: process.env.TEST_PM_USER || 'pm_user',
    password: process.env.TEST_PM_PASS || 'pm123',
  },
  warehouseOperator: {
    username: process.env.TEST_WH_USER || 'wh_user',
    password: process.env.TEST_WH_PASS || 'wh123',
  },
  qualityInspector: {
    username: process.env.TEST_QI_USER || 'qi_user',
    password: process.env.TEST_QI_PASS || 'qi123',
  },
};

export const BASE_URL = process.env.BASE_URL || 'http://localhost:8080';

/**
 * Build Basic auth header value.
 */
export function basicAuthHeader(username: string, password: string): string {
  return 'Basic ' + Buffer.from(`${username}:${password}`).toString('base64');
}

/**
 * Extended test fixture with authenticated API context.
 */
type AuthFixtures = {
  adminApi: APIRequestContext;
  pmApi: APIRequestContext;
  whApi: APIRequestContext;
  qiApi: APIRequestContext;
};

export const test = base.extend<AuthFixtures>({
  adminApi: async ({}, use) => {
    const ctx = await request.newContext({
      baseURL: BASE_URL,
      extraHTTPHeaders: {
        Authorization: basicAuthHeader(TEST_USERS.admin.username, TEST_USERS.admin.password),
        'Content-Type': 'application/json',
        Accept: 'application/json',
      },
    });
    await use(ctx);
    await ctx.dispose();
  },

  pmApi: async ({}, use) => {
    const ctx = await request.newContext({
      baseURL: BASE_URL,
      extraHTTPHeaders: {
        Authorization: basicAuthHeader(
          TEST_USERS.procurementManager.username,
          TEST_USERS.procurementManager.password
        ),
        'Content-Type': 'application/json',
        Accept: 'application/json',
      },
    });
    await use(ctx);
    await ctx.dispose();
  },

  whApi: async ({}, use) => {
    const ctx = await request.newContext({
      baseURL: BASE_URL,
      extraHTTPHeaders: {
        Authorization: basicAuthHeader(
          TEST_USERS.warehouseOperator.username,
          TEST_USERS.warehouseOperator.password
        ),
        'Content-Type': 'application/json',
        Accept: 'application/json',
      },
    });
    await use(ctx);
    await ctx.dispose();
  },

  qiApi: async ({}, use) => {
    const ctx = await request.newContext({
      baseURL: BASE_URL,
      extraHTTPHeaders: {
        Authorization: basicAuthHeader(
          TEST_USERS.qualityInspector.username,
          TEST_USERS.qualityInspector.password
        ),
        'Content-Type': 'application/json',
        Accept: 'application/json',
      },
    });
    await use(ctx);
    await ctx.dispose();
  },
});

export { expect } from '@playwright/test';
