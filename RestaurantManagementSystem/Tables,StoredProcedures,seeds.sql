CREATE DATABASE RestaurantDB;
GO
USE RestaurantDB;
GO

CREATE TABLE Users (
    UserID INT PRIMARY KEY IDENTITY(1,1),
    Username NVARCHAR(50) NOT NULL UNIQUE,
    PasswordHash NVARCHAR(64) NOT NULL, 
    Role NVARCHAR(20) NOT NULL CHECK (Role IN ('Admin', 'Waiter')),
    CreatedAt DATETIME DEFAULT GETDATE()
);

CREATE TABLE MenuItems (
       ItemID INT PRIMARY KEY IDENTITY(1,1),
	   Name NVARCHAR(100) NOT NULL,
	   Price DECIMAL(10, 2) NOT NULL CHECK (Price > 0),
	   Category NVARCHAR(50),
	   IsAvailable BIT DEFAULT 1 
);

CREATE TABLE Orders (
       OrderID INT PRIMARY KEY IDENTITY(1,1),
	   UserID INT NOT NULL,
	   TableNumber INT NOT NULL,
	   OrderDate DATETIME DEFAULT GETDATE(),
	   TotalAmount DECIMAL(10, 2) DEFAULT 0.00,
	   Status NVARCHAR(20) DEFAULT 'Pending' CHECK (Status IN ('Pending', 'Paid', 'Cancelled')),
	   FOREIGN KEY (UserID) REFERENCES Users(UserID)

);

CREATE TABLE OrderDetails (
       DetailID INT PRIMARY KEY IDENTITY(1,1),
	   OrderID INT NOT NULL,
	   ItemID INT NOT NULL,
	   Quantity INT NOT NULL CHECK (Quantity > 0),
	   SubTotal DECIMAL (10,2) NOT NULL,
	   FOREIGN KEY (OrderID) REFERENCES Orders(OrderID),
	   FOREIGN KEY (ItemID) REFERENCES MenuItems(ItemID)

);


-- Procs

CREATE PROCEDURE sp_CreateUser
    @Username NVARCHAR(50),
    @PlainPassword NVARCHAR(50),
    @Role NVARCHAR(20)
AS
BEGIN
    DECLARE @HashedPassword NVARCHAR(64);
    
    
    -- Stili '2' ne CONVERT e kthen ne format hex pa '0x' perpara
    SET @HashedPassword = CONVERT(NVARCHAR(64), HASHBYTES('SHA2_256', @PlainPassword), 2);

    INSERT INTO Users (Username, PasswordHash, Role)
    VALUES (@Username, @HashedPassword, @Role);
END;
GO

-- Login
CREATE PROCEDURE sp_LoginUser
    @Username NVARCHAR(50),
    @PlainPassword NVARCHAR(50)
AS
BEGIN
    DECLARE @InputHash NVARCHAR(64);
    
    SET @InputHash = CONVERT(NVARCHAR(64), HASHBYTES('SHA2_256', @PlainPassword), 2);

    -- E krahasojme me ate ne tabel
    SELECT UserID, Username, Role 
    FROM Users 
    WHERE Username = @Username AND PasswordHash = @InputHash;
END;
GO

-- Add Product
CREATE PROCEDURE sp_AddMenuItem
       @Name NVARCHAR(100),
	   @Price DECIMAL (10,2),
	   @Category NVARCHAR(50)
AS
BEGIN
     INSERT INTO MenuItems (Name, Price, Category)
	 VALUES (@Name, @Price, @Category)
END;
GO

-- Read Products
CREATE PROCEDURE sp_GetAllMenuItems
AS
BEGIN
    SELECT * FROM MenuItems WHERE IsAvailable = 1;
END;
GO

-- Update Product
CREATE PROCEDURE sp_UpdateMenuItem
       @ItemID INT,
	   @Name NVARCHAR(100),
	   @Price DECIMAL(10,2),
	   @Category NVARCHAR(50)
AS
BEGIN
      UPDATE MenuItems
	  Set Name = @Name, Price = @Price, Category = @Category
	  WHERE ItemID = @ItemID;
END;
GO

-- Delete Product
CREATE PROCEDURE sp_DeleteMenuItem
       @ItemID INT
AS
BEGIN
      UPDATE MenuItems SET IsAvailable = 0 WHERE ItemID = @ItemID;
END;
GO

-- Get Menu Item By ID
CREATE PROCEDURE sp_GetMenuItemById
       @ItemID INT
