-- ============================================================
-- V2: Business tables for Module 2 (Supplier Mgmt),
--     Module 3 (Purchase Orders), Module 4 (Receiving & QC)
-- ============================================================

-- ────────────────────────────────────────────────────────────
-- Module 2: Supplier Management
-- ────────────────────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS sup_qualification (
    id            BIGINT          NOT NULL PRIMARY KEY COMMENT 'Snowflake ID',
    tenant_id     BIGINT          COMMENT 'Tenant isolation',
    supplier_id   BIGINT          NOT NULL COMMENT 'FK → srm_supplier.id',
    qual_type     VARCHAR(64)     NOT NULL COMMENT 'Qualification type code',
    qual_name     VARCHAR(255)    NOT NULL COMMENT 'Qualification display name',
    cert_no       VARCHAR(128)    NOT NULL COMMENT 'Certificate number',
    issue_date    DATE            COMMENT 'Certificate issue date',
    expiry_date   DATE            COMMENT 'Expiry date; NULL = permanent',
    file_path     VARCHAR(512)    COMMENT 'Stored file path or URL',
    status        VARCHAR(32)     NOT NULL DEFAULT 'valid' COMMENT 'valid / expired / revoked',
    created_at    TIMESTAMP       COMMENT 'Creation timestamp',
    updated_at    TIMESTAMP       COMMENT 'Last update timestamp',
    created_by    BIGINT          COMMENT 'Creator user ID',
    updated_by    BIGINT          COMMENT 'Last updater user ID',
    version       INT             NOT NULL DEFAULT 0 COMMENT 'Optimistic lock version',
    deleted       TINYINT         NOT NULL DEFAULT 0 COMMENT 'Soft-delete flag',
    INDEX idx_sup_qual_supplier (supplier_id),
    INDEX idx_sup_qual_expiry (expiry_date, status)
) COMMENT = 'Supplier qualification certificates';

CREATE TABLE IF NOT EXISTS sup_category (
    id              BIGINT          NOT NULL PRIMARY KEY COMMENT 'Snowflake ID',
    tenant_id       BIGINT          COMMENT 'Tenant isolation',
    category_name   VARCHAR(128)    NOT NULL COMMENT 'Category name',
    parent_id       BIGINT          NOT NULL DEFAULT 0 COMMENT '0 = root node',
    sort            INT             NOT NULL DEFAULT 0 COMMENT 'Display sort order',
    description     VARCHAR(512)    COMMENT 'Optional description',
    created_at      TIMESTAMP       COMMENT 'Creation timestamp',
    updated_at      TIMESTAMP       COMMENT 'Last update timestamp',
    created_by      BIGINT          COMMENT 'Creator user ID',
    updated_by      BIGINT          COMMENT 'Last updater user ID',
    version       INT             NOT NULL DEFAULT 0 COMMENT 'Optimistic lock version',
    deleted         TINYINT         NOT NULL DEFAULT 0 COMMENT 'Soft-delete flag',
    INDEX idx_sup_cat_parent (parent_id)
) COMMENT = 'Supplier category tree';

CREATE TABLE IF NOT EXISTS sup_blacklist (
    id              BIGINT          NOT NULL PRIMARY KEY COMMENT 'Snowflake ID',
    tenant_id       BIGINT          COMMENT 'Tenant isolation',
    supplier_id     BIGINT          NOT NULL COMMENT 'FK → srm_supplier.id',
    reason          VARCHAR(1024)   NOT NULL COMMENT 'Blacklist reason',
    blacklist_date  DATE            NOT NULL COMMENT 'Date added to blacklist',
    release_date    DATE            COMMENT 'Date released; NULL = still active',
    operator        VARCHAR(128)    NOT NULL COMMENT 'Operator who performed action',
    status          VARCHAR(32)     NOT NULL DEFAULT 'active' COMMENT 'active / released',
    created_at      TIMESTAMP       COMMENT 'Creation timestamp',
    updated_at      TIMESTAMP       COMMENT 'Last update timestamp',
    created_by      BIGINT          COMMENT 'Creator user ID',
    updated_by      BIGINT          COMMENT 'Last updater user ID',
    version       INT             NOT NULL DEFAULT 0 COMMENT 'Optimistic lock version',
    deleted         TINYINT         NOT NULL DEFAULT 0 COMMENT 'Soft-delete flag',
    INDEX idx_sup_blacklist_supplier (supplier_id, status)
) COMMENT = 'Supplier blacklist records';

