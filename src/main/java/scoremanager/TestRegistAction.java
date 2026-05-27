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
        
        // セッションからログイン中の教員情報を取得する
        Teacher teacher = (Teacher) request.getSession().getAttribute("user");
        
        // 未ログイン状態である場合はログイン画面へ強制的に遷移させる
        if (teacher == null) {
            request.getRequestDispatcher("/scoremanager/main/login.jsp").forward(request, response);
            return;
        }

        // 教員の所属する学校情報を取得する
        School school = teacher.getSchool();

        // データベースアクセス用の各種データアクセスオブジェクトを初期化する
        ClassNumDao classNumDao = new ClassNumDao();
        SubjectDao subjectDao = new SubjectDao();
        StudentDao studentDao = new StudentDao();

        // 各種データアクセスオブジェクトを利用して、学校コードに応じたプルダウン用リストを取得する
        List<String> classList = classNumDao.filter(school);
        List<Subject> subjectList = subjectDao.filter(school);
        List<Integer> entYearSet = studentDao.filterEntYear(school);

        // 画面の検索プルダウンを構築するために必要な各種データ群をリクエスト属性に設定する
        request.setAttribute("class_num_set", classList);
        request.setAttribute("subject_list", subjectList);
        request.setAttribute("ent_year_set", entYearSet);
        
        // 画面側から学生番号パラメータが送信されている場合は入力値をそのまま保持してリクエスト属性に設定する
        request.setAttribute("student_no", request.getParameter("student_no"));

        // 成績登録入力画面用のJSPへフォワードを行う
        request.getRequestDispatcher("/scoremanager/main/test_regist.jsp").forward(request, response);
    }
}