AS
BEGIN
      SELECT * FROM MenuItems WHERE ItemID = @ItemID;
END;
GO

-- Create New order   (returns new created id)
CREATE PROCEDURE sp_CreateOrder
       @UserID INT,
	   @TableNumber INT,
	   @NewOrderID INT OUTPUT -- returns the id in Java
AS
BEGIN
      INSERT INTO Orders(UserID, TableNumber, Status)
	  VALUES (@UserID, @TableNumber, 'Pending');

	  SET @NewOrderID = SCOPE_IDENTITY();
END;
GO

-- Create Order Detail
CREATE PROCEDURE sp_AddOrderDetail
       @OrderID INT,
	   @ItemID INT,
	   @Quantity INT
AS
BEGIN
      DECLARE @Price DECIMAL(10,2);

	  -- Get Actual price of the product
	  SELECT @Price = Price FROM MenuItems WHERE ItemID = @ItemID;

	  -- Add on details
	  INSERT INTO OrderDetails (OrderID, ItemID, Quantity, SubTotal)
	  VALUES (@OrderID, @ItemID, @Quantity, (@Price * @Quantity));

	  -- Update fature total in Orders
	  UPDATE Orders
	  SET TotalAmount = TotalAmount + (@Price * @Quantity)
	  WHERE OrderID = @OrderID;
END;
GO

CREATE PROCEDURE sp_GetAllOrders
AS
BEGIN
    SELECT O.OrderID, U.Username, O.TableNumber, O.TotalAmount, O.Status, O.OrderDate
    FROM Orders O
    JOIN Users U ON O.UserID = U.UserID
    ORDER BY O.OrderDate DESC;
END;
GO

CREATE PROCEDURE sp_GetOrderDetails
    @OrderID INT
AS
BEGIN
    SELECT OD.DetailID, M.Name, OD.Quantity, M.Price, OD.SubTotal
    FROM OrderDetails OD
    JOIN MenuItems M ON OD.ItemID = M.ItemID
    WHERE OD.OrderID = @OrderID;
END;
GO

CREATE PROCEDURE sp_CompleteOrder
    @OrderID INT
AS
BEGIN
    UPDATE Orders SET Status = 'Paid' WHERE OrderID = @OrderID;
END;
GO




-- seed and tests

EXEC sp_CreateUser 'admin', 'admin123', 'Admin';
EXEC sp_CreateUser 'waiter', 'waiter123', 'Waiter';

EXEC sp_LoginUser 'admin', 'admin123';
EXEC sp_LoginUser 'waiter', 'waiter123';

EXEC sp_LoginUser 'admin', 'adminnnnn1235';

SELECT * FROM Users
SELECT * FROM Orders
SELECT * FROM OrderDetails
SELECT * FROM MenuItems


-- Insert Data
-- Shto Ushqime (Pica dhe Pasta)
INSERT INTO MenuItems (Name, Price, Category, IsAvailable) VALUES ('Pizza Margarita', 5.50, 'Ushqim', 1);
INSERT INTO MenuItems (Name, Price, Category, IsAvailable) VALUES ('Pizza Pepperoni', 7.00, 'Ushqim', 1);
INSERT INTO MenuItems (Name, Price, Category, IsAvailable) VALUES ('Pasta Carbonara', 6.50, 'Ushqim', 1);
INSERT INTO MenuItems (Name, Price, Category, IsAvailable) VALUES ('Sallatë Cezar', 4.50, 'Ushqim', 1);
INSERT INTO MenuItems (Name, Price, Category, IsAvailable) VALUES ('Burger Klasik', 5.00, 'Ushqim', 1);

-- Shto Pije
INSERT INTO MenuItems (Name, Price, Category, IsAvailable) VALUES ('Coca Cola', 1.50, 'Pije', 1);
INSERT INTO MenuItems (Name, Price, Category, IsAvailable) VALUES ('Ujë Natyral 0.5L', 1.00, 'Pije', 1);
INSERT INTO MenuItems (Name, Price, Category, IsAvailable) VALUES ('Lëng Portokalli', 2.50, 'Pije', 1);
INSERT INTO MenuItems (Name, Price, Category, IsAvailable) VALUES ('Kafe Ekspreso', 1.00, 'Pije', 1);
INSERT INTO MenuItems (Name, Price, Category, IsAvailable) VALUES ('Makiato e Madhe', 1.50, 'Pije', 1);
	   