-- ────────────────────────────────────────────────────────────
-- Module 3: Purchase Orders
-- ────────────────────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS po_requisition (
    id                      BIGINT          NOT NULL PRIMARY KEY COMMENT 'Snowflake ID',
    tenant_id               BIGINT          COMMENT 'Tenant isolation',
    dept_id                 BIGINT          COMMENT 'Requesting department ID',
    material_id             BIGINT          NOT NULL COMMENT 'FK → srm_material.id',
    quantity                DECIMAL(18,4)   NOT NULL COMMENT 'Requested quantity',
    expected_delivery_date  DATE            COMMENT 'Requested delivery date',
    requester               VARCHAR(128)    COMMENT 'Person who raised the requisition',
    status                  VARCHAR(32)     NOT NULL DEFAULT 'draft'
                                            COMMENT 'draft / submitted / approved / converted / cancelled',
    converted_po_id         BIGINT          COMMENT 'PO ID after conversion; NULL if not converted',
    created_at              TIMESTAMP       COMMENT 'Creation timestamp',
    updated_at              TIMESTAMP       COMMENT 'Last update timestamp',
    created_by              BIGINT          COMMENT 'Creator user ID',
    updated_by              BIGINT          COMMENT 'Last updater user ID',
    version       INT             NOT NULL DEFAULT 0 COMMENT 'Optimistic lock version',
    deleted                 TINYINT         NOT NULL DEFAULT 0 COMMENT 'Soft-delete flag',
    INDEX idx_po_req_dept (dept_id),
    INDEX idx_po_req_status (status)
) COMMENT = 'Purchase requisitions';

CREATE TABLE IF NOT EXISTS po_order_change (
    id              BIGINT          NOT NULL PRIMARY KEY COMMENT 'Snowflake ID',
    tenant_id       BIGINT          COMMENT 'Tenant isolation',
    order_id        BIGINT          NOT NULL COMMENT 'FK → srm_purchase_order.id',
    change_type     VARCHAR(64)     NOT NULL
                    COMMENT 'amount / delivery_date / quantity / status / supplier',
    before_value    TEXT            COMMENT 'Serialized value before the change',
    after_value     TEXT            COMMENT 'Serialized value after the change',
    reason          VARCHAR(512)    COMMENT 'Business reason',
    operator        VARCHAR(128)    COMMENT 'Operator who made the change',
    created_at      TIMESTAMP       COMMENT 'Creation timestamp',
    updated_at      TIMESTAMP       COMMENT 'Last update timestamp',
    created_by      BIGINT          COMMENT 'Creator user ID',
    updated_by      BIGINT          COMMENT 'Last updater user ID',
    version       INT             NOT NULL DEFAULT 0 COMMENT 'Optimistic lock version',
    deleted         TINYINT         NOT NULL DEFAULT 0 COMMENT 'Soft-delete flag',
    INDEX idx_po_change_order (order_id)
) COMMENT = 'Purchase order change audit log';

-- ────────────────────────────────────────────────────────────
-- Module 4: Receiving & Quality Inspection
-- ────────────────────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS rc_asn (
    id              BIGINT          NOT NULL PRIMARY KEY COMMENT 'Snowflake ID',
    tenant_id       BIGINT          COMMENT 'Tenant isolation',
    supplier_id     BIGINT          NOT NULL COMMENT 'FK → srm_supplier.id',
    order_id        BIGINT          NOT NULL COMMENT 'FK → srm_purchase_order.id',
    asn_no          VARCHAR(64)     NOT NULL COMMENT 'Auto-generated ASN number',
    expected_date   DATE            COMMENT 'Expected arrival date',
    status          VARCHAR(32)     NOT NULL DEFAULT 'draft'
                    COMMENT 'draft / submitted / received / cancelled',
    created_at      TIMESTAMP       COMMENT 'Creation timestamp',
    updated_at      TIMESTAMP       COMMENT 'Last update timestamp',
    created_by      BIGINT          COMMENT 'Creator user ID',
    updated_by      BIGINT          COMMENT 'Last updater user ID',
    version       INT             NOT NULL DEFAULT 0 COMMENT 'Optimistic lock version',
    deleted         TINYINT         NOT NULL DEFAULT 0 COMMENT 'Soft-delete flag',
    UNIQUE KEY uk_asn_no (asn_no),
    INDEX idx_rc_asn_supplier (supplier_id),
    INDEX idx_rc_asn_order (order_id)
) COMMENT = 'Advance Ship Notices';

