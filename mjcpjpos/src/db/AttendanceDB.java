package db;

import model.Attendance;
import java.sql.*;

// ATTENDANCE 테이블 처리 — 화면 3(POS)에서는 삽입 · 수정 · 삭제
// (조회·수정·삭제 화면은 화면 6 StaffManageWin)
public class AttendanceDB {

    // [조회] 오늘 이 직원의 근태 기록 (없으면 null)
    public Attendance findToday(int staffId) throws SQLException {
        String sql = "SELECT * FROM ATTENDANCE WHERE STAFF_ID = ? AND WORK_DATE = CURDATE()";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, staffId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Attendance(rs.getInt("ATTEND_ID"), rs.getInt("STAFF_ID"),
                            rs.getString("WORK_DATE"),
                            rs.getInt("IN_HOUR"), rs.getInt("IN_MIN"), rs.getInt("IN_SEC"),
                            (Integer) rs.getObject("OUT_HOUR"), (Integer) rs.getObject("OUT_MIN"),
                            (Integer) rs.getObject("OUT_SEC"), rs.getInt("WORK_MINUTES"));
                }
            }
        }
        return null;
    }

    // [삽입] 출근 — 오늘 날짜로 한 행을 만들고 출근 시·분·초 저장
    public void insertClockIn(int staffId, int hour, int min, int sec) throws SQLException {
        String sql = "INSERT INTO ATTENDANCE (STAFF_ID, WORK_DATE, IN_HOUR, IN_MIN, IN_SEC, WORK_MINUTES) "
                   + "VALUES (?, CURDATE(), ?, ?, ?, 0)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, staffId);
            pstmt.setInt(2, hour);
            pstmt.setInt(3, min);
            pstmt.setInt(4, sec);
            pstmt.executeUpdate();
        }
    }

    // [수정] 퇴근 — 퇴근 시·분·초와 근무 시간(분) 저장
    public void updateClockOut(int attendId, int hour, int min, int sec, int workMinutes) throws SQLException {
        String sql = "UPDATE ATTENDANCE SET OUT_HOUR = ?, OUT_MIN = ?, OUT_SEC = ?, WORK_MINUTES = ? "
                   + "WHERE ATTEND_ID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, hour);
            pstmt.setInt(2, min);
            pstmt.setInt(3, sec);
            pstmt.setInt(4, workMinutes);
            pstmt.setInt(5, attendId);
            pstmt.executeUpdate();
        }
    }

    // [삭제] 오늘 잘못 누른 출퇴근 기록 삭제 → 지운 행 수를 돌려줌
    public int deleteToday(int staffId) throws SQLException {
        String sql = "DELETE FROM ATTENDANCE WHERE STAFF_ID = ? AND WORK_DATE = CURDATE()";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, staffId);
            return pstmt.executeUpdate();
        }
    }

    // 근무 시간(분) 계산
    // (퇴근 시×3600 + 분×60 + 초) − (출근 시×3600 + 분×60 + 초) 를 60으로 나눈다
    public static int calcWorkMinutes(int inH, int inM, int inS, int outH, int outM, int outS) {
        int inTotal = inH * 3600 + inM * 60 + inS;
        int outTotal = outH * 3600 + outM * 60 + outS;
        if (outTotal < inTotal) outTotal += 24 * 3600;   // 자정을 넘겨 퇴근한 경우
        return (outTotal - inTotal) / 60;
    }
}
