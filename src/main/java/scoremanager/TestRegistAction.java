package scoremanager;

import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import bean.School;
import bean.Subject;
import bean.Teacher;
import dao.ClassNumDao;
import dao.StudentDao;
import dao.SubjectDao;
import tool.Action;

public class TestRegistAction extends Action {

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        // 1. ログインチェック
        Teacher teacher = (Teacher) request.getSession().getAttribute("user");
        if (teacher == null) {
            request.getRequestDispatcher("/scoremanager/main/login.jsp").forward(request, response);
            return;
        }

        School school = teacher.getSchool();

        // 2. 各種Daoからプルダウンデータを取得
        ClassNumDao classNumDao = new ClassNumDao();
        SubjectDao subjectDao = new SubjectDao();
        StudentDao studentDao = new StudentDao();

        List<String> classList = classNumDao.filter(school);
        List<Subject> subjectList = subjectDao.filter(school);
        List<Integer> entYearSet = studentDao.filterEntYear(school);

        // 3. リクエスト属性にセット
        request.setAttribute("class_num_set", classList);
        request.setAttribute("subject_list", subjectList);
        request.setAttribute("ent_year_set", entYearSet);
        
        // パラメータが飛んできていれば値を保持
        request.setAttribute("student_no", request.getParameter("student_no"));

        // 4. JSPへフォワード
        request.getRequestDispatcher("/scoremanager/main/test_regist.jsp").forward(request, response);
    }
}