CREATE TABLE IF NOT EXISTS rc_asn_line (
    id              BIGINT          NOT NULL PRIMARY KEY COMMENT 'Snowflake ID',
    tenant_id       BIGINT          COMMENT 'Tenant isolation',
    asn_id          BIGINT          NOT NULL COMMENT 'FK → rc_asn.id',
    order_line_id   BIGINT          COMMENT 'FK → srm_purchase_order_line.id',
    shipped_qty     DECIMAL(18,4)   NOT NULL COMMENT 'Quantity being shipped',
    created_at      TIMESTAMP       COMMENT 'Creation timestamp',
    updated_at      TIMESTAMP       COMMENT 'Last update timestamp',
    created_by      BIGINT          COMMENT 'Creator user ID',
    updated_by      BIGINT          COMMENT 'Last updater user ID',
    version       INT             NOT NULL DEFAULT 0 COMMENT 'Optimistic lock version',
    deleted         TINYINT         NOT NULL DEFAULT 0 COMMENT 'Soft-delete flag',
    INDEX idx_rc_asn_line_asn (asn_id)
) COMMENT = 'ASN line items';

CREATE TABLE IF NOT EXISTS rc_inspection_template (
    id                      BIGINT          NOT NULL PRIMARY KEY COMMENT 'Snowflake ID',
    tenant_id               BIGINT          COMMENT 'Tenant isolation',
    template_name           VARCHAR(255)    NOT NULL COMMENT 'Template name',
    material_category_id    BIGINT          COMMENT 'Material category this template applies to',
    template_version        VARCHAR(32)     NOT NULL DEFAULT '1.0' COMMENT 'Semantic version',
    status                  VARCHAR(32)     NOT NULL DEFAULT 'draft'
                            COMMENT 'draft / active / deprecated',
    created_at              TIMESTAMP       COMMENT 'Creation timestamp',
    updated_at              TIMESTAMP       COMMENT 'Last update timestamp',
    created_by              BIGINT          COMMENT 'Creator user ID',
    updated_by              BIGINT          COMMENT 'Last updater user ID',
    version       INT             NOT NULL DEFAULT 0 COMMENT 'Optimistic lock version',
    deleted                 TINYINT         NOT NULL DEFAULT 0 COMMENT 'Soft-delete flag',
    INDEX idx_rc_tmpl_category (material_category_id, status)
) COMMENT = 'Quality inspection templates';

CREATE TABLE IF NOT EXISTS rc_inspection_item (
    id              BIGINT          NOT NULL PRIMARY KEY COMMENT 'Snowflake ID',
    tenant_id       BIGINT          COMMENT 'Tenant isolation',
    template_id     BIGINT          NOT NULL COMMENT 'FK → rc_inspection_template.id',
    item_name       VARCHAR(255)    NOT NULL COMMENT 'Inspection item name',
    standard_value  VARCHAR(512)    COMMENT 'Nominal standard value description',
    tolerance       VARCHAR(128)    COMMENT 'Allowable tolerance range',
    method          VARCHAR(512)    COMMENT 'Inspection method',
    required        TINYINT(1)      NOT NULL DEFAULT 1 COMMENT '1 = mandatory',
    created_at      TIMESTAMP       COMMENT 'Creation timestamp',
    updated_at      TIMESTAMP       COMMENT 'Last update timestamp',
    created_by      BIGINT          COMMENT 'Creator user ID',
    updated_by      BIGINT          COMMENT 'Last updater user ID',
    version       INT             NOT NULL DEFAULT 0 COMMENT 'Optimistic lock version',
    deleted         TINYINT         NOT NULL DEFAULT 0 COMMENT 'Soft-delete flag',
    INDEX idx_rc_item_template (template_id)
) COMMENT = 'Inspection check items within a template';

