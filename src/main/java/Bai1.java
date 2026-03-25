
// Phần 1: Một số vấn đề còn tồn tại trong đoạn code bạn Junior đã viết
// 1. Khi bắt đầu transaction, bạn đã không tắt chế độ autoCommit - điều kiện để gọi rollback
//  Do đó khi lỗi xảy ra giữa dòng code, chỉ có lỗi được ném ra và giao dịch vần thực thi bình thường
//      Dẫn đến giao dịch không được hoàn tác - làm thuốc trong kho bị trừ đi mà lịch sử chưa được ghi vào

// Giải quyết vấn đề: khi bắt đầu Transaction - tiến hành tắt autocommit - gọi rollback
// trong khối catch để giao dịch có thể hoàn tác khi lỗi


import database.DataConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Bai1 {
    public static void capPhatThuoc(int medicineId, int patientId) {
        Connection conn = null;
        PreparedStatement pstmt1 = null;
        PreparedStatement pstmt2 = null;

        try {
            conn = DataConnection.getConnection();

            // Tắt auto-commit
            conn.setAutoCommit(false);

            // 1. Trừ thuốc (có kiểm tra tồn kho)
            pstmt1 = conn.prepareStatement("UPDATE Medicine_Inventory SET quantity = quantity - 1 WHERE medicine_id = ? AND quantity > 0");
            pstmt1.setInt(1, medicineId);

            int rowsUpdated = pstmt1.executeUpdate();

            if (rowsUpdated == 0) {
                throw new SQLException("Thuốc đã hết!");
            }

            // 2. Lưu lịch sử
            pstmt2 = conn.prepareStatement("INSERT INTO Prescription_History (patient_id, medicine_id, date) VALUES (?, ?, NOW())");
            pstmt2.setInt(1, patientId);
            pstmt2.setInt(2, medicineId);
            pstmt2.executeUpdate();

            // Commit nếu thành công
            conn.commit();

            System.out.println("Cấp phát thuốc thành công!");

        } catch (SQLException e) {
            try {
                if (conn != null) {
                    conn.rollback(); // rollback nếu bắt đc lỗi
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }

            System.err.println(e.getMessage());

        } finally {
            try {
                if (pstmt1 != null) pstmt1.close();
                if (pstmt2 != null) pstmt2.close();
                if (conn != null) conn.setAutoCommit(true); // set auto commit về true
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public static void main(String[] args) {
        capPhatThuoc(2, 1);
        capPhatThuoc(6, 1); // TH không thỏa mãn
    }
}
