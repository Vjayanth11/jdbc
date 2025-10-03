SELECT c.CustomerID, c.FullName, SUM(od.Price * od.Quantity) AS TotalSpent,
       COUNT(DISTINCT p.CategoryID) AS CategoryCount
FROM Customers c
JOIN Orders o ON c.CustomerID = o.CustomerID
JOIN OrderDetails od ON o.OrderID = od.OrderID
JOIN Products p ON od.ProductID = p.ProductID
WHERE o.OrderDate >= DATE_SUB(NOW(), INTERVAL 6 MONTH)
GROUP BY c.CustomerID, c.FullName
HAVING CategoryCount >= 3
ORDER BY TotalSpent DESC
LIMIT 3;