CREATE TABLE IF NOT EXISTS rc_return (
    id              BIGINT          NOT NULL PRIMARY KEY COMMENT 'Snowflake ID',
    tenant_id       BIGINT          COMMENT 'Tenant isolation',
    supplier_id     BIGINT          NOT NULL COMMENT 'FK → srm_supplier.id',
    inspection_id   BIGINT          NOT NULL COMMENT 'FK → srm_quality_inspection.id',
    reason          VARCHAR(1024)   NOT NULL COMMENT 'Return reason',
    qty             DECIMAL(18,4)   NOT NULL COMMENT 'Quantity to be returned',
    status          VARCHAR(32)     NOT NULL DEFAULT 'pending'
                    COMMENT 'pending / approved / shipped / completed / rejected',
    created_at      TIMESTAMP       COMMENT 'Creation timestamp',
    updated_at      TIMESTAMP       COMMENT 'Last update timestamp',
    created_by      BIGINT          COMMENT 'Creator user ID',
    updated_by      BIGINT          COMMENT 'Last updater user ID',
    version       INT             NOT NULL DEFAULT 0 COMMENT 'Optimistic lock version',
    deleted         TINYINT         NOT NULL DEFAULT 0 COMMENT 'Soft-delete flag',
    INDEX idx_rc_return_supplier (supplier_id),
    INDEX idx_rc_return_inspection (inspection_id)
) COMMENT = 'Return-to-supplier orders';

-- ────────────────────────────────────────────────────────────
-- Core: Supplier, Material, Purchase Order, Receiving, QC, Audit
-- ────────────────────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS srm_supplier (
    id                      BIGINT          NOT NULL PRIMARY KEY COMMENT 'Snowflake ID',
    tenant_id               BIGINT          COMMENT 'Tenant isolation',
    supplier_code           VARCHAR(64)     NOT NULL DEFAULT '' COMMENT 'Unique supplier code',
    company_name            VARCHAR(255)    NOT NULL COMMENT 'Company full name',
    credit_code             VARCHAR(128)    COMMENT 'Unified Social Credit Code',
    contact_name            VARCHAR(128)    COMMENT 'Primary contact name',
    contact_phone           VARCHAR(32)     COMMENT 'Primary contact phone',
    contact_email           VARCHAR(128)    COMMENT 'Primary contact email',
    business_category       VARCHAR(64)     COMMENT 'Business category code',
    address                 VARCHAR(512)    COMMENT 'Registered address',
    bank_name               VARCHAR(255)    COMMENT 'Bank name',
    bank_account            VARCHAR(64)     COMMENT 'Bank account number',
    status                  VARCHAR(32)     NOT NULL DEFAULT 'draft' COMMENT 'Lifecycle status',
    evaluation_score        INT             COMMENT 'Evaluation score 0-100',
    registration_source     VARCHAR(32)     COMMENT 'internal / portal',
    created_at              TIMESTAMP       COMMENT 'Creation timestamp',
    updated_at              TIMESTAMP       COMMENT 'Last update timestamp',
    created_by              BIGINT          COMMENT 'Creator user ID',
    updated_by              BIGINT          COMMENT 'Last updater user ID',
    version       INT             NOT NULL DEFAULT 0 COMMENT 'Optimistic lock version',
    deleted                 TINYINT         NOT NULL DEFAULT 0 COMMENT 'Soft-delete flag',
    UNIQUE KEY uk_supplier_code (supplier_code),
    INDEX idx_supplier_status (status)
) COMMENT = 'Supplier master data';

