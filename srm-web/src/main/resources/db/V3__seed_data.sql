-- ============================================================
-- V3: Seed data for all modules — ensures pages have demo data
-- ============================================================

-- ────────────────────────────────────────────────────────────
-- System: Menus (navigation structure)
-- ────────────────────────────────────────────────────────────
INSERT INTO sys_menu (id, tenant_id, menu_name, parent_id, path, component, menu_type, perms, icon, sort, status, visible, deleted, version, created_at, updated_at) VALUES
(100, 0, '系统管理', 0, '/system', NULL, 'M', NULL, 'Setting', 1, 0, 0, 0, 0, NOW(), NOW()),
(101, 0, '用户管理', 100, '/system/user', 'system/user/index', 'C', 'sys:user:list', 'User', 1, 0, 0, 0, 0, NOW(), NOW()),
(102, 0, '角色管理', 100, '/system/role', 'system/role/index', 'C', 'sys:role:list', 'UserFilled', 2, 0, 0, 0, 0, NOW(), NOW()),
(103, 0, '菜单管理', 100, '/system/menu', 'system/menu/index', 'C', 'sys:menu:list', 'Menu', 3, 0, 0, 0, 0, NOW(), NOW()),
(104, 0, '组织架构', 100, '/system/dept', 'system/dept/index', 'C', 'sys:dept:list', 'OfficeBuilding', 4, 0, 0, 0, 0, NOW(), NOW()),
(105, 0, '数据字典', 100, '/system/dict', 'system/dict/index', 'C', 'sys:dict:list', 'Collection', 5, 0, 0, 0, 0, NOW(), NOW()),
(106, 0, '操作日志', 100, '/system/auditlog', 'system/auditlog/index', 'C', 'sys:log:list', 'Document', 6, 0, 0, 0, 0, NOW(), NOW()),

(200, 0, '供应商管理', 0, '/supplier', NULL, 'M', NULL, 'Briefcase', 2, 0, 0, 0, 0, NOW(), NOW()),
(201, 0, '供应商列表', 200, '/supplier/list', 'supplier/list/index', 'C', 'supplier:list', 'List', 1, 0, 0, 0, 0, NOW(), NOW()),
(202, 0, '供应商注册', 200, '/supplier/register', 'supplier/register/index', 'C', 'supplier:register', 'Plus', 2, 0, 0, 0, 0, NOW(), NOW()),
(203, 0, '准入审核', 200, '/supplier/review', 'supplier/review/index', 'C', 'supplier:review', 'Check', 3, 0, 0, 0, 0, NOW(), NOW()),
(204, 0, '分类管理', 200, '/supplier/category', 'supplier/category/index', 'C', 'supplier:category', 'Files', 4, 0, 0, 0, 0, NOW(), NOW()),
(205, 0, '黑名单', 200, '/supplier/blacklist', 'supplier/blacklist/index', 'C', 'supplier:blacklist', 'Warning', 5, 0, 0, 0, 0, NOW(), NOW()),

(300, 0, '采购管理', 0, '/purchase', NULL, 'M', NULL, 'ShoppingCart', 3, 0, 0, 0, 0, NOW(), NOW()),
(301, 0, '需求提报', 300, '/purchase/requisition', 'purchase/requisition/index', 'C', 'purchase:requisition', 'EditPen', 1, 0, 0, 0, 0, NOW(), NOW()),
(302, 0, '采购订单', 300, '/purchase/order', 'purchase/order/index', 'C', 'purchase:order', 'Tickets', 2, 0, 0, 0, 0, NOW(), NOW()),

