package model;

// ATTENDANCE 테이블 한 행 (직원 1명의 하루 출퇴근 기록)
public class Attendance {
    private int attendId, staffId;
    private String workDate;
    private int inHour, inMin, inSec;
    private Integer outHour, outMin, outSec;   // 퇴근 전에는 null
    private int workMinutes;

    public Attendance(int attendId, int staffId, String workDate, int inHour, int inMin, int inSec,
                      Integer outHour, Integer outMin, Integer outSec, int workMinutes) {
        this.attendId = attendId;
        this.staffId = staffId;
        this.workDate = workDate;
        this.inHour = inHour;
        this.inMin = inMin;
        this.inSec = inSec;
        this.outHour = outHour;
        this.outMin = outMin;
        this.outSec = outSec;
        this.workMinutes = workMinutes;
    }

    public int getAttendId() { return attendId; }
    public int getStaffId() { return staffId; }
    public String getWorkDate() { return workDate; }
    public int getInHour() { return inHour; }
    public int getInMin() { return inMin; }
    public int getInSec() { return inSec; }
    public Integer getOutHour() { return outHour; }
    public Integer getOutMin() { return outMin; }
    public Integer getOutSec() { return outSec; }
    public int getWorkMinutes() { return workMinutes; }

    // 퇴근 기록이 있는지
    public boolean hasClockOut() { return outHour != null; }
}