CREATE TABLE IF NOT EXISTS srm_material (
    id                      BIGINT          NOT NULL PRIMARY KEY COMMENT 'Snowflake ID',
    tenant_id               BIGINT          COMMENT 'Tenant isolation',
    material_code           VARCHAR(64)     NOT NULL COMMENT 'Unique material code',
    material_name           VARCHAR(255)    NOT NULL COMMENT 'Material name',
    category                VARCHAR(64)     COMMENT 'Material category',
    unit                    VARCHAR(32)     COMMENT 'Unit of measure',
    specifications          VARCHAR(512)    COMMENT 'Technical specifications',
    description             VARCHAR(1024)   COMMENT 'Description',
    created_at              TIMESTAMP       COMMENT 'Creation timestamp',
    updated_at              TIMESTAMP       COMMENT 'Last update timestamp',
    created_by              BIGINT          COMMENT 'Creator user ID',
    updated_by              BIGINT          COMMENT 'Last updater user ID',
    version       INT             NOT NULL DEFAULT 0 COMMENT 'Optimistic lock version',
    deleted                 TINYINT         NOT NULL DEFAULT 0 COMMENT 'Soft-delete flag',
    UNIQUE KEY uk_material_code (material_code),
    INDEX idx_material_category (category)
) COMMENT = 'Material catalog';

CREATE TABLE IF NOT EXISTS srm_purchase_order (
    id                      BIGINT          NOT NULL PRIMARY KEY COMMENT 'Snowflake ID',
    tenant_id               BIGINT          COMMENT 'Tenant isolation',
    po_number               VARCHAR(64)     NOT NULL COMMENT 'Auto-generated PO number',
    supplier_id             BIGINT          NOT NULL COMMENT 'FK srm_supplier.id',
    status                  VARCHAR(32)     NOT NULL DEFAULT 'draft' COMMENT 'Lifecycle status',
    total_amount            DECIMAL(18,2)   NOT NULL COMMENT 'Total order amount',
    approval_level          VARCHAR(32)     COMMENT 'officer / manager / director',
    approver_id             BIGINT          COMMENT 'Approver user ID',
    expected_delivery_date  DATE            COMMENT 'Expected delivery date',
    delivery_warehouse      VARCHAR(128)    COMMENT 'Delivery warehouse location',
    remarks                 VARCHAR(1024)   COMMENT 'Order remarks',
    created_at              TIMESTAMP       COMMENT 'Creation timestamp',
    updated_at              TIMESTAMP       COMMENT 'Last update timestamp',
    created_by              BIGINT          COMMENT 'Creator user ID',
    updated_by              BIGINT          COMMENT 'Last updater user ID',
    version       INT             NOT NULL DEFAULT 0 COMMENT 'Optimistic lock version',
    deleted                 TINYINT         NOT NULL DEFAULT 0 COMMENT 'Soft-delete flag',
    UNIQUE KEY uk_po_number (po_number),
    INDEX idx_po_supplier (supplier_id),
    INDEX idx_po_status (status)
) COMMENT = 'Purchase order header';

CREATE TABLE IF NOT EXISTS srm_purchase_order_line (
    id                      BIGINT          NOT NULL PRIMARY KEY COMMENT 'Snowflake ID',
    tenant_id               BIGINT          COMMENT 'Tenant isolation',
    purchase_order_id       BIGINT          NOT NULL COMMENT 'FK srm_purchase_order.id',
    material_id             BIGINT          NOT NULL COMMENT 'FK srm_material.id',
    quantity                DECIMAL(18,4)   NOT NULL COMMENT 'Ordered quantity',
    unit_price              DECIMAL(18,4)   NOT NULL COMMENT 'Unit price',
    delivery_date           DATE            COMMENT 'Line delivery date',
    warehouse_location      VARCHAR(128)    COMMENT 'Warehouse location',
    received_quantity       DECIMAL(18,4)   COMMENT 'Quantity received so far',
    line_status             VARCHAR(32)     COMMENT 'Line-level status',
    created_at              TIMESTAMP       COMMENT 'Creation timestamp',
    updated_at              TIMESTAMP       COMMENT 'Last update timestamp',
    created_by              BIGINT          COMMENT 'Creator user ID',
    updated_by              BIGINT          COMMENT 'Last updater user ID',
    version       INT             NOT NULL DEFAULT 0 COMMENT 'Optimistic lock version',
    deleted                 TINYINT         NOT NULL DEFAULT 0 COMMENT 'Soft-delete flag',
    INDEX idx_pol_order (purchase_order_id),
    INDEX idx_pol_material (material_id)
) COMMENT = 'Purchase order line items';