(400, 0, '收货质检', 0, '/receiving', NULL, 'M', NULL, 'Box', 4, 0, 0, 0, 0, NOW(), NOW()),
(401, 0, '送货通知', 400, '/receiving/asn', 'receiving/asn/index', 'C', 'receiving:asn', 'Van', 1, 0, 0, 0, 0, NOW(), NOW()),
(402, 0, '收货确认', 400, '/receiving/receipt', 'receiving/receipt/index', 'C', 'receiving:receipt', 'CircleCheck', 2, 0, 0, 0, 0, NOW(), NOW()),
(403, 0, '质量检验', 400, '/receiving/inspection', 'receiving/inspection/index', 'C', 'receiving:inspection', 'Aim', 3, 0, 0, 0, 0, NOW(), NOW()),
(404, 0, '质检模板', 400, '/receiving/template', 'receiving/template/index', 'C', 'receiving:template', 'Document', 4, 0, 0, 0, 0, NOW(), NOW()),
(405, 0, '退货管理', 400, '/receiving/return', 'receiving/return/index', 'C', 'receiving:return', 'RefreshLeft', 5, 0, 0, 0, 0, NOW(), NOW());

-- Assign all menus to ADMIN role
INSERT INTO sys_role_menu (id, role_id, menu_id) VALUES
(100, 1, 100), (101, 1, 101), (102, 1, 102), (103, 1, 103), (104, 1, 104), (105, 1, 105), (106, 1, 106),
(200, 1, 200), (201, 1, 201), (202, 1, 202), (203, 1, 203), (204, 1, 204), (205, 1, 205),
(300, 1, 300), (301, 1, 301), (302, 1, 302),
(400, 1, 400), (401, 1, 401), (402, 1, 402), (403, 1, 403), (404, 1, 404), (405, 1, 405);

-- ────────────────────────────────────────────────────────────
-- System: Data Dictionary
-- ────────────────────────────────────────────────────────────
INSERT INTO sys_dict (id, tenant_id, dict_type, dict_label, dict_value, sort, status, remark, deleted, version, created_at, updated_at) VALUES
-- Supplier status
(1001, 0, 'supplier_status', '待审核', 'prospective', 1, 0, '供应商生命周期状态', 0, 0, NOW(), NOW()),
(1002, 0, 'supplier_status', '审核中', 'under_review', 2, 0, NULL, 0, 0, NOW(), NOW()),
(1003, 0, 'supplier_status', '已审核', 'approved', 3, 0, NULL, 0, 0, NOW(), NOW()),
(1004, 0, 'supplier_status', '活跃', 'active', 4, 0, NULL, 0, 0, NOW(), NOW()),
(1005, 0, 'supplier_status', '暂停', 'suspended', 5, 0, NULL, 0, 0, NOW(), NOW()),
(1006, 0, 'supplier_status', '黑名单', 'blacklisted', 6, 0, NULL, 0, 0, NOW(), NOW()),
(1007, 0, 'supplier_status', '已停用', 'deactivated', 7, 0, NULL, 0, 0, NOW(), NOW()),
-- PO status
(1011, 0, 'po_status', '草稿', 'draft', 1, 0, '采购订单状态', 0, 0, NOW(), NOW()),
(1012, 0, 'po_status', '待审批', 'pending_approval', 2, 0, NULL, 0, 0, NOW(), NOW()),
(1013, 0, 'po_status', '已审批', 'approved', 3, 0, NULL, 0, 0, NOW(), NOW()),
(1014, 0, 'po_status', '部分收货', 'partially_received', 4, 0, NULL, 0, 0, NOW(), NOW()),
(1015, 0, 'po_status', '全部收货', 'fully_received', 5, 0, NULL, 0, 0, NOW(), NOW()),
(1016, 0, 'po_status', '已关闭', 'closed', 6, 0, NULL, 0, 0, NOW(), NOW()),
(1017, 0, 'po_status', '已取消', 'cancelled', 7, 0, NULL, 0, 0, NOW(), NOW()),
-- Approval level
(1021, 0, 'approval_level', '科员', 'officer', 1, 0, '审批级别(<1万)', 0, 0, NOW(), NOW()),
(1022, 0, 'approval_level', '部门经理', 'manager', 2, 0, '审批级别(1-10万)', 0, 0, NOW(), NOW()),
(1023, 0, 'approval_level', '总经理', 'director', 3, 0, '审批级别(>10万)', 0, 0, NOW(), NOW()),
-- Inspection result
(1031, 0, 'inspection_result', '合格', 'pass', 1, 0, '质检结果', 0, 0, NOW(), NOW()),
(1032, 0, 'inspection_result', '不合格', 'fail', 2, 0, NULL, 0, 0, NOW(), NOW()),
(1033, 0, 'inspection_result', '让步接收', 'conditional_accept', 3, 0, NULL, 0, 0, NOW(), NOW()),
-- Defect level
(1041, 0, 'defect_level', '严重', 'critical', 1, 0, '缺陷等级', 0, 0, NOW(), NOW()),
(1042, 0, 'defect_level', '主要', 'major', 2, 0, NULL, 0, 0, NOW(), NOW()),
(1043, 0, 'defect_level', '次要', 'minor', 3, 0, NULL, 0, 0, NOW(), NOW()),
-- Unit of measure
(1051, 0, 'unit_of_measure', '个', 'pcs', 1, 0, '计量单位', 0, 0, NOW(), NOW()),
(1052, 0, 'unit_of_measure', '千克', 'kg', 2, 0, NULL, 0, 0, NOW(), NOW()),
(1053, 0, 'unit_of_measure', '米', 'm', 3, 0, NULL, 0, 0, NOW(), NOW()),
(1054, 0, 'unit_of_measure', '吨', 'ton', 4, 0, NULL, 0, 0, NOW(), NOW()),
(1055, 0, 'unit_of_measure', '套', 'set', 5, 0, NULL, 0, 0, NOW(), NOW());

