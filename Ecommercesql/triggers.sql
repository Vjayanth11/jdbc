DELIMITER $$

CREATE TRIGGER trg_after_order_insert
AFTER INSERT ON Orders
FOR EACH ROW
BEGIN
    DECLARE totalAmount DECIMAL(12,2);

    -- Insert into OrderAudit
    INSERT INTO OrderAudit (OrderID, CustomerID, OrderDate, ActionType)
    VALUES (NEW.OrderID, NEW.CustomerID, NEW.OrderDate, 'INSERT');

    -- Calculate Order Total
    SELECT SUM(Quantity * Price)
    INTO totalAmount
    FROM OrderDetails
    WHERE OrderID = NEW.OrderID;

    -- If High Value Order → Log it
    IF totalAmount > 50000 THEN
        INSERT INTO HighValueOrders (OrderID, CustomerID, TotalAmount)
        VALUES (NEW.OrderID, NEW.CustomerID, totalAmount);
    END IF;
END$$

DELIMITER ;
