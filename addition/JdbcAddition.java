package addition;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.Scanner;

public class JdbcAddition {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            // 1. Load the MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // 2. Connect to the MySQL server
            System.out.println("Connecting to MySQL Database...");
            conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/",  "root", "root");
            System.out.println("connected to data base");
            
            // 3. Setup Database and Table
            Statement stmt = conn.createStatement();
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS math_db");
            stmt.executeUpdate("USE math_db");
            
            String createTableSql = "CREATE TABLE IF NOT EXISTS calculations ("
                                  + "id INT AUTO_INCREMENT PRIMARY KEY, "
                                  + "num1 INT, "
                                  + "num2 INT, "
                                  + "operation VARCHAR(20), "
                                  + "result DOUBLE"
                                  + ")";
            stmt.executeUpdate(createTableSql);
            stmt.close();
            System.out.println("Database and Table ready!\n");
            
            // 4. Ask the user for numbers
            System.out.print("Enter first number: ");
            int num1 = scanner.nextInt();
            
            System.out.print("Enter second number: ");
            int num2 = scanner.nextInt();
            
            // 5. Calculate the result in Java
            double result = 0;
            String operation = "";
            System.out.println("1. Addition");
            System.out.println("2. Subtraction");
            System.out.println("3. Multiplication");
            System.out.println("4. Division");

            System.out.print("Enter your choice: ");
            int choice = scanner.nextInt();

            switch (choice) {

                case 1:
                    result = num1 + num2;
                    operation = "Addition";
                    break;

                case 2:
                    result = num1 - num2;
                    operation = "Subtraction";
                    break;

                case 3:
                    result = num1 * num2;
                    operation = "Multiplication";
                    break;

                case 4:
                    if (num2 == 0) {
                        System.out.println("Cannot divide by zero!");
                        return;
                    }
                    result = (double) num1 / num2;
                    operation = "Division";
                    break;

                default:
                    System.out.println("Invalid Choice!");
                    return;
            }
            
            // 6. Save the numbers and the result into the database
            String insertSql = "INSERT INTO calculations (num1, num2,operation, result) VALUES (?, ?, ?, ?)";
            pstmt = conn.prepareStatement(insertSql);
            pstmt.setInt(1, num1);
            pstmt.setInt(2, num2);
            pstmt.setString(3, operation);
            pstmt.setDouble(4, result);
            
            int rowsAffected = pstmt.executeUpdate();
            
            // 7. Display the outcome
            if (rowsAffected > 0) {
                System.out.println("///////");
                System.out.println("Success! The calculation was stored in the database.");
                System.out.println("Operation: " + operation);
                System.out.println("Result: " + result);
                System.out.println("Result saved in database!");
                System.out.println("///////");
            } else {
                System.out.println("Failed to store the result.");
            }

        } catch (Exception e) {
            System.err.println("Error occurred: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // 8. Clean up resources
            try {
                if (pstmt != null) pstmt.close();
                if (conn != null) conn.close();
                scanner.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }
}
