# Cafe POS & Loyalty System (PRG1203)

A Java console-based Point-of-Sale (POS) and Loyalty Management System designed according to the **PRG1203 Object-Oriented Programming Fundamentals** UML Class Diagram and system specification.

## Project Structure

```text
Antigravity/
├── src/
│   ├── MenuItem.java                   # Abstract base class for menu items
│   ├── Beverage.java                   # Subclass with size, ice level, and add-ons
│   ├── Pastry.java                     # Subclass with heating and gluten-free options
│   ├── Customer.java                   # Regular customer base class (protected points)
│   ├── VIPCustomer.java                # VIP subclass (percentage discount & 2x points)
│   ├── OrderItem.java                  # Line item associating MenuItem and quantity
│   ├── Order.java                      # Core order (composition + aggregation + receipt)
│   ├── Payment.java                    # Overloaded payment processing (Cash/E-Wallet/Card)
│   ├── OutOfStockException.java        # Custom checked exception for stock shortages
│   ├── InsufficientPaymentException.java # Custom checked exception for short cash
│   └── CafeSystem.java                 # Controller and console entry point (main)
├── out/                                # Compiled .class output directory
└── README.md
```

## Compile & Run

From the project root directory:

```powershell
javac -encoding UTF-8 -d out src/*.java
java -cp out CafeSystem
```

Or if using IntelliJ IDEA, mark `src` as **Sources Root** and run `CafeSystem.main()`.

## Pre-loaded Sample Data

### Sample Menu Items
- **Beverages**: `B001` Americano (RM 8.00), `B002` Caramel Latte (RM 11.50), `B003` Matcha Green Tea (RM 12.00), `B004` Chocolate Mocha (RM 12.50)
  - Size upcharge: `S` +RM 0.00, `M` +RM 2.00, `L` +RM 4.00; Add-ons: +RM 1.50 each
- **Pastries**: `P001` Butter Croissant (RM 7.50), `P002` Blueberry Muffin (RM 8.50), `P003` Almond Tart (RM 10.00), `P004` Burnt Cheesecake (RM 14.00)
  - Options: Heated +RM 1.00, Gluten-Free +RM 2.00

### Sample Customer Accounts
- **Regular**: `0123456789` (Alice Tan), `0198765432` (Bob Lim)
- **VIP Gold (15% off, 2x points)**: `0112233445` (Chloe Wong)
- **VIP Platinum (20% off, 2x points)**: `0187654321` (Daniel Lee)
