-- 建立表
-- 用户表(实体表)
create table if not exists users
(
    id          bigint      not null primary key auto_increment comment '主键id',
    username    varchar(50) not null unique comment '用户名 唯一',
    password    char(64)    not null comment '用户密码，sha-256单向加密存储 64位16进制码',
    role        int         not null comment '用户角色 0-admin,1-teacher教师, 2-student学生,...',
    status      int        default 1 comment '用户账号状态 0:禁用，1:启用',
    sex         varchar(2) default null comment '性别 男或女',
    name        varchar(50) comment '用户姓名',
    picture     varchar(350) comment '用户头像地址',
    id_number   char(18)     comment '身份证号 18位字符串 正则校验',
    school      varchar(50) comment '所在学校',
    email       varchar(100) comment '电子邮箱 类似xxx@qq.com 正则校验',
    create_time datetime   default current_timestamp comment '创建时间',
    update_time datetime   default current_timestamp on update current_timestamp comment '修改时间',
    constraint chk_id_number check (id_number regexp
                                    '^[1-9]\\d{5}(18|19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{3}(\\d|[Xx])$'),
    constraint chk_email check (email regexp '^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$')
) comment '系统用户表';

-- 出版社表(实体表)
create table if not exists publisher
(
    id           bigint not null primary key auto_increment comment '主键id',
    pub_name     varchar(50) unique comment '出版社名称',
    contact_name varchar(50) comment '出版社联系人姓名 可重复',
    phone        varchar(20) unique comment '出版社电话 纯数字 唯一 正则校验',
    address      varchar(150) comment '出版社地址 长文本',
    create_time  datetime default current_timestamp comment '创建时间',
    update_time  datetime default current_timestamp on update current_timestamp comment '修改时间',
    CONSTRAINT chk_phone CHECK (phone REGEXP '^[0-9]+$')
) comment '出版社';

--  年级表(实体表)
CREATE TABLE `grade` 
(
    `id`          bigint      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `name`        varchar(50) NOT NULL COMMENT '年级名称(如:一年级、初二、高三等)',
    `create_time` datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_name` (`name`) COMMENT '年级名称唯一索引'
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT ='年级信息表';

--  科目表(实体表)
CREATE TABLE `subject`
(
    `id`          bigint      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `name`        varchar(50) NOT NULL COMMENT '科目名称(如:语文、数学、英语等)',
    `create_time` datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_name` (`name`) COMMENT '科目名称唯一索引'
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT ='科目信息表';

-- 教材类型表(实体表)
create table if not exists book_type
(
    id          bigint not null primary key auto_increment comment '主键id',
    sub_id bigint COMMENT '关联科目表ID',
    gra_id bigint COMMENT '关联年级表ID',
    create_time datetime default current_timestamp comment '创建时间',
    update_time datetime default current_timestamp on update current_timestamp comment '修改时间',
    CONSTRAINT fk_book_type_subject FOREIGN KEY (sub_id) REFERENCES subject(id),
    CONSTRAINT fk_book_type_grade FOREIGN KEY (gra_id) REFERENCES grade(id),
    CONSTRAINT uk_sub_gra UNIQUE (sub_id, gra_id)
) COMMENT '教材类型表(关联科目和年级)';

-- 教材表(实体表)
create table if not exists book
(
    id             bigint         not null primary key auto_increment comment '主键',
    isbn           char(14)       not null unique comment '书号，格式为ISBN + 10位十进制数 唯一',
    book_name      varchar(100)   not null comment '教材名称 非空',
    picture        varchar(150) comment '教材封面图片',
    little_comment varchar(150) comment '教材简介',
    pub_id         bigint         not null comment '出版社编号，外键关联publisher表',
    type_id        bigint         not null comment '教材类型编号，外键关联book_type表',
    price          decimal(10, 2) not null comment '教材单价',
    stock          int            not null default 0 comment '库存数量',
    create_time    datetime                default current_timestamp comment '创建时间',
    update_time    datetime                default current_timestamp on update current_timestamp comment '修改时间',
    constraint fk_publisher foreign key (pub_id) references publisher (id),
    constraint fk_book_type foreign key (type_id) references book_type (id)
) comment '教材';

-- 订购表(订购行为表)
create table if not exists orders
(
    id             bigint   not null primary key auto_increment comment '主键',
    order_quantity int      not null comment '订购数量',
    order_date     datetime not null comment '订购日期',
    book_id        bigint   not null comment '教材id，外键关联book表',
    order_user_id  bigint   not null comment '订购人id，外键关联users表',
    order_type     tinyint  not null comment '订购类型：1-教师订购，2-学生订购',
    status         tinyint  not null comment '订单状态: 1-已下单,2-已完成,3-已取消',
    constraint fk_order foreign key (book_id) references book (id),
    constraint fk_order_user foreign key (order_user_id) references users (id),
    constraint chk_order_quantity check (order_quantity > 0)
) comment '教材订购';

-- 入库表(入库行为表)
create table if not exists inbound
(
    id            bigint   not null primary key auto_increment comment '主键',
    in_quantity   int      not null comment '入库数量',
    in_date       datetime not null comment '入库日期',
    book_id       bigint   not null comment '教材id，外键关联book表',
    operator_id   bigint   not null comment '操作人id，外键关联user表',
    order_id      bigint comment '关联的订单id，外键关联order表',
    batch_no      varchar(50) comment '入库批次号',
    quality_check tinyint default 1 comment '质检状态：0-不合格，1-合格',
    constraint fk_book_inbound foreign key (book_id) references book (id),
    constraint fk_inbound_operator foreign key (operator_id) references users (id),
    constraint fk_inbound_order foreign key (order_id) references orders (id),
    constraint chk_in_quantity check (in_quantity > 0)
) comment '教材入库';

-- 领用表(出库行为表)
create table if not exists issue
(
    id             bigint   not null primary key auto_increment comment '教材id，外键关联book表',
    book_id        bigint   not null comment '教材id，外键关联book表',
    issue_quantity int      not null comment '领用数量(出库数量)',
    issue_date     datetime not null comment '领用日期',
    receiver_id    bigint   not null comment '领用人id，外键关联users表',
    purpose        varchar(200) comment '领用用途',
    create_time    DATETIME NULL COMMENT '创建时间',
    status         tinyint  not null default 0 comment '0领取请求成功,1-领取确认成功,2-领取确认失败',
    constraint fk_book_issue foreign key (book_id) references book (id),
    constraint fk_issue_receiver foreign key (receiver_id) references users (id),
    constraint chk_issue_quantity check (issue_quantity > 0)
) comment '教材领用';