-- ────────────────────────────────────────────────────────────
-- Business: Demo suppliers
-- ────────────────────────────────────────────────────────────
INSERT INTO srm_supplier (id, tenant_id, supplier_code, company_name, credit_code, contact_name, contact_phone, contact_email, business_category, address, status, evaluation_score, registration_source, deleted, version, created_at, updated_at) VALUES
(10001, 0, 'SUP-2026-0001', '深圳华芯电子有限公司', '91440300MA5FHXXX01', '张伟', '13800001001', 'zhangwei@huaxin.com', '电子元器件', '深圳市南山区科技园', 'active', 92, 'internal', 0, 0, NOW(), NOW()),
(10002, 0, 'SUP-2026-0002', '东莞精密机械制造厂', '91441900MA5GKXXX02', '李强', '13800002002', 'liqiang@jingmi.com', '机械加工', '东莞市长安镇工业区', 'active', 88, 'internal', 0, 0, NOW(), NOW()),
(10003, 0, 'SUP-2026-0003', '上海优材新材料科技', '91310000MA1HPXXX03', '王芳', '13800003003', 'wangfang@youcai.com', '原材料', '上海市嘉定区工业园', 'approved', 75, 'portal', 0, 0, NOW(), NOW()),
(10004, 0, 'SUP-2026-0004', '苏州恒达包装有限公司', '91320500MA1NKXXX04', '刘建', '13800004004', 'liujian@hengda.com', '包装材料', '苏州市昆山市开发区', 'prospective', NULL, 'portal', 0, 0, NOW(), NOW()),
(10005, 0, 'SUP-2026-0005', '杭州锐思软件技术', '91330100MA2BQXXX05', '陈晓', '13800005005', 'chenxiao@ruisi.com', 'IT服务', '杭州市滨江区网商路', 'suspended', 60, 'internal', 0, 0, NOW(), NOW()),
-- 待审核供应商（注册审核页面）
(10006, 0, 'SUP-2026-0006', '北京中科创新电子', '91110108MA01ABCD06', '周磊', '13800006006', 'zhoulei@zhongke.com', '电子元器件', '北京市海淀区中关村', 'under_review', NULL, 'portal', 0, 0, DATEADD('DAY', -2, NOW()), DATEADD('DAY', -2, NOW())),
(10007, 0, 'SUP-2026-0007', '成都天府精工制造', '91510100MA6DEFGH07', '吴涛', '13800007007', 'wutao@tianfu.com', '机械加工', '成都市高新区天府三街', 'under_review', NULL, 'portal', 0, 0, DATEADD('DAY', -1, NOW()), DATEADD('DAY', -1, NOW())),
(10008, 0, 'SUP-2026-0008', '武汉光谷新材料科技', '91420100MA4HIJKL08', '赵阳', '13800008008', 'zhaoyang@guanggu.com', '原材料', '武汉市东湖新技术开发区', 'under_review', NULL, 'portal', 0, 0, NOW(), NOW());

