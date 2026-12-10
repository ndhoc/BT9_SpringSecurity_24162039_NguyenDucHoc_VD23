-- Chọn database BT9 đã được profile vi-du-3,sqlserver khởi tạo.
-- Script thêm tài khoản thực hành, giữ nguyên tài khoản đã có.
SET NOCOUNT ON;
SET XACT_ABORT ON;

IF OBJECT_ID(N'dbo.roles', N'U') IS NULL
    OR COL_LENGTH(N'dbo.users', N'username') IS NULL
    OR COL_LENGTH(N'dbo.users', N'session_version') IS NULL
    THROW 50001, N'Chọn database BT9 và chạy ứng dụng với profile vi-du-3,sqlserver trước.', 1;

BEGIN TRY
    BEGIN TRANSACTION;

    INSERT INTO dbo.roles (name)
    SELECT required_role.name
    FROM (VALUES (N'ADMIN'), (N'USER')) AS required_role(name)
    WHERE NOT EXISTS (
        SELECT 1
        FROM dbo.roles AS existing WITH (UPDLOCK, HOLDLOCK)
        WHERE existing.name = required_role.name
    );

    INSERT INTO dbo.users (username, email, full_name, password, enabled, role_id, session_version)
    SELECT demo.username, demo.email, demo.full_name, demo.password_hash,
           1, app_role.id, CONVERT(varchar(36), NEWID())
    FROM (VALUES
        (N'admin-demo', N'admin@example.test', N'Quản trị viên', '$2a$10$m.q/6ArtnO6TjTLaVNC4tOXO6zDaen8kxlBo8qYQGlfDxgYQStzES', N'ADMIN'),
        (N'user', N'user@example.test', N'Người dùng mẫu', '$2a$10$zik/QMS03W2c35C6HAYnjeIIe49p81NXhqBOdBf6lE24oPwH/U4tm', N'USER'),
        (N'an', N'an@example.test', N'Nguyễn Minh An', '$2a$10$xwNMtkCKcM6oAysLZTqcS.cIuOomQoPny7lZS2bEW0jeynES6hgEe', N'USER'),
        (N'binh', N'binh@example.test', N'Trần Thanh Bình', '$2a$10$ZCkFTveJvRHsDkyKFFyGNe2d5C3Xp9ntkHkv/d.iy605nekJNk762', N'USER'),
        (N'chi', N'chi@example.test', N'Lê Mai Chi', '$2a$10$9EZ1T4Bh1J0w./r4zArJhu1ERg0iyNWxXZ/4Oa/L7IB5Cw/H/0iAW', N'USER')
    ) AS demo(username, email, full_name, password_hash, role_name)
    INNER JOIN dbo.roles AS app_role ON app_role.name = demo.role_name
    WHERE NOT EXISTS (
        SELECT 1
        FROM dbo.users AS existing WITH (UPDLOCK, HOLDLOCK)
        WHERE existing.email = demo.email OR existing.username = demo.username
    );

    COMMIT TRANSACTION;
END TRY
BEGIN CATCH
    IF XACT_STATE() <> 0 ROLLBACK TRANSACTION;
    THROW;
END CATCH;
