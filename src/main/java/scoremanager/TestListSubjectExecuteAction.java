package scoremanager;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import bean.School;
import bean.Subject;
import bean.Teacher;
import bean.TestListSubject;
import dao.ClassNumDao;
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

        School school = teacher.getSchool();

        String entYearStr = request.getParameter("entYear");
        String classNum = request.getParameter("classNum");
        String subjectCd = request.getParameter("subjectCd");

        int entYear = 0;

        try {
            if (entYearStr != null && !entYearStr.isEmpty()) {
                entYear = Integer.parseInt(entYearStr);
            }

            // 未入力時のバリデーション処理
            if (entYear == 0 || classNum == null || classNum.isEmpty() || subjectCd == null || subjectCd.isEmpty()) {
                
                request.setAttribute("entYear", entYearStr);
                request.setAttribute("classNum", classNum);
                request.setAttribute("subjectCd", subjectCd);

                ClassNumDao classNumDao = new ClassNumDao();
                List<String> classNumList = classNumDao.filter(school);
                request.setAttribute("class_num_set", classNumList);

                SubjectDao subjectDao = new SubjectDao();
                List<Subject> subjectList = subjectDao.filter(school);
                request.setAttribute("subjects", subjectList);

                List<Integer> entYearList = new ArrayList<>();
                int currentYear = Calendar.getInstance().get(Calendar.YEAR);
                for (int i = currentYear - 5; i <= currentYear; i++) {
                    entYearList.add(i);
                }
                request.setAttribute("ent_year_set", entYearList);

                // 学生別タブが開くバグを防ぐため、属性名をerrorCdSubjectに変更
                request.setAttribute("errorCdSubject", "入学年度とクラスと科目を選択してください");

                request.getRequestDispatcher("/scoremanager/main/test_list.jsp").forward(request, response);
                return;
            }

            // 検索条件の主キーからSubjectオブジェクトを取得
            SubjectDao subjectDao = new SubjectDao();
            Subject subject = subjectDao.get(subjectCd, school);

            // 引数の型を適合させて成績一覧を取得
            TestListSubjectDao dao = new TestListSubjectDao();
            List<TestListSubject> list = dao.filter(entYear, classNum, subject, school);

            request.setAttribute("list", list);
            request.setAttribute("entYear", entYearStr);
            request.setAttribute("classNum", classNum);
            request.setAttribute("subject", subject);

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "システムエラーが発生しました");
        }

        request.getRequestDispatcher("/scoremanager/main/test_list_subject.jsp").forward(request, response);
    }
}