-- Integration test schema for H2 (MySQL compatibility mode)

CREATE TABLE IF NOT EXISTS srm_supplier (
    id            BIGINT PRIMARY KEY,
    tenant_id     BIGINT,
    supplier_code VARCHAR(64),
    company_name  VARCHAR(255) NOT NULL,
    credit_code   VARCHAR(64),
    contact_name  VARCHAR(128),
    contact_phone VARCHAR(32),
    contact_email VARCHAR(128),
    business_category VARCHAR(64),
    address       VARCHAR(512),
    bank_name     VARCHAR(128),
    bank_account  VARCHAR(64),
    status        VARCHAR(32) DEFAULT 'prospective',
    evaluation_score INT,
    registration_source VARCHAR(32),
    created_at    TIMESTAMP,
    updated_at    TIMESTAMP,
    created_by    BIGINT,
    updated_by    BIGINT,
    deleted       TINYINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS srm_material (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT,
    material_code   VARCHAR(64),
    material_name   VARCHAR(255) NOT NULL,
    specification   VARCHAR(512),
    unit            VARCHAR(32),
    category        VARCHAR(64),
    created_at      TIMESTAMP,
    updated_at      TIMESTAMP,
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         TINYINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS srm_purchase_order (
    id                   BIGINT PRIMARY KEY,
    tenant_id            BIGINT,
    po_number            VARCHAR(64),
    supplier_id          BIGINT,
    status               VARCHAR(32) DEFAULT 'draft',
    total_amount         DECIMAL(18,2),
    approval_level       VARCHAR(32),
    approver_id          BIGINT,
    expected_delivery_date DATE,
    delivery_warehouse   VARCHAR(128),
    remarks              VARCHAR(512),
    created_at           TIMESTAMP,
    updated_at           TIMESTAMP,
    created_by           BIGINT,
    updated_by           BIGINT,
    deleted              TINYINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS srm_purchase_order_line (
    id                  BIGINT PRIMARY KEY,
    tenant_id           BIGINT,
    purchase_order_id   BIGINT NOT NULL,
    material_id         BIGINT,
    quantity            DECIMAL(18,4),
    unit_price          DECIMAL(18,4),
    amount              DECIMAL(18,2),
    delivery_date       DATE,
    warehouse_location  VARCHAR(128),
    remarks             VARCHAR(512),
    created_at          TIMESTAMP,
    updated_at          TIMESTAMP,
    created_by          BIGINT,
    updated_by          BIGINT,
    deleted             TINYINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS srm_goods_receiving (
    id                    BIGINT PRIMARY KEY,
    tenant_id             BIGINT,
    purchase_order_id     BIGINT NOT NULL,
    purchase_order_line_id BIGINT,
    material_id           BIGINT,
    received_quantity     DECIMAL(18,4),
    receiving_date        DATE,
    warehouse_location    VARCHAR(128),
    batch_number          VARCHAR(64),
    lot_number            VARCHAR(64),
    status                VARCHAR(32) DEFAULT 'pending_inspection',
    created_at            TIMESTAMP,
    updated_at            TIMESTAMP,
    created_by            BIGINT,
    updated_by            BIGINT,
    deleted               TINYINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS srm_quality_inspection (
    id                  BIGINT PRIMARY KEY,
    tenant_id           BIGINT,
    goods_receiving_id  BIGINT NOT NULL,
    material_id         BIGINT,
    supplier_id         BIGINT,
    result              VARCHAR(32),
    defect_level        VARCHAR(32),
    disposition         VARCHAR(32),
    inspector_id        VARCHAR(64),
    inspection_date     DATE,
    remarks             VARCHAR(512),
    checklist_json      TEXT,
    created_at          TIMESTAMP,
    updated_at          TIMESTAMP,
    created_by          BIGINT,
    updated_by          BIGINT,
    deleted             TINYINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS srm_audit_log (
    id          BIGINT PRIMARY KEY,
    tenant_id   BIGINT,
    entity_type VARCHAR(64),
    entity_id   BIGINT,
    action      VARCHAR(32),
    operator_id BIGINT,
    detail      TEXT,
    created_at  TIMESTAMP,
    updated_at  TIMESTAMP,
    created_by  BIGINT,
    updated_by  BIGINT,
    deleted     TINYINT DEFAULT 0
);

-- Module 2: Supplier Management
CREATE TABLE IF NOT EXISTS srm_purchase_order_line (
    id                  BIGINT PRIMARY KEY,
    tenant_id           BIGINT,
    purchase_order_id   BIGINT NOT NULL,
    material_id         BIGINT,
    quantity            DECIMAL(18,4),
    unit_price          DECIMAL(18,4),
    delivery_date       DATE,
    warehouse_location  VARCHAR(128),
    received_quantity   DECIMAL(18,4),
    line_status         VARCHAR(32),
    created_at          TIMESTAMP,
    updated_at          TIMESTAMP,
    created_by          BIGINT,
    updated_by          BIGINT,
    deleted             TINYINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS sup_qualification (
    id            BIGINT PRIMARY KEY,
    tenant_id     BIGINT,
    supplier_id   BIGINT NOT NULL,
    qual_type     VARCHAR(64),
    qual_name     VARCHAR(255),
    cert_no       VARCHAR(128),
    issue_date    DATE,
    expiry_date   DATE,
    file_path     VARCHAR(512),
    status        VARCHAR(32) DEFAULT 'valid',
    created_at    TIMESTAMP,
    updated_at    TIMESTAMP,
    created_by    BIGINT,
    updated_by    BIGINT,
    deleted       TINYINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS sup_category (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT,
    category_name   VARCHAR(128),
    parent_id       BIGINT DEFAULT 0,
    sort            INT DEFAULT 0,
    description     VARCHAR(512),
    created_at      TIMESTAMP,
    updated_at      TIMESTAMP,
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         TINYINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS sup_blacklist (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT,
    supplier_id     BIGINT NOT NULL,
    reason          VARCHAR(1024),
    blacklist_date  DATE,
    release_date    DATE,
    operator        VARCHAR(128),
    status          VARCHAR(32) DEFAULT 'active',
    created_at      TIMESTAMP,
    updated_at      TIMESTAMP,
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         TINYINT DEFAULT 0
);

-- Module 3: Purchase Orders
CREATE TABLE IF NOT EXISTS po_requisition (
    id                      BIGINT PRIMARY KEY,
    tenant_id               BIGINT,
    dept_id                 BIGINT,
    material_id             BIGINT,
    quantity                DECIMAL(18,4),
    expected_delivery_date  DATE,
    requester               VARCHAR(128),
    status                  VARCHAR(32) DEFAULT 'draft',
    converted_po_id         BIGINT,
    created_at              TIMESTAMP,
    updated_at              TIMESTAMP,
    created_by              BIGINT,
    updated_by              BIGINT,
    deleted                 TINYINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS po_order_change (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT,
    order_id        BIGINT NOT NULL,
    change_type     VARCHAR(64),
    before_value    TEXT,
    after_value     TEXT,
    reason          VARCHAR(512),
    operator        VARCHAR(128),
    created_at      TIMESTAMP,
    updated_at      TIMESTAMP,
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         TINYINT DEFAULT 0
);

-- Module 4: Receiving & Quality Inspection
CREATE TABLE IF NOT EXISTS rc_asn (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT,
    supplier_id     BIGINT NOT NULL,
    order_id        BIGINT NOT NULL,
    asn_no          VARCHAR(64),
    expected_date   DATE,
    status          VARCHAR(32) DEFAULT 'draft',
    created_at      TIMESTAMP,
    updated_at      TIMESTAMP,
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         TINYINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS rc_asn_line (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT,
    asn_id          BIGINT NOT NULL,
    order_line_id   BIGINT,
    shipped_qty     DECIMAL(18,4),
    created_at      TIMESTAMP,
    updated_at      TIMESTAMP,
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         TINYINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS rc_inspection_template (
    id                      BIGINT PRIMARY KEY,
    tenant_id               BIGINT,
    template_name           VARCHAR(255),
    material_category_id    BIGINT,
    version                 VARCHAR(32) DEFAULT '1.0',
    status                  VARCHAR(32) DEFAULT 'draft',
    created_at              TIMESTAMP,
    updated_at              TIMESTAMP,
    created_by              BIGINT,
    updated_by              BIGINT,
    deleted                 TINYINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS rc_inspection_item (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT,
    template_id     BIGINT NOT NULL,
    item_name       VARCHAR(255),
    standard_value  VARCHAR(512),
    tolerance       VARCHAR(128),
    method          VARCHAR(512),
    required        TINYINT DEFAULT 1,
    created_at      TIMESTAMP,
    updated_at      TIMESTAMP,
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         TINYINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS rc_return (
    id              BIGINT PRIMARY KEY,
    tenant_id       BIGINT,
    supplier_id     BIGINT NOT NULL,
    inspection_id   BIGINT NOT NULL,
    reason          VARCHAR(1024),
    qty             DECIMAL(18,4),
    status          VARCHAR(32) DEFAULT 'pending',
    created_at      TIMESTAMP,
    updated_at      TIMESTAMP,
    created_by      BIGINT,
    updated_by      BIGINT,
    deleted         TINYINT DEFAULT 0
);