-- ────────────────────────────────────────────────────────────
-- Business: Supplier blacklist
-- ────────────────────────────────────────────────────────────
INSERT INTO sup_blacklist (id, tenant_id, supplier_id, reason, blacklist_date, release_date, operator, status, deleted, version, created_at, updated_at) VALUES
(60001, 0, 10005, '连续3次交货质量不达标，且拒绝配合整改', '2026-03-15', NULL, 'admin', 'active', 0, 0, DATEADD('DAY', -11, NOW()), DATEADD('DAY', -11, NOW())),
(60002, 0, 10004, '提供虚假资质证明文件', '2026-03-10', NULL, 'admin', 'active', 0, 0, DATEADD('DAY', -16, NOW()), DATEADD('DAY', -16, NOW())),
(60003, 0, 10003, '供货延期超过30天，影响生产计划', '2026-02-20', '2026-03-20', 'admin', 'released', 0, 0, DATEADD('DAY', -34, NOW()), DATEADD('DAY', -6, NOW()));

-- ────────────────────────────────────────────────────────────
-- Business: Demo materials
-- ────────────────────────────────────────────────────────────
INSERT INTO srm_material (id, tenant_id, material_code, material_name, category, unit, specifications, description, deleted, version, created_at, updated_at) VALUES
(20001, 0, 'MAT-001', 'MCU芯片 STM32F103', '电子元器件', 'pcs', 'ARM Cortex-M3, 72MHz, 64KB Flash', '主控芯片', 0, 0, NOW(), NOW()),
(20002, 0, 'MAT-002', '铝合金外壳 A6061', '机械加工', 'pcs', '200x150x50mm, 阳极氧化', '产品外壳', 0, 0, NOW(), NOW()),
(20003, 0, 'MAT-003', '锂电池 18650', '电子元器件', 'pcs', '3.7V 2600mAh', '电池模组用', 0, 0, NOW(), NOW()),
(20004, 0, 'MAT-004', '防静电包装袋', '包装材料', 'pcs', '300x200mm, 厚0.1mm', '产品包装', 0, 0, NOW(), NOW()),
(20005, 0, 'MAT-005', '不锈钢螺丝 M3x8', '紧固件', 'pcs', 'SUS304, 十字盘头', '组装用', 0, 0, NOW(), NOW());

-- ────────────────────────────────────────────────────────────
-- Business: Demo purchase orders with lines
-- ────────────────────────────────────────────────────────────
INSERT INTO srm_purchase_order (id, tenant_id, po_number, supplier_id, status, total_amount, approval_level, approver_id, expected_delivery_date, remarks, deleted, version, created_at, updated_at) VALUES
(30001, 0, 'PO-20260320-0001', 10001, 'approved', 85000.00, 'manager', 1, '2026-04-15', '一季度芯片采购', 0, 0, NOW(), NOW()),
(30002, 0, 'PO-20260321-0002', 10002, 'pending_approval', 150000.00, 'director', NULL, '2026-04-20', '外壳批量采购', 0, 0, NOW(), NOW()),
(30003, 0, 'PO-20260322-0003', 10001, 'draft', 5000.00, 'officer', NULL, '2026-04-10', '小批量样品', 0, 0, NOW(), NOW()),
(30004, 0, 'PO-20260323-0004', 10003, 'approved', 42000.00, 'manager', 1, '2026-04-25', '原材料补货', 0, 0, NOW(), NOW());

