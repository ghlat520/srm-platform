import { test, expect } from '../fixtures/auth';
import { BASE_URL } from '../fixtures/auth';

/**
 * E2E tests for Supplier management (FR-1, FR-4, FR-5).
 *
 * Journey 1: Supplier CRUD
 *   Create → Read → Update → List (search) → Soft Delete
 *
 * Journey 2: Supplier Lifecycle State Machine
 *   prospective → under_review → approved → active → suspended → deactivated
 *
 * Journey 3: Invalid State Transition Guard
 *   Attempt transition from prospective directly to active (must fail with 400/422)
 */

const newSupplier = () => ({
  companyName: `E2E Supplier ${Date.now()}`,
  creditCode: `E2E${Date.now()}`,
  contactName: 'Test Contact',
  contactPhone: '13800138000',
  contactEmail: 'test@e2e.com',
  businessCategory: 'electronics',
  address: '123 Test Street, Shanghai',
  bankName: 'Test Bank',
  bankAccount: '6222001234567890',
  status: 'prospective',
  registrationSource: 'internal',
});

test.describe('Journey 1: Supplier CRUD', () => {
  let supplierId: number;

  test('POST /api/v1/suppliers — creates a new supplier', async ({ adminApi }) => {
    const payload = newSupplier();
    const response = await adminApi.post(`${BASE_URL}/api/v1/suppliers`, {
      data: payload,
    });
    expect(response.status()).toBe(200);
    const body = await response.json();
    expect(body.success).toBe(true);
    expect(body.data).toBeDefined();
    expect(body.data.id).toBeDefined();
    expect(body.data.companyName).toBe(payload.companyName);
    expect(body.data.status).toBe('prospective');
    supplierId = body.data.id;
  });

  test('GET /api/v1/suppliers/:id — fetches supplier by id', async ({ adminApi }) => {
    test.skip(!supplierId, 'Requires supplierId from create test');
    const response = await adminApi.get(`${BASE_URL}/api/v1/suppliers/${supplierId}`);
    expect(response.status()).toBe(200);
    const body = await response.json();
    expect(body.success).toBe(true);
    expect(body.data.id).toBe(supplierId);
  });

  test('PUT /api/v1/suppliers/:id — updates supplier contact info', async ({ adminApi }) => {
    test.skip(!supplierId, 'Requires supplierId from create test');
    const response = await adminApi.put(`${BASE_URL}/api/v1/suppliers/${supplierId}`, {
      data: {
        contactName: 'Updated Contact',
        contactPhone: '13900139000',
        contactEmail: 'updated@e2e.com',
      },
    });
    expect(response.status()).toBe(200);
    const body = await response.json();
    expect(body.success).toBe(true);
    expect(body.data.contactName).toBe('Updated Contact');
  });

  test('GET /api/v1/suppliers — lists suppliers with pagination', async ({ adminApi }) => {
    const response = await adminApi.get(`${BASE_URL}/api/v1/suppliers?page=1&limit=10`);
    expect(response.status()).toBe(200);
    const body = await response.json();
    expect(body.success).toBe(true);
    expect(body.data).toBeDefined();
    expect(Array.isArray(body.data.records)).toBe(true);
    expect(body.data.total).toBeGreaterThanOrEqual(0);
  });

  test('GET /api/v1/suppliers?keyword=E2E — searches suppliers by keyword', async ({ adminApi }) => {
    const response = await adminApi.get(`${BASE_URL}/api/v1/suppliers?keyword=E2E&page=1&limit=20`);
    expect(response.status()).toBe(200);
    const body = await response.json();
    expect(body.success).toBe(true);
  });

  test('DELETE /api/v1/suppliers/:id — soft deletes supplier', async ({ adminApi }) => {
    test.skip(!supplierId, 'Requires supplierId from create test');
    const response = await adminApi.delete(`${BASE_URL}/api/v1/suppliers/${supplierId}`);
    expect(response.status()).toBe(200);
    const body = await response.json();
    expect(body.success).toBe(true);
  });
});

