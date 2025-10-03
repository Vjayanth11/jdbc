-- 1. Fetching orders in last 30 days
CREATE INDEX idx_order_date ON Orders(OrderDate);

-- 2. Searching customers by Email
CREATE UNIQUE INDEX idx_customer_email ON Customers(Email);

-- 3. Fetching products by Category
CREATE INDEX idx_product_category ON Products(CategoryID);

-- 4. Joins between Orders and OrderDetails
CREATE INDEX idx_orderdetails_orderid ON OrderDetails(OrderID);