INSERT INTO srm_purchase_order_line (id, tenant_id, purchase_order_id, material_id, quantity, unit_price, delivery_date, received_quantity, line_status, deleted, version, created_at, updated_at) VALUES
(31001, 0, 30001, 20001, 1000, 8.50, '2026-04-15', 500, 'partially_received', 0, 0, NOW(), NOW()),
(31002, 0, 30001, 20003, 2000, 38.00, '2026-04-15', 0, NULL, 0, 0, NOW(), NOW()),
(31003, 0, 30002, 20002, 500, 300.00, '2026-04-20', 0, NULL, 0, 0, NOW(), NOW()),
(31004, 0, 30003, 20001, 50, 100.00, '2026-04-10', 0, NULL, 0, 0, NOW(), NOW()),
(31005, 0, 30004, 20005, 10000, 0.42, '2026-04-25', 10000, 'fully_received', 0, 0, NOW(), NOW());

-- ────────────────────────────────────────────────────────────
-- Business: Demo purchase requisitions
-- ────────────────────────────────────────────────────────────
INSERT INTO po_requisition (id, tenant_id, dept_id, material_id, quantity, expected_delivery_date, requester, status, converted_po_id, deleted, version, created_at, updated_at) VALUES
(40001, 0, 1, 20001, 2000, '2026-05-01', '张三', 'submitted', NULL, 0, 0, NOW(), NOW()),
(40002, 0, 1, 20002, 300, '2026-05-10', '李四', 'approved', NULL, 0, 0, NOW(), NOW()),
(40003, 0, 1, 20004, 5000, '2026-04-20', '王五', 'converted', 30001, 0, 0, NOW(), NOW()),
(40004, 0, 1, 20003, 1000, '2026-05-15', '张三', 'draft', NULL, 0, 0, NOW(), NOW());

-- ────────────────────────────────────────────────────────────
-- Business: Demo ASNs
-- ────────────────────────────────────────────────────────────
INSERT INTO rc_asn (id, tenant_id, supplier_id, order_id, asn_no, expected_date, status, deleted, version, created_at, updated_at) VALUES
(50001, 0, 10001, 30001, 'ASN-20260325-0001', '2026-04-01', 'submitted', 0, 0, NOW(), NOW()),
(50002, 0, 10003, 30004, 'ASN-20260326-0002', '2026-04-05', 'received', 0, 0, NOW(), NOW());

INSERT INTO rc_asn_line (id, tenant_id, asn_id, order_line_id, shipped_qty, deleted, version, created_at, updated_at) VALUES
(51001, 0, 50001, 31001, 500, 0, 0, NOW(), NOW()),
(51002, 0, 50002, 31005, 10000, 0, 0, NOW(), NOW());

-- ────────────────────────────────────────────────────────────
-- Business: Demo inspection templates
-- ────────────────────────────────────────────────────────────
INSERT INTO rc_inspection_template (id, tenant_id, template_name, material_category_id, template_version, status, deleted, version, created_at, updated_at) VALUES
(60001, 0, 'IQC-电子元器件通用', 1, '1.0', 'active', 0, 0, NOW(), NOW()),
(60002, 0, 'IQC-机械加工件', 2, '1.0', 'active', 0, 0, NOW(), NOW()),
(60003, 0, 'IQC-原材料', 3, '2.0', 'draft', 0, 0, NOW(), NOW());