test.describe('Journey 2: Supplier Lifecycle State Machine', () => {
  let supplierId: number;

  test.beforeAll(async ({ adminApi }) => {
    const response = await adminApi.post(`${BASE_URL}/api/v1/suppliers`, {
      data: newSupplier(),
    });
    expect(response.status()).toBe(200);
    const body = await response.json();
    supplierId = body.data.id;
  });

  test('Transition: prospective → under_review', async ({ adminApi }) => {
    const response = await adminApi.post(
      `${BASE_URL}/api/v1/suppliers/${supplierId}/status?targetStatus=under_review`
    );
    expect(response.status()).toBe(200);
    const body = await response.json();
    expect(body.data.status).toBe('under_review');
  });

  test('Transition: under_review → approved', async ({ adminApi }) => {
    const response = await adminApi.post(
      `${BASE_URL}/api/v1/suppliers/${supplierId}/status?targetStatus=approved&reason=Passed+review`
    );
    expect(response.status()).toBe(200);
    const body = await response.json();
    expect(body.data.status).toBe('approved');
  });

  test('Transition: approved → active', async ({ adminApi }) => {
    const response = await adminApi.post(
      `${BASE_URL}/api/v1/suppliers/${supplierId}/status?targetStatus=active`
    );
    expect(response.status()).toBe(200);
    const body = await response.json();
    expect(body.data.status).toBe('active');
  });

  test('Transition: active → suspended', async ({ adminApi }) => {
    const response = await adminApi.post(
      `${BASE_URL}/api/v1/suppliers/${supplierId}/status?targetStatus=suspended&reason=Quality+issue`
    );
    expect(response.status()).toBe(200);
    const body = await response.json();
    expect(body.data.status).toBe('suspended');
  });

  test('Transition: suspended → deactivated', async ({ adminApi }) => {
    const response = await adminApi.post(
      `${BASE_URL}/api/v1/suppliers/${supplierId}/status?targetStatus=deactivated&reason=Business+exit`
    );
    expect(response.status()).toBe(200);
    const body = await response.json();
    expect(body.data.status).toBe('deactivated');
  });
});

test.describe('Journey 3: Invalid State Transition Guard', () => {
  let supplierId: number;

  test.beforeAll(async ({ adminApi }) => {
    const response = await adminApi.post(`${BASE_URL}/api/v1/suppliers`, {
      data: newSupplier(),
    });
    const body = await response.json();
    supplierId = body.data.id;
  });

  test('prospective → active is rejected (invalid transition)', async ({ adminApi }) => {
    const response = await adminApi.post(
      `${BASE_URL}/api/v1/suppliers/${supplierId}/status?targetStatus=active`
    );
    // Must return 4xx — invalid FSM transition
    expect(response.status()).toBeGreaterThanOrEqual(400);
    expect(response.status()).toBeLessThan(500);
  });

  test('deactivated → active is rejected (terminal state)', async ({ adminApi }) => {
    // First drive to deactivated
    await adminApi.post(
      `${BASE_URL}/api/v1/suppliers/${supplierId}/status?targetStatus=under_review`
    );
    await adminApi.post(
      `${BASE_URL}/api/v1/suppliers/${supplierId}/status?targetStatus=approved`
    );
    await adminApi.post(
      `${BASE_URL}/api/v1/suppliers/${supplierId}/status?targetStatus=active`
    );
    await adminApi.post(
      `${BASE_URL}/api/v1/suppliers/${supplierId}/status?targetStatus=deactivated`
    );

    const response = await adminApi.post(
      `${BASE_URL}/api/v1/suppliers/${supplierId}/status?targetStatus=active`
    );
    expect(response.status()).toBeGreaterThanOrEqual(400);
    expect(response.status()).toBeLessThan(500);
  });
});
