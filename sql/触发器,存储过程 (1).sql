-- 订单完成触发器/入库触发器（自动更新book的库存字段,只有订单状态变为已完成时才更新库存并向入库表中插入入库数据）
DELIMITER // #delimiter 关键字是改变sql语句结束符 这里如果在trigger中有;就会提前结束trigger
CREATE TRIGGER after_order_update_to_completed
    AFTER UPDATE
    ON orders
    FOR EACH ROW
BEGIN
    -- 当订单状态从非2变为2(已完成)时执行入库操作
    IF NEW.status = 2 AND OLD.status != 2 THEN
        -- 插入入库记录
        INSERT INTO inbound (in_quantity,
                             in_date,
                             book_id,
                             operator_id,
                             order_id,
                             batch_no,
                             quality_check)
        VALUES (NEW.order_quantity,
                CURDATE(),
                NEW.book_id,
                NEW.order_user_id, -- 假设操作人是下单人
                NEW.id,
                CONCAT('BATCH-', DATE_FORMAT(CURDATE(), '%Y%m%d')), -- 修正了这里的括号
                1 -- 默认质检合格
               );

        -- 更新库存（入库数量增加）
        UPDATE book
        SET stock       = stock + NEW.order_quantity,
            update_time = CURRENT_TIMESTAMP
        WHERE id = NEW.book_id;
    END IF;
END//
DELIMITER ;

--  出库触发器(自动更新book的库存字段)
DELIMITER //
CREATE TRIGGER after_issue_update_to_confirmed
    AFTER UPDATE
    ON issue
    FOR EACH ROW
BEGIN
    DECLARE current_stock INT;

    -- 当领取状态从非1变为1(确认成功)时执行出库操作
    IF NEW.status = 1 AND (OLD.status IS NULL OR OLD.status != 1) THEN
        -- 检查库存是否足够
        SELECT stock INTO current_stock FROM book WHERE id = NEW.book_id;

        IF current_stock >= NEW.issue_quantity THEN
            -- 更新教材库存数量（减少出库数量）
            UPDATE book
            SET stock       = stock - NEW.issue_quantity,
                update_time = CURRENT_TIMESTAMP
            WHERE id = NEW.book_id;
        ELSE
            -- 如果库存不足，抛出错误并回滚事务
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = '库存不足，无法完成出库操作';
        END IF;
    END IF;
END//
DELIMITER ;

--  教材统计存储过程(根据时间段进行统计)
DELIMITER //
CREATE PROCEDURE get_textbook_statistics(
    IN p_start_date DATE,
    IN p_end_date DATE,
    IN p_book_id BIGINT
)
BEGIN
    -- 统计指定时间段内教材的订购、入库和发放数量
    -- 发放数量只统计状态为1(确认成功)的记录
    SELECT b.id                                                                        AS book_id,
           b.book_name                                                                 as bookName,
           b.isbn                                                                      as isbn,
           b.id                                                                        as bookId,
           IFNULL(SUM(bo.order_quantity), 0)                                           AS total_ordered,
           IFNULL(SUM(i.in_quantity), 0)                                               AS total_inbound,
           IFNULL(SUM(CASE WHEN iss.status = 1 THEN iss.issue_quantity ELSE 0 END), 0) AS total_issued,
           b.stock                                                                     AS current_stock
    FROM book b
             LEFT JOIN orders bo ON b.id = bo.book_id
        AND (p_start_date IS NULL OR bo.order_date >= p_start_date)
        AND (p_end_date IS NULL OR bo.order_date <= p_end_date)
             LEFT JOIN inbound i ON b.id = i.book_id
        AND (p_start_date IS NULL OR i.in_date >= p_start_date)
        AND (p_end_date IS NULL OR i.in_date <= p_end_date)
             LEFT JOIN issue iss ON b.id = iss.book_id
        AND (p_start_date IS NULL OR iss.issue_date >= p_start_date)
        AND (p_end_date IS NULL OR iss.issue_date <= p_end_date)
    WHERE (p_book_id IS NULL OR b.id = p_book_id)
    GROUP BY b.id, b.book_name, b.isbn, b.stock;
END//
DELIMITER ;

--  执行触发器的调用
-- 统计所有教材在所有时间段的统计数据
CALL get_textbook_statistics(NULL, NULL, NULL);
-- 统计指定时间范围内的所有教材
CALL get_textbook_statistics('2023-01-01', '2023-12-31', NULL);
-- 统计指定教材在所有时间段的统计数据
CALL get_textbook_statistics(NULL, NULL, 123);
-- 统计指定教材在指定时间范围内的数据
CALL get_textbook_statistics('2023-01-01', '2023-12-31', 123);