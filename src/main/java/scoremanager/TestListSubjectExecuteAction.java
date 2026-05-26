package scoremanager;

import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import bean.Subject;
import bean.Teacher;
import bean.TestListSubject;
import dao.StudentDao;
import dao.SubjectDao;
import dao.TestListSubjectDao;
import tool.Action;

public class TestListSubjectExecuteAction extends Action {

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {

        HttpSession session = request.getSession();
        Teacher teacher = (Teacher) session.getAttribute("user");

        if (teacher == null) {
            request.getRequestDispatcher("/scoremanager/main/login.jsp").forward(request, response);
            return;
        }

        String entYearStr = request.getParameter("entYear");
        if (entYearStr == null) entYearStr = request.getParameter("ent_year");

        String classNum = request.getParameter("classNum");
        if (classNum == null) classNum = request.getParameter("class_num");

        String subjectCd = request.getParameter("subjectCd");
        if (subjectCd == null) subjectCd = request.getParameter("subject_cd");

        try {
            if (entYearStr == null || entYearStr.isEmpty() || subjectCd == null || subjectCd.isEmpty()) {
                request.setAttribute("error", "必須項目（年度、クラス、科目）を選択してください");
                
                // 検索画面に戻る際、プルダウンが崩れないよう動的データを再セットします
                StudentDao sDao = new StudentDao();
                request.setAttribute("ent_year_set", sDao.filterEntYear(teacher.getSchool()));
                
                request.getRequestDispatcher("/scoremanager/main/test_list.jsp").forward(request, response);
                return;
            }

            int entYear = Integer.parseInt(entYearStr);

            SubjectDao subjectDao = new SubjectDao();
            Subject subject = subjectDao.get(subjectCd.trim(), teacher.getSchool());

            if (subject != null) {
                TestListSubjectDao dao = new TestListSubjectDao();
                List<TestListSubject> list = dao.filter(entYear, classNum.trim(), subject, teacher.getSchool());

                request.setAttribute("subject", subject);
                request.setAttribute("entYear", entYear);
                request.setAttribute("classNum", classNum);
                request.setAttribute("list", list);
            } else {
                request.setAttribute("error", "科目情報が正しく取得できませんでした");
            }

        } catch (NumberFormatException e) {
            request.setAttribute("error", "入学年度の形式が不正です");
        } catch (Exception e) {
            request.setAttribute("error", e.getMessage());
        }

        request.getRequestDispatcher("/scoremanager/main/test_list_subject.jsp").forward(request, response);
    }
}