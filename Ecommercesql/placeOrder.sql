DROP PROCEDURE IF EXISTS PlaceOrder;
DELIMITER $$

CREATE PROCEDURE PlaceOrder(
    IN p_CustomerID INT,
    IN p_ProductID INT,
    IN p_Quantity INT,
    IN p_PaymentMethod VARCHAR(50)
)
BEGIN
    DECLARE stockLeft INT;
    DECLARE orderId INT;

    -- check stock
    SELECT Stock INTO stockLeft FROM Products WHERE ProductID = p_ProductID;

    IF stockLeft < p_Quantity THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Insufficient Stock';
    ELSE
        -- insert order
        INSERT INTO Orders(CustomerID, PaymentMethod)
        VALUES (p_CustomerID, p_PaymentMethod);

        SET orderId = LAST_INSERT_ID();

        -- insert order details
        INSERT INTO OrderDetails(OrderID, ProductID, Quantity, Price)
        VALUES (orderId, p_ProductID, p_Quantity,
                (SELECT Price FROM Products WHERE ProductID = p_ProductID));

        -- update stock
        UPDATE Products SET Stock = Stock - p_Quantity WHERE ProductID = p_ProductID;

        -- ✅ return OrderID as resultset
        SELECT orderId AS OrderID;
    END IF;
END$$
DELIMITER ;
