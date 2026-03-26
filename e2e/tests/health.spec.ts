import { test, expect } from '@playwright/test';
import { BASE_URL } from '../fixtures/auth';

/**
 * Journey: Server Health Check
 * Verifies the SRM application is running and reachable before other tests.
 */
test.describe('Health Check', () => {
  test('GET /actuator/health returns UP', async ({ request }) => {
    const response = await request.get(`${BASE_URL}/actuator/health`);
    // Spring Boot actuator health endpoint is permitted without auth
    expect(response.status()).toBe(200);
    const body = await response.json();
    expect(body.status).toBe('UP');
  });
});
