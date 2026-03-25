// Phần 1: Phân tích
// - So với bài 1, thì bài nãy đã có set autocommit về false khi bắt đầu transaction
// cùng với khởi tạo và bọc lại bằng try catch
// - Nhưng trong khối catch, bắt được exception từ transaction khi giao dịch chưa thành công
//      hiện tại chỉ in ra thông báo - ngoại lệ cho người dùng  --> Thiếu rollback để undo giao dịch
//      --> khiến giao dịch cứ thế treo từ thời điểm giao dịch bị lỗi


import database.DataConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

// Phần 2: sửa & bổ sung
public class Bai2 {
    public static void paidHospitalFee(int patientId, int invoiceId, double amount) {
        Connection conn = null;
        PreparedStatement ps1 = null;
        PreparedStatement ps2 = null;

        try {
            conn = DataConnection.getConnection();

            // Tắt auto-commit
            conn.setAutoCommit(false);

            // 1. Trừ tiền ví bệnh nhân
            String sql1 = "UPDATE Patient_Wallet SET balance = balance - ? WHERE patient_id = ? AND balance >= ?";
            ps1 = conn.prepareStatement(sql1);
            ps1.setDouble(1, amount);
            ps1.setInt(2, patientId);
            ps1.setDouble(3, amount);

            int rows = ps1.executeUpdate();
            if (rows == 0) {
                throw new SQLException("Không đủ tiền trong ví!");
            }

            // 2. Cập nhật hóa đơn
            String sql2 = "UPDATE Invoices SET status = 'PAID' WHERE invoice_id = ?";
            ps2 = conn.prepareStatement(sql2);
            ps2.setInt(1, invoiceId);
            ps2.executeUpdate();

            // Commit nếu OK
            conn.commit();
            System.out.println("Thanh toán thành công!");

        } catch (SQLException e) {

            // Bổ sung rollback
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }

            System.err.println( e.getMessage());

        } finally {
            try {
                if (ps1 != null) ps1.close();
                if (ps2 != null) ps2.close();
                if (conn != null) conn.setAutoCommit(true);
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public static void main(String[] args) {
        paidHospitalFee(2, 4, 500000); // Không đủ tiền
        paidHospitalFee(2, 4, 20000); // đủ tiền

    }


}
