<!-- The application creates missing roles during startup. These statements are for manual database setup only. -->

## Insert Roles

INSERT INTO role (name)
VALUES ('CUSTOMER');

INSERT INTO role (name)
VALUES ('ADMIN');

INSERT INTO role (name)
VALUES ('SELLER');

## Insert permissions

INSERT INTO permission (name)
VALUES
    ('USER_READ'),
    ('USER_CREATE'),
    ('USER_UPDATE'),
    ('USER_DELETE'),
    ('PRODUCT_READ'),
    ('PRODUCT_CREATE'),
    ('PRODUCT_UPDATE'),
    ('PRODUCT_DELETE');

## Connect roles with permissions

INSERT INTO role_permission (role_id, permission_id)
VALUES
    -- CUSTOMER
    (1, 1),
    (1, 5),

    -- ADMIN
    (2, 1),
    (2, 2),
    (2, 3),
    (2, 4),
    (2, 5),
    (2, 6),
    (2, 7),
    (2, 8),

    -- SELLER
    (3, 5),
    (3, 6),
    (3, 7);

## Verify the relationships

SELECT
    r.name AS role,
    p.name AS permission
FROM role_permission rp
JOIN role r
    ON rp.role_id = r.id
JOIN permission p
    ON rp.permission_id = p.id
ORDER BY r.id, p.id;