INSERT INTO rc_inspection_item (id, tenant_id, template_id, item_name, standard_value, tolerance, method, required, deleted, version, created_at, updated_at) VALUES
(61001, 0, 60001, '外观检查', '无裂纹、无变色', NULL, '目视检查', 1, 0, 0, NOW(), NOW()),
(61002, 0, 60001, '电气测试', '工作电压 3.3V', '±0.1V', '万用表测量', 1, 0, 0, NOW(), NOW()),
(61003, 0, 60001, '功能验证', 'I/O正常响应', NULL, '测试台验证', 1, 0, 0, NOW(), NOW()),
(61004, 0, 60002, '尺寸检查', '200x150x50mm', '±0.5mm', '卡尺测量', 1, 0, 0, NOW(), NOW()),
(61005, 0, 60002, '表面粗糙度', 'Ra 1.6', NULL, '粗糙度仪', 1, 0, 0, NOW(), NOW()),
(61006, 0, 60002, '硬度测试', 'HRC 60', '±5', '硬度计', 0, 0, 0, NOW(), NOW());

-- ────────────────────────────────────────────────────────────
-- Business: Demo goods receiving
-- ────────────────────────────────────────────────────────────
INSERT INTO srm_goods_receiving (id, tenant_id, purchase_order_id, purchase_order_line_id, material_id, received_quantity, receiving_date, warehouse_location, batch_number, status, deleted, version, created_at, updated_at) VALUES
(70001, 0, 30001, 31001, 20001, 500, '2026-03-25', 'WH-A01', 'BATCH-20260325-01', 'accepted', 0, 0, NOW(), NOW()),
(70002, 0, 30004, 31005, 20005, 10000, '2026-03-26', 'WH-B02', 'BATCH-20260326-01', 'accepted', 0, 0, NOW(), NOW());

-- ────────────────────────────────────────────────────────────
-- Business: Demo quality inspections
-- ────────────────────────────────────────────────────────────
INSERT INTO srm_quality_inspection (id, tenant_id, goods_receiving_id, material_id, supplier_id, result, defect_level, disposition, inspector_id, inspection_date, remarks, deleted, version, created_at, updated_at) VALUES
(80001, 0, 70001, 20001, 10001, 'pass', NULL, 'accept', '1', '2026-03-25', 'MCU批次检验合格', 0, 0, NOW(), NOW()),
(80002, 0, 70002, 20005, 10003, 'fail', 'minor', 'rework', '1', '2026-03-26', '部分螺丝头部有毛刺', 0, 0, NOW(), NOW());

-- ────────────────────────────────────────────────────────────
-- Business: Demo return orders
-- ────────────────────────────────────────────────────────────
INSERT INTO rc_return (id, tenant_id, supplier_id, inspection_id, reason, qty, status, deleted, version, created_at, updated_at) VALUES
(90001, 0, 10003, 80002, '螺丝批次质量不合格，表面毛刺超标', 2000, 'approved', 0, 0, NOW(), NOW()),
(90002, 0, 10001, 80001, '部分芯片编程失败（抽检）', 10, 'pending', 0, 0, NOW(), NOW());

-- ────────────────────────────────────────────────────────────
-- Business: Supplier categories
-- ────────────────────────────────────────────────────────────
INSERT INTO sup_category (id, tenant_id, category_name, parent_id, sort, description, deleted, version, created_at, updated_at) VALUES
(11001, 0, '电子元器件', 0, 1, 'IC、PCB、连接器等', 0, 0, NOW(), NOW()),
(11002, 0, '机械加工', 0, 2, 'CNC、注塑、钣金等', 0, 0, NOW(), NOW()),
(11003, 0, '原材料', 0, 3, '金属、塑料、化工等', 0, 0, NOW(), NOW()),
(11004, 0, '包装材料', 0, 4, '纸箱、防静电袋等', 0, 0, NOW(), NOW()),
(11005, 0, 'IT服务', 0, 5, '软件、系统集成等', 0, 0, NOW(), NOW());

