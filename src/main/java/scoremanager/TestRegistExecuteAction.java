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
        
        // セッションからログイン中の教員情報を取得する
        Teacher teacher = (Teacher) request.getSession().getAttribute("user");
        
        // 未ログイン状態である場合はログイン画面へ強制的に遷移させる
        if (teacher == null) {
            request.getRequestDispatcher("/scoremanager/main/login.jsp").forward(request, response);
            return;
        }
        
        // 教員の所属する学校情報を取得する
        School school = teacher.getSchool();

        // 画面の入力フォームやプルダウンから送信された各種パラメータを受け取る
        String entYearStr = request.getParameter("ent_year");
        String classNum = request.getParameter("class_num");
        String subjectCd = request.getParameter("subject_cd");
        String numStr = request.getParameter("num");
        String studentNo = request.getParameter("student_no");

        // 文字列の前後にある余分な空白文字をトリム処理で除去する
        if (studentNo != null) studentNo = studentNo.trim();
        if (classNum != null) classNum = classNum.trim();
        if (subjectCd != null) subjectCd = subjectCd.trim();

        // データベースアクセス用の各種データアクセスオブジェクトを初期化する
        ClassNumDao classNumDao = new ClassNumDao();
        SubjectDao subjectDao = new SubjectDao();
        StudentDao studentDao = new StudentDao();
        
        // 画面の検索プルダウンを再構築するために必要なデータ群をリクエスト属性に設定する
        request.setAttribute("class_num_set", classNumDao.filter(school));
        request.setAttribute("subject_list", subjectDao.filter(school));
        request.setAttribute("ent_year_set", studentDao.filterEntYear(school));

        // 必須の選択項目である科目コードとテスト回数が未選択の場合はエラーを返す
        if (subjectCd == null || subjectCd.isEmpty() || numStr == null || numStr.isEmpty()) {
            request.setAttribute("error", "科目と回数を選択してください");
            request.getRequestDispatcher("/scoremanager/main/test_regist.jsp").forward(request, response);
            return;
        }

        // テストの回数を数値型に変換し科目コードに該当する科目エンティティをデータベースから取得する
        int num = Integer.parseInt(numStr);
        Subject subject = subjectDao.get(subjectCd, school);

        // 指定された科目データがデータベースに存在しない場合は例外発生を防ぐために処理を遮断する
        if (subject == null) {
            request.setAttribute("error", "指定された科目データが存在しません（科目コード: " + subjectCd + "）");
            setAttributes(request, entYearStr, classNum, subjectCd, num, studentNo, null);
            request.getRequestDispatcher("/scoremanager/main/test_regist.jsp").forward(request, response);
            return;
        }

        // 検索に該当した学生たちを格納するためのリストを用意する
        List<Student> studentList = new ArrayList<>();

        // 学生番号が単体で指定されている場合は、その特定の学生のみを検索する
        if (studentNo != null && !studentNo.isEmpty()) {
            Student student = studentDao.get(studentNo);
            
            // 学生が存在し、かつログイン中教員と同じ学校の所属である場合のみリストに追加する
            if (student != null && student.getSchool().getCd().trim().equals(school.getCd().trim())) {
                studentList.add(student);
            } else {
                request.setAttribute("error", "学生番号（" + studentNo + "）は見つかりませんでした。");
            }
        // 学生番号の指定がなく、入学年度とクラスの両方が指定されている場合は条件で集団検索を行う
        } else if (entYearStr != null && !entYearStr.isEmpty() && classNum != null && !classNum.isEmpty()) {
            int entYear = Integer.parseInt(entYearStr);
            
            // 卒業生を除外するために在学フラグを偽として学生データの一覧をフィルタリング取得する
            studentList = studentDao.filter(school, entYear, classNum, false); 
            if (studentList.isEmpty()) {
                request.setAttribute("error", "条件に一致する学生が存在しません。");
            }
        // どちらの検索条件も満たされていない場合は入力を促すエラーを出す
        } else {
            request.setAttribute("error", "入学年度とクラス、または学生番号を入力してください。");
        }

        // 成績データの操作用オブジェクトを用意し対象学生一覧に紐づく既存の得点または新規登録枠の一覧を取得する
        TestDao testDao = new TestDao();
        List<Test> testList = new ArrayList<>();
        if (!studentList.isEmpty()) {
            testList = testDao.list(studentList, subject, school, num);
        }

        // 画面側から登録ボタンが押下され、かつ編集対象の成績データ一覧が正常に生成されている場合に保存処理を実行する
        if (request.getParameter("regist") != null && !testList.isEmpty()) {
            for (Test currentTest : testList) {
                
                // 学生ごとの入力点数パラメータを学生番号をキーにして動的に取得する
                String pointStr = request.getParameter("point_" + currentTest.getStudent().getNo());
                if (pointStr != null && !pointStr.isEmpty()) {
                    try {
                        int point = Integer.parseInt(pointStr);
                        
                        // 入力された点数が正常な範囲内である0点から100点の間であるかを検証する
                        if (point >= 0 && point <= 100) {
                            currentTest.setPoint(point);
                        } else {
                            request.setAttribute("error", "点数は0〜100の間で入力してください。");
                            setAttributes(request, entYearStr, classNum, subjectCd, num, studentNo, testList);
                            request.getRequestDispatcher("/scoremanager/main/test_regist.jsp").forward(request, response);
                            return;
                        }
                    } catch (NumberFormatException e) {
                        // 文字列が数値に変換できない不正な値であった場合は入力を差し戻す
                        request.setAttribute("error", "点数には正しい数値を入力してください。");
                        setAttributes(request, entYearStr, classNum, subjectCd, num, studentNo, testList);
                        request.getRequestDispatcher("/scoremanager/main/test_regist.jsp").forward(request, response);
                        return;
                    }
                }
            }
            
            // 検証がすべて完了した成績リストを一括でデータベースへ保存または更新登録する
            testDao.save(testList);
            
            // 登録完了画面用のJSPへフォワードを行って処理を終了する
            request.getRequestDispatcher("/scoremanager/main/test_regist_done.jsp").forward(request, response);
            return;
        }

        // 初期表示時、または通常の検索実行時は現在の選択状態と取得したリストをリクエストに設定して入力画面へ進む
        setAttributes(request, entYearStr, classNum, subjectCd, num, studentNo, testList);
        request.getRequestDispatcher("/scoremanager/main/test_regist.jsp").forward(request, response);
    }

    // 画面側のフォーム部品に現在の検索選択値を保持させて再描画するためのユーティリティメソッド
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