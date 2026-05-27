package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import bean.School;
import bean.Student;
import bean.Subject;
import bean.Test;

public class TestDao extends Dao {

    private final String baseSql = """
        SELECT
            STUDENT_NO,
            SUBJECT_CD,
            SCHOOL_CD,
            NO,
            POINT,
            CLASS_NUM
        FROM TEST
        """;

    /**
     * ▼ 1件取得
     * データベース内に空白問題による重複データ（ゴミデータ）が残っていても、
     * 点数が登録されている正しいレコード（54点など）を確実に優先して取得するよう改良しました。
     */
    public Test get(Student student, Subject subject, School school, int no) {
        Test test = null;
        String sql = baseSql + """
            WHERE TRIM(STUDENT_NO) = ?
              AND TRIM(SUBJECT_CD) = ?
              AND TRIM(SCHOOL_CD) = ?
              AND NO = ?
            """;

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, student.getNo().trim());
            ps.setString(2, subject.getCd().trim());
            ps.setString(3, school.getCd().trim());
            ps.setInt(4, no);

            try (ResultSet rs = ps.executeQuery()) {
                // ★ if ではなく while で全てのヒットデータをチェックします
                while (rs.next()) {
                    int point = rs.getInt("POINT");
                    
                    // まだデータを未取得の場合、または、新しく見つかったデータの点数が0より大きい（有効な）場合上書き
                    if (test == null || point > 0) {
                        test = new Test();
                        test.setStudent(student);
                        test.setSubject(subject);
                        test.setSchool(school);
                        test.setNo(rs.getInt("NO"));
                        test.setPoint(point);
                        String cNum = rs.getString("CLASS_NUM");
                        test.setClassNum(cNum != null ? cNum.trim() : "");
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return test;
    }

    // ▼ 全件保存（コミット・ロールバック制御）
    public boolean save(List<Test> list) {
        try (Connection con = getConnection()) {
            con.setAutoCommit(false);
            for (Test t : list) {
                if (!save(t, con)) {
                    con.rollback();
                    return false;
                }
            }
            con.commit();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // ▼ 1件保存（MERGE文による登録・更新）
    public boolean save(Test test, Connection con) {
        String sql = """
            MERGE INTO TEST(STUDENT_NO, SUBJECT_CD, SCHOOL_CD, NO, POINT, CLASS_NUM)
            KEY (STUDENT_NO, SUBJECT_CD, SCHOOL_CD, NO)
            VALUES (?, ?, ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, test.getStudent().getNo().trim());
            ps.setString(2, test.getSubject().getCd().trim());
            ps.setString(3, test.getSchool().getCd().trim());
            ps.setInt(4, test.getNo());
            ps.setInt(5, test.getPoint());
            ps.setString(6, test.getClassNum() != null ? test.getClassNum().trim() : "");
            return ps.executeUpdate() == 1;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // ▼ 成績登録画面用：学生リストをループして成績オブジェクトのリストを生成
    public List<Test> list(List<Student> students, Subject subject, School school, int num) {
        List<Test> list = new java.util.ArrayList<>();
        for (Student stu : students) {
            Test t = get(stu, subject, school, num);
            if (t == null) {
                t = new Test();
                t.setStudent(stu);
                t.setSubject(subject);
                t.setSchool(school);
                t.setClassNum(stu.getClassNum());
                t.setNo(num);
                t.setPoint(0); // データがなければ初期値0
            }
            list.add(t);
        }
        return list;
    }
    
    public List<Test> filter(
            School school,
            String entYear,
            String classNum,
            String subjectCd,
            String num,
            String studentNo
    ) throws Exception {

        List<Test> list = new ArrayList<>();

        StringBuilder sql = new StringBuilder("""
            SELECT
                t.STUDENT_NO,
                t.SUBJECT_CD,
                t.SCHOOL_CD,
                t.NO,
                t.POINT,
                t.CLASS_NUM,
                s.NAME AS STUDENT_NAME,
                sub.NAME AS SUBJECT_NAME
            FROM TEST t
            JOIN STUDENT s
              ON t.STUDENT_NO = s.NO
             AND t.SCHOOL_CD = s.SCHOOL_CD
            JOIN SUBJECT sub
              ON t.SUBJECT_CD = sub.CD
             AND t.SCHOOL_CD = sub.SCHOOL_CD
            WHERE t.SCHOOL_CD = ?
            """);

        // ▼ 動的条件追加
        if (entYear != null && !entYear.isBlank()) {
            sql.append(" AND s.ENT_YEAR = ? ");
        }
        if (classNum != null && !classNum.isBlank()) {
            sql.append(" AND s.CLASS_NUM = ? ");
        }
        if (subjectCd != null && !subjectCd.isBlank()) {
            sql.append(" AND t.SUBJECT_CD = ? ");
        }
        if (num != null && !num.isBlank()) {
            sql.append(" AND t.NO = ? ");
        }
        if (studentNo != null && !studentNo.isBlank()) {
            sql.append(" AND t.STUDENT_NO = ? ");
        }

        sql.append(" ORDER BY t.STUDENT_NO, t.NO ");

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            int idx = 1;
            ps.setString(idx++, school.getCd());

            if (entYear != null && !entYear.isBlank()) {
                ps.setString(idx++, entYear);
            }
            if (classNum != null && !classNum.isBlank()) {
                ps.setString(idx++, classNum);
            }
            if (subjectCd != null && !subjectCd.isBlank()) {
                ps.setString(idx++, subjectCd);
            }
            if (num != null && !num.isBlank()) {
                ps.setInt(idx++, Integer.parseInt(num));
            }
            if (studentNo != null && !studentNo.isBlank()) {
                ps.setString(idx++, studentNo);
            }

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Test t = new Test();

                Student stu = new Student();
                stu.setNo(rs.getString("STUDENT_NO"));
                stu.setName(rs.getString("STUDENT_NAME"));
                stu.setClassNum(rs.getString("CLASS_NUM"));

                Subject sub = new Subject();
                sub.setCd(rs.getString("SUBJECT_CD"));
                sub.setName(rs.getString("SUBJECT_NAME"));
                sub.setSchoolCd(school.getCd());

                t.setStudent(stu);
                t.setSubject(sub);
                t.setSchool(school);
                t.setNo(rs.getInt("NO"));
                t.setPoint(rs.getInt("POINT"));
                t.setClassNum(rs.getString("CLASS_NUM"));

                list.add(t);
            }
        }

        return list;
    }
    public boolean saveOrUpdate(List<Test> list) {
        try (Connection con = getConnection()) {
            con.setAutoCommit(false);

            for (Test t : list) {
                if (!saveOrUpdate(t, con)) {
                    con.rollback();
                    return false;
                }
            }

            con.commit();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    private boolean saveOrUpdate(Test test, Connection con) throws Exception {

        // 既存データチェック
        String checkSql = """
            SELECT COUNT(*) FROM TEST
            WHERE STUDENT_NO = ? AND SUBJECT_CD = ? AND SCHOOL_CD = ? AND NO = ?
        """;

        try (PreparedStatement ps = con.prepareStatement(checkSql)) {
            ps.setString(1, test.getStudent().getNo());
            ps.setString(2, test.getSubject().getCd());
            ps.setString(3, test.getSchool().getCd());
            ps.setInt(4, test.getNo());

            ResultSet rs = ps.executeQuery();
            rs.next();

            boolean exists = rs.getInt(1) > 0;

            if (exists) {
                // UPDATE
                String updateSql = """
                    UPDATE TEST SET POINT = ?
                    WHERE STUDENT_NO = ? AND SUBJECT_CD = ? AND SCHOOL_CD = ? AND NO = ?
                """;

                try (PreparedStatement ups = con.prepareStatement(updateSql)) {
                    ups.setInt(1, test.getPoint());
                    ups.setString(2, test.getStudent().getNo());
                    ups.setString(3, test.getSubject().getCd());
                    ups.setString(4, test.getSchool().getCd());
                    ups.setInt(5, test.getNo());
                    return ups.executeUpdate() == 1;
                }

            } else {
                // INSERT
                return save(test, con);
            }
        }
    }


}