-- ────────────────────────────────────────────────────────────
-- System: Audit log demo data
-- ────────────────────────────────────────────────────────────
INSERT INTO srm_audit_log (id, tenant_id, entity_type, entity_id, action_type, before_json, after_json, operator_id, operator_ip, operated_at, version, deleted, created_at, updated_at) VALUES
(90001, 0, 'Supplier',  10001, 'create',       NULL, '{"companyName":"深圳华芯电子有限公司","status":"prospective"}', 1, '192.168.1.100', DATEADD('DAY', -5, NOW()), 0, 0, DATEADD('DAY', -5, NOW()), DATEADD('DAY', -5, NOW())),
(90002, 0, 'Supplier',  10001, 'state_change', '{"status":"prospective"}', '{"status":"under_review"}',               1, '192.168.1.100', DATEADD('DAY', -5, NOW()), 0, 0, DATEADD('DAY', -5, NOW()), DATEADD('DAY', -5, NOW())),
(90003, 0, 'Supplier',  10001, 'state_change', '{"status":"under_review"}', '{"status":"approved"}',                  1, '192.168.1.100', DATEADD('DAY', -4, NOW()), 0, 0, DATEADD('DAY', -4, NOW()), DATEADD('DAY', -4, NOW())),
(90004, 0, 'Supplier',  10001, 'state_change', '{"status":"approved"}', '{"status":"active"}',                        1, '192.168.1.100', DATEADD('DAY', -4, NOW()), 0, 0, DATEADD('DAY', -4, NOW()), DATEADD('DAY', -4, NOW())),
(90005, 0, 'Supplier',  10002, 'create',       NULL, '{"companyName":"上海精密制造有限公司","status":"prospective"}',  1, '192.168.1.100', DATEADD('DAY', -4, NOW()), 0, 0, DATEADD('DAY', -4, NOW()), DATEADD('DAY', -4, NOW())),
(90006, 0, 'PurchaseOrder', 20001, 'create',   NULL, '{"orderCode":"PO-20260320-0001","status":"draft"}',             1, '192.168.1.101', DATEADD('DAY', -3, NOW()), 0, 0, DATEADD('DAY', -3, NOW()), DATEADD('DAY', -3, NOW())),
(90007, 0, 'PurchaseOrder', 20001, 'state_change', '{"status":"draft"}', '{"status":"pending_approval"}',             1, '192.168.1.101', DATEADD('DAY', -3, NOW()), 0, 0, DATEADD('DAY', -3, NOW()), DATEADD('DAY', -3, NOW())),
(90008, 0, 'PurchaseOrder', 20001, 'state_change', '{"status":"pending_approval"}', '{"status":"approved"}',          1, '192.168.1.101', DATEADD('DAY', -2, NOW()), 0, 0, DATEADD('DAY', -2, NOW()), DATEADD('DAY', -2, NOW())),
(90009, 0, 'Supplier',  10003, 'create',       NULL, '{"companyName":"广州新材料科技有限公司","status":"prospective"}', 2, '192.168.1.102', DATEADD('DAY', -2, NOW()), 0, 0, DATEADD('DAY', -2, NOW()), DATEADD('DAY', -2, NOW())),
(90010, 0, 'QualityInspection', 40001, 'create', NULL, '{"result":"pass","inspector":"李娜"}',                        3, '192.168.1.103', DATEADD('DAY', -1, NOW()), 0, 0, DATEADD('DAY', -1, NOW()), DATEADD('DAY', -1, NOW())),
(90011, 0, 'ReturnOrder', 50001, 'create',     NULL, '{"reason":"外观不良","status":"pending"}',                       3, '192.168.1.103', DATEADD('DAY', -1, NOW()), 0, 0, DATEADD('DAY', -1, NOW()), DATEADD('DAY', -1, NOW())),
(90012, 0, 'Supplier',  10004, 'state_change', '{"status":"active"}', '{"status":"suspended"}',                       1, '192.168.1.100', NOW(),                      0, 0, NOW(),                      NOW());
