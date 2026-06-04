UPDATE sys_user SET display_name = 'Admin' WHERE username = 'admin';
UPDATE sys_user SET display_name = 'User' WHERE username = 'user';
UPDATE file_folder SET name = 'Contracts' WHERE name = '合同文档';
UPDATE file_folder SET name = 'Reports' WHERE name = '运营报表';
UPDATE file_folder SET name = 'Images' WHERE name = '图片素材';