CREATE TABLE IF NOT EXISTS srm_goods_receiving (
    id                      BIGINT          NOT NULL PRIMARY KEY COMMENT 'Snowflake ID',
    tenant_id               BIGINT          COMMENT 'Tenant isolation',
    purchase_order_id       BIGINT          NOT NULL COMMENT 'FK srm_purchase_order.id',
    purchase_order_line_id  BIGINT          NOT NULL COMMENT 'FK srm_purchase_order_line.id',
    material_id             BIGINT          NOT NULL COMMENT 'FK srm_material.id',
    received_quantity       DECIMAL(18,4)   NOT NULL COMMENT 'Quantity received',
    receiving_date          DATE            NOT NULL COMMENT 'Receiving date',
    warehouse_location      VARCHAR(128)    COMMENT 'Warehouse location',
    batch_number            VARCHAR(128)    COMMENT 'Batch number',
    lot_number              VARCHAR(128)    COMMENT 'Lot number',
    status                  VARCHAR(32)     NOT NULL DEFAULT 'pending_inspection' COMMENT 'Status',
    created_at              TIMESTAMP       COMMENT 'Creation timestamp',
    updated_at              TIMESTAMP       COMMENT 'Last update timestamp',
    created_by              BIGINT          COMMENT 'Creator user ID',
    updated_by              BIGINT          COMMENT 'Last updater user ID',
    version       INT             NOT NULL DEFAULT 0 COMMENT 'Optimistic lock version',
    deleted                 TINYINT         NOT NULL DEFAULT 0 COMMENT 'Soft-delete flag',
    INDEX idx_gr_po (purchase_order_id),
    INDEX idx_gr_material (material_id)
) COMMENT = 'Goods receiving records';

CREATE TABLE IF NOT EXISTS srm_quality_inspection (
    id                      BIGINT          NOT NULL PRIMARY KEY COMMENT 'Snowflake ID',
    tenant_id               BIGINT          COMMENT 'Tenant isolation',
    goods_receiving_id      BIGINT          NOT NULL COMMENT 'FK srm_goods_receiving.id',
    material_id             BIGINT          NOT NULL COMMENT 'FK srm_material.id',
    supplier_id             BIGINT          NOT NULL COMMENT 'FK srm_supplier.id',
    result                  VARCHAR(32)     NOT NULL COMMENT 'pass / fail / conditional_accept',
    defect_level            VARCHAR(32)     COMMENT 'critical / major / minor',
    disposition             VARCHAR(32)     NOT NULL COMMENT 'accept / reject / return / rework',
    inspector_id            VARCHAR(64)     COMMENT 'Inspector user ID',
    inspection_date         DATE            COMMENT 'Inspection date',
    remarks                 VARCHAR(1024)   COMMENT 'Inspection remarks',
    checklist_json          LONGTEXT        COMMENT 'JSON checklist results',
    created_at              TIMESTAMP       COMMENT 'Creation timestamp',
    updated_at              TIMESTAMP       COMMENT 'Last update timestamp',
    created_by              BIGINT          COMMENT 'Creator user ID',
    updated_by              BIGINT          COMMENT 'Last updater user ID',
    version       INT             NOT NULL DEFAULT 0 COMMENT 'Optimistic lock version',
    deleted                 TINYINT         NOT NULL DEFAULT 0 COMMENT 'Soft-delete flag',
    INDEX idx_qi_gr (goods_receiving_id),
    INDEX idx_qi_supplier (supplier_id)
) COMMENT = 'Quality inspection records';

