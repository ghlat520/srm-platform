import { test, expect } from '../fixtures/auth';
import { BASE_URL } from '../fixtures/auth';

/**
 * E2E tests for Goods Receiving and Quality Inspection (FR-9, FR-10, FR-11).
 *
 * Journey 8: Goods Receiving Against Approved PO
 *   Receive goods → Verify receiving record → List receivings by PO
 *
 * Journey 9: Quality Inspection
 *   Receive goods → Submit inspection (PASS) → Verify inspection record
 *
 * Journey 10: Over-Receiving Guard
 *   Attempt to receive more than PO line quantity → Must be rejected
 *
 * Journey 11: Inspection FAIL with Disposition
 *   Receive goods → Submit inspection (FAIL) → Verify disposition action recorded
 */

test.describe('Journey 8: Goods Receiving Against Approved PO', () => {
  // NOTE: These tests require a pre-existing approved PO in the database.
  // In CI, a test data seed should create an APPROVED PO with id=1.
  const approvedPoId = parseInt(process.env.TEST_PO_ID || '1');

  test('POST /api/v1/goods-receiving — creates receiving record', async ({ whApi }) => {
    const payload = {
      purchaseOrderId: approvedPoId,
      receiveDate: new Date().toISOString().split('T')[0],
      warehouseLocation: 'WH-001',
      batchNumber: `BATCH-${Date.now()}`,
      lines: [
        {
          poLineId: 1,
          materialId: 1,
          receivedQuantity: 50,
          unitPrice: 50.00,
        },
      ],
      receivedBy: 1,
      remark: 'E2E partial receive',
    };
    const response = await whApi.post(`${BASE_URL}/api/v1/goods-receiving`, {
      data: payload,
    });
    expect(response.status()).toBe(200);
    const body = await response.json();
    expect(body.success).toBe(true);
    expect(body.data.id).toBeDefined();
    expect(body.data.purchaseOrderId).toBe(approvedPoId);
  });

  test('GET /api/v1/goods-receiving/by-po/:id — lists receivings for PO', async ({ whApi }) => {
    const response = await whApi.get(
      `${BASE_URL}/api/v1/goods-receiving/by-po/${approvedPoId}`
    );
    expect(response.status()).toBe(200);
    const body = await response.json();
    expect(body.success).toBe(true);
    expect(Array.isArray(body.data)).toBe(true);
  });
});

test.describe('Journey 9: Quality Inspection (PASS)', () => {
  let receivingId: number;
  const approvedPoId = parseInt(process.env.TEST_PO_ID || '1');

  test.beforeAll(async ({ whApi }) => {
    const res = await whApi.post(`${BASE_URL}/api/v1/goods-receiving`, {
      data: {
        purchaseOrderId: approvedPoId,
        receiveDate: new Date().toISOString().split('T')[0],
        warehouseLocation: 'WH-002',
        batchNumber: `BATCH-QI-${Date.now()}`,
        lines: [{ poLineId: 1, materialId: 1, receivedQuantity: 10, unitPrice: 50.0 }],
        receivedBy: 1,
      },
    });
    const body = await res.json();
    receivingId = body.data?.id;
  });

  test('POST /api/v1/quality-inspections — submits PASS inspection', async ({ qiApi }) => {
    test.skip(!receivingId, 'Requires receiving record');
    const response = await qiApi.post(`${BASE_URL}/api/v1/quality-inspections`, {
      data: {
        goodsReceivingId: receivingId,
        inspectionDate: new Date().toISOString().split('T')[0],
        inspectorId: 1,
        result: 'PASS',
        sampledQuantity: 5,
        defectQuantity: 0,
        remark: 'All items meet spec',
      },
    });
    expect(response.status()).toBe(200);
    const body = await response.json();
    expect(body.success).toBe(true);
    expect(body.data.result).toMatch(/PASS|pass/i);
  });
});

test.describe('Journey 10: Over-Receiving Guard', () => {
  const approvedPoId = parseInt(process.env.TEST_PO_ID || '1');

  test('Receiving quantity > PO line quantity is rejected', async ({ whApi }) => {
    const response = await whApi.post(`${BASE_URL}/api/v1/goods-receiving`, {
      data: {
        purchaseOrderId: approvedPoId,
        receiveDate: new Date().toISOString().split('T')[0],
        warehouseLocation: 'WH-001',
        batchNumber: `OVER-${Date.now()}`,
        lines: [
          {
            poLineId: 1,
            materialId: 1,
            // Attempt to receive 9999 — far exceeds PO line quantity
            receivedQuantity: 9999,
            unitPrice: 50.0,
          },
        ],
        receivedBy: 1,
        remark: 'Over-receive test',
      },
    });
    // Must return 4xx — over-receiving is a business rule violation
    expect(response.status()).toBeGreaterThanOrEqual(400);
    expect(response.status()).toBeLessThan(500);
    const body = await response.json();
    expect(body.success).toBe(false);
  });
});

test.describe('Journey 11: Quality Inspection (FAIL + Disposition)', () => {
  let receivingId: number;
  const approvedPoId = parseInt(process.env.TEST_PO_ID || '1');

  test.beforeAll(async ({ whApi }) => {
    const res = await whApi.post(`${BASE_URL}/api/v1/goods-receiving`, {
      data: {
        purchaseOrderId: approvedPoId,
        receiveDate: new Date().toISOString().split('T')[0],
        warehouseLocation: 'WH-003',
        batchNumber: `BATCH-FAIL-${Date.now()}`,
        lines: [{ poLineId: 1, materialId: 1, receivedQuantity: 5, unitPrice: 50.0 }],
        receivedBy: 1,
      },
    });
    const body = await res.json();
    receivingId = body.data?.id;
  });

  test('POST /api/v1/quality-inspections — records FAIL with RETURN_TO_SUPPLIER', async ({
    qiApi,
  }) => {
    test.skip(!receivingId, 'Requires receiving record');
    const response = await qiApi.post(`${BASE_URL}/api/v1/quality-inspections`, {
      data: {
        goodsReceivingId: receivingId,
        inspectionDate: new Date().toISOString().split('T')[0],
        inspectorId: 1,
        result: 'FAIL',
        sampledQuantity: 5,
        defectQuantity: 3,
        defectCategory: 'MAJOR',
        dispositionAction: 'RETURN_TO_SUPPLIER',
        remark: 'Dimensional tolerance out of spec',
      },
    });
    expect(response.status()).toBe(200);
    const body = await response.json();
    expect(body.success).toBe(true);
    expect(body.data.result).toMatch(/FAIL|fail/i);
    expect(body.data.dispositionAction).toMatch(/RETURN_TO_SUPPLIER|return_to_supplier/i);
  });
});
