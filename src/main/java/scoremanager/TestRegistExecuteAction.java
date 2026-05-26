package scoremanager;

import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import bean.School;
import bean.Student;
import bean.Subject;
import bean.Teacher;
import bean.Test;
import dao.ClassNumDao;
import dao.StudentDao;
import dao.SubjectDao;
import dao.TestDao;
import tool.Action;

public class TestRegistExecuteAction extends Action {

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        Teacher teacher = (Teacher) request.getSession().getAttribute("user");
        if (teacher == null) {
            request.getRequestDispatcher("/scoremanager/main/login.jsp").forward(request, response);
            return;
        }
        School school = teacher.getSchool();

        // パラメータ取得と空白除去
        String entYearStr = request.getParameter("ent_year");
        String classNum = request.getParameter("class_num");
        String subjectCd = request.getParameter("subject_cd");
        String numStr = request.getParameter("num");
        String studentNo = request.getParameter("student_no");

        if (studentNo != null) studentNo = studentNo.trim();
        if (classNum != null) classNum = classNum.trim();
        if (subjectCd != null) subjectCd = subjectCd.trim();

        // プルダウン用データの再セット
        ClassNumDao classNumDao = new ClassNumDao();
        SubjectDao subjectDao = new SubjectDao();
        StudentDao studentDao = new StudentDao();
        
        request.setAttribute("class_num_set", classNumDao.filter(school));
        request.setAttribute("subject_list", subjectDao.filter(school));
        request.setAttribute("ent_year_set", studentDao.filterEntYear(school));

        if (subjectCd == null || subjectCd.isEmpty() || numStr == null || numStr.isEmpty()) {
            request.setAttribute("error", "科目と回数を選択してください");
            request.getRequestDispatcher("/scoremanager/main/test_regist.jsp").forward(request, response);
            return;
        }

        int num = Integer.parseInt(numStr);
        Subject subject = subjectDao.get(subjectCd, school);

        // 科目が取得できなかった場合はここで弾く（500エラー防止）
        if (subject == null) {
            request.setAttribute("error", "指定された科目データが存在しません（科目コード: " + subjectCd + "）");
            setAttributes(request, entYearStr, classNum, subjectCd, num, studentNo, null);
            request.getRequestDispatcher("/scoremanager/main/test_regist.jsp").forward(request, response);
            return;
        }

        List<Student> studentList = new ArrayList<>();

        // 学生の検索
        if (studentNo != null && !studentNo.isEmpty()) {
            Student student = studentDao.get(studentNo);
            if (student != null && student.getSchool().getCd().trim().equals(school.getCd().trim())) {
                studentList.add(student);
            } else {
                request.setAttribute("error", "学生番号（" + studentNo + "）は見つかりませんでした。");
            }
        } else if (entYearStr != null && !entYearStr.isEmpty() && classNum != null && !classNum.isEmpty()) {
            int entYear = Integer.parseInt(entYearStr);
            studentList = studentDao.filter(school, entYear, classNum, false); 
            if (studentList.isEmpty()) {
                request.setAttribute("error", "条件に一致する学生が存在しません。");
            }
        } else {
            request.setAttribute("error", "入学年度とクラス、または学生番号を入力してください。");
        }

        TestDao testDao = new TestDao();
        List<Test> testList = new ArrayList<>();
        if (!studentList.isEmpty()) {
            testList = testDao.list(studentList, subject, school, num);
        }

        // 保存処理
        if (request.getParameter("regist") != null && !testList.isEmpty()) {
            for (Test t : testList) {
                String pStr = request.getParameter("point_" + t.getStudent().getNo());
                if (pStr != null && !pStr.isEmpty()) {
                    try {
                        int point = Integer.parseInt(pStr);
                        if (point >= 0 && point <= 100) {
                            t.setPoint(point);
                        } else {
                            request.setAttribute("error", "点数は0〜100の間で入力してください。");
                            setAttributes(request, entYearStr, classNum, subjectCd, num, studentNo, testList);
                            request.getRequestDispatcher("/scoremanager/main/test_regist.jsp").forward(request, response);
                            return;
                        }
                    } catch (NumberFormatException e) {
                        request.setAttribute("error", "点数には正しい数値を入力してください。");
                        setAttributes(request, entYearStr, classNum, subjectCd, num, studentNo, testList);
                        request.getRequestDispatcher("/scoremanager/main/test_regist.jsp").forward(request, response);
                        return;
                    }
                }
            }
            testDao.save(testList);
            request.getRequestDispatcher("/scoremanager/main/test_regist_done.jsp").forward(request, response);
            return;
        }

        // JSPへの値セット
        setAttributes(request, entYearStr, classNum, subjectCd, num, studentNo, testList);
        request.getRequestDispatcher("/scoremanager/main/test_regist.jsp").forward(request, response);
    }

    private void setAttributes(HttpServletRequest request, String entYear, String classNum, 
                               String subjectCd, int num, String studentNo, List<Test> testList) {
        request.setAttribute("test_list", testList);
        request.setAttribute("ent_year", entYear);
        request.setAttribute("class_num", classNum);
        request.setAttribute("subject_cd", subjectCd);
        request.setAttribute("num", num);
        request.setAttribute("student_no", studentNo);
    }
}