CREATE TABLE IF NOT EXISTS srm_audit_log (
    id                      BIGINT          NOT NULL PRIMARY KEY COMMENT 'Snowflake ID',
    tenant_id               BIGINT          COMMENT 'Tenant isolation',
    entity_type             VARCHAR(128)    NOT NULL COMMENT 'Entity class name',
    entity_id               BIGINT          COMMENT 'Entity record ID',
    action_type             VARCHAR(32)     NOT NULL COMMENT 'create / update / delete / state_change',
    before_json             LONGTEXT        COMMENT 'JSON snapshot before change',
    after_json              LONGTEXT        COMMENT 'JSON snapshot after change',
    operator_id             BIGINT          COMMENT 'Operator user ID',
    operator_ip             VARCHAR(64)     COMMENT 'Operator IP address',
    operated_at             TIMESTAMP       NOT NULL COMMENT 'Timestamp of operation',
    created_at              TIMESTAMP       COMMENT 'Record creation timestamp',
    updated_at              TIMESTAMP       COMMENT 'Record update timestamp',
    created_by              BIGINT          COMMENT 'Creator user ID',
    updated_by              BIGINT          COMMENT 'Last updater user ID',
    version       INT             NOT NULL DEFAULT 0 COMMENT 'Optimistic lock version',
    deleted                 TINYINT         NOT NULL DEFAULT 0 COMMENT 'Soft-delete flag',
    INDEX idx_audit_entity (entity_type, entity_id),
    INDEX idx_audit_operator (operator_id)
) COMMENT = 'Audit trail';

-- ────────────────────────────────────────────────────────────
-- Quality Alerts & Notifications
-- ────────────────────────────────────────────────────────────

-- Quality alert table
CREATE TABLE IF NOT EXISTS srm_quality_alert (
    id                BIGINT          NOT NULL PRIMARY KEY COMMENT 'Snowflake ID',
    tenant_id         BIGINT          COMMENT 'Tenant isolation',
    supplier_id       BIGINT          NOT NULL COMMENT 'FK srm_supplier.id',
    alert_type        VARCHAR(64)     NOT NULL COMMENT 'pass_rate_low / critical_defect',
    message           VARCHAR(1024)   NOT NULL COMMENT 'Alert description',
    pass_rate         DECIMAL(5,2)    COMMENT 'Current pass rate percentage',
    threshold         DECIMAL(5,2)    COMMENT 'Threshold that was breached',
    status            VARCHAR(32)     NOT NULL DEFAULT 'open' COMMENT 'open / acknowledged / resolved',
    created_at        TIMESTAMP       COMMENT 'Creation timestamp',
    updated_at        TIMESTAMP       COMMENT 'Last update timestamp',
    created_by        BIGINT          COMMENT 'Creator user ID',
    updated_by        BIGINT          COMMENT 'Last updater user ID',
    version       INT             NOT NULL DEFAULT 0 COMMENT 'Optimistic lock version',
    deleted           TINYINT         NOT NULL DEFAULT 0 COMMENT 'Soft-delete flag',
    INDEX idx_qa_supplier (supplier_id),
    INDEX idx_qa_status (status)
) COMMENT = 'Quality threshold alerts';

-- Notification table
CREATE TABLE IF NOT EXISTS srm_notification (
    id                BIGINT          NOT NULL PRIMARY KEY COMMENT 'Snowflake ID',
    tenant_id         BIGINT          COMMENT 'Tenant isolation',
    recipient_id      BIGINT          NOT NULL COMMENT 'Target user ID',
    title             VARCHAR(255)    NOT NULL COMMENT 'Notification title',
    content           VARCHAR(2048)   COMMENT 'Notification body',
    type              VARCHAR(64)     NOT NULL COMMENT 'approval / alert / info',
    ref_type          VARCHAR(128)    COMMENT 'Referenced entity type',
    ref_id            BIGINT          COMMENT 'Referenced entity ID',
    is_read           TINYINT         NOT NULL DEFAULT 0 COMMENT '0=unread 1=read',
    created_at        TIMESTAMP       COMMENT 'Creation timestamp',
    updated_at        TIMESTAMP       COMMENT 'Last update timestamp',
    created_by        BIGINT          COMMENT 'Creator user ID',
    updated_by        BIGINT          COMMENT 'Last updater user ID',
    version       INT             NOT NULL DEFAULT 0 COMMENT 'Optimistic lock version',
    deleted           TINYINT         NOT NULL DEFAULT 0 COMMENT 'Soft-delete flag',
    INDEX idx_notif_recipient (recipient_id, is_read)
) COMMENT = 'System notifications';
