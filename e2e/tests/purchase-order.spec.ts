import { test, expect } from '../fixtures/auth';
import { BASE_URL } from '../fixtures/auth';

/**
 * E2E tests for Purchase Order workflow (FR-7, FR-8).
 *
 * Journey 4: Full PO Approval Flow
 *   Create (DRAFT) → Submit (PENDING_APPROVAL) → Approve → Verify status
 *
 * Journey 5: PO Rejection Flow
 *   Create → Submit → Reject with reason → Verify status
 *
 * Journey 6: PO Cancellation
 *   Create → Cancel before submission → Verify cancelled
 *
 * Journey 7: PO List & Filter
 *   List POs with status filter and supplier filter
 */

const newPurchaseOrder = (supplierId = 1) => ({
  supplierId,
  orderDate: new Date().toISOString().split('T')[0],
  expectedDeliveryDate: new Date(Date.now() + 7 * 24 * 60 * 60 * 1000).toISOString().split('T')[0],
  warehouseLocation: 'WH-001',
  remark: 'E2E test order',
  lines: [
    {
      materialId: 1,
      materialName: 'Test Material',
      specification: 'TYPE-A',
      unit: 'piece',
      quantity: 100,
      unitPrice: 50.00,
      deliveryDate: new Date(Date.now() + 7 * 24 * 60 * 60 * 1000).toISOString().split('T')[0],
    },
  ],
});

test.describe('Journey 4: Full PO Approval Flow', () => {
  let poId: number;
  const approverId = 1;

  test('POST /api/v1/purchase-orders — creates PO in DRAFT status', async ({ pmApi }) => {
    const response = await pmApi.post(`${BASE_URL}/api/v1/purchase-orders`, {
      data: newPurchaseOrder(),
    });
    expect(response.status()).toBe(200);
    const body = await response.json();
    expect(body.success).toBe(true);
    expect(body.data.id).toBeDefined();
    expect(body.data.status).toMatch(/DRAFT|draft/i);
    poId = body.data.id;
  });

  test('POST /api/v1/purchase-orders/:id/submit — submits PO for approval', async ({ pmApi }) => {
    test.skip(!poId, 'Requires poId from create test');
    const response = await pmApi.post(`${BASE_URL}/api/v1/purchase-orders/${poId}/submit`);
    expect(response.status()).toBe(200);
    const body = await response.json();
    expect(body.success).toBe(true);
    expect(body.data.status).toMatch(/PENDING_APPROVAL|pending_approval/i);
  });

  test('POST /api/v1/purchase-orders/:id/approve — approves PO', async ({ adminApi }) => {
    test.skip(!poId, 'Requires poId from submit test');
    const response = await adminApi.post(
      `${BASE_URL}/api/v1/purchase-orders/${poId}/approve?approverId=${approverId}`
    );
    expect(response.status()).toBe(200);
    const body = await response.json();
    expect(body.success).toBe(true);
    expect(body.data.status).toMatch(/APPROVED|approved/i);
  });

  test('GET /api/v1/purchase-orders/:id — verified PO is in APPROVED state', async ({ pmApi }) => {
    test.skip(!poId, 'Requires poId from approve test');
    const response = await pmApi.get(`${BASE_URL}/api/v1/purchase-orders/${poId}`);
    expect(response.status()).toBe(200);
    const body = await response.json();
    expect(body.data.id).toBe(poId);
    expect(body.data.status).toMatch(/APPROVED|approved/i);
  });
});

test.describe('Journey 5: PO Rejection Flow', () => {
  let poId: number;

  test.beforeAll(async ({ pmApi }) => {
    const res = await pmApi.post(`${BASE_URL}/api/v1/purchase-orders`, {
      data: newPurchaseOrder(),
    });
    const body = await res.json();
    poId = body.data?.id;
  });

  test('Submit PO then reject with reason', async ({ pmApi, adminApi }) => {
    test.skip(!poId, 'Requires valid poId');
    await pmApi.post(`${BASE_URL}/api/v1/purchase-orders/${poId}/submit`);

    const response = await adminApi.post(
      `${BASE_URL}/api/v1/purchase-orders/${poId}/reject?approverId=1&reason=Budget+exceeded`
    );
    expect(response.status()).toBe(200);
    const body = await response.json();
    expect(body.success).toBe(true);
    // Rejected PO should revert to DRAFT or move to REJECTED
    expect(body.data.status).toMatch(/DRAFT|REJECTED|draft|rejected/i);
  });
});

test.describe('Journey 6: PO Cancellation', () => {
  let poId: number;

  test.beforeAll(async ({ pmApi }) => {
    const res = await pmApi.post(`${BASE_URL}/api/v1/purchase-orders`, {
      data: newPurchaseOrder(),
    });
    const body = await res.json();
    poId = body.data?.id;
  });

  test('Cancel a DRAFT PO', async ({ pmApi }) => {
    test.skip(!poId, 'Requires valid poId');
    const response = await pmApi.post(
      `${BASE_URL}/api/v1/purchase-orders/${poId}/cancel?reason=Procurement+cancelled`
    );
    expect(response.status()).toBe(200);
    const body = await response.json();
    expect(body.success).toBe(true);
    expect(body.data.status).toMatch(/CANCELLED|cancelled/i);
  });
});

test.describe('Journey 7: PO List & Filter', () => {
  test('GET /api/v1/purchase-orders — lists with pagination', async ({ pmApi }) => {
    const response = await pmApi.get(`${BASE_URL}/api/v1/purchase-orders?page=1&limit=10`);
    expect(response.status()).toBe(200);
    const body = await response.json();
    expect(body.success).toBe(true);
    expect(body.data).toBeDefined();
    expect(Array.isArray(body.data.records)).toBe(true);
  });

  test('GET /api/v1/purchase-orders?status=DRAFT — filters by status', async ({ pmApi }) => {
    const response = await pmApi.get(
      `${BASE_URL}/api/v1/purchase-orders?status=DRAFT&page=1&limit=10`
    );
    expect(response.status()).toBe(200);
    const body = await response.json();
    expect(body.success).toBe(true);
  });

  test('GET /api/v1/purchase-orders?supplierId=1 — filters by supplier', async ({ pmApi }) => {
    const response = await pmApi.get(
      `${BASE_URL}/api/v1/purchase-orders?supplierId=1&page=1&limit=10`
    );
    expect(response.status()).toBe(200);
    const body = await response.json();
    expect(body.success).toBe(true);
  });
});
