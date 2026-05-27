package scoremanager;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import bean.Student;
import bean.Teacher;
import bean.TestListStudent;
import dao.StudentDao;
import dao.TestListStudentDao;
import tool.Action;

public class TestListStudentExecuteAction extends Action {

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {

        // セッションからログイン中の教員情報を取得する
        HttpSession session = request.getSession();
        Teacher teacher = (Teacher) session.getAttribute("user");

        // 未ログイン状態である場合はログイン画面へ移動
        if (teacher == null) {
            request.getRequestDispatcher("/scoremanager/main/login.jsp").forward(request, response);
            return;
        }

        // 画面の入力フォームから送信された学生番号パラメータを受け取る
        String studentNo = request.getParameter("studentNo");

        try {
            // 1. 未入力チェック処理（JSP側でのバリデーション要求に準拠する）
            if (studentNo == null || studentNo.trim().isEmpty()) {
                // 科目情報登録の仕様に完全に適合させ、errorCd変数に入力催促メッセージを設定する
                request.setAttribute("errorCd", "学生番号を入力してください");
                
                // 検索画面へ差し戻すためにフォワード処理を行う
                request.getRequestDispatcher("/scoremanager/main/test_list.jsp").forward(request, response);
                return;
            }

            // 未入力でない場合は学生データアクセスオブジェクトを初期化し存在を確認する
            StudentDao sDao = new StudentDao();
            Student student = sDao.get(studentNo);

            // 2. 存在チェック処理（ユースケース仕様書の定義に準拠する）
            if (student == null) {
                // 該当データが存在しない場合のエラーメッセージを入力欄個別の警告変数（errorCd）に設定する
                request.setAttribute("errorCd", "学生情報が存在しませんでした");
                
                // 入力された不正な学生番号をフォームに保持させるために属性へ再設定する
                request.setAttribute("studentNo", studentNo);
                
                // 検索画面へ差し戻すためにフォワード処理を行う
                request.getRequestDispatcher("/scoremanager/main/test_list.jsp").forward(request, response);
                return;
            }

            // 学生が存在する場合のみ、結果表示用JSPで必要となる科目横断の成績一覧を取得する
            TestListStudentDao dao = new TestListStudentDao();
            List<TestListStudent> list = dao.filter(student);
            
            // 科目ごとの合計点を格納するための連想配列を用意する
            Map<String, Integer> sumMap = new LinkedHashMap<>();
            // 科目ごとのテスト実施回数を格納するための連想配列を用意する
            Map<String, Integer> countMap = new LinkedHashMap<>();

            // 取得した成績リストをループ処理し科目ごとの合計点と回数を集計する
            for (TestListStudent t : list) {
                String subjectName = t.getSubjectName();
                sumMap.put(subjectName, sumMap.getOrDefault(subjectName, 0) + t.getPoint());
                countMap.put(subjectName, countMap.getOrDefault(subjectName, 0) + 1);
            }

            // 計算した平均点を格納するための連想配列を用意する
            Map<String, String> avgMap = new LinkedHashMap<>();
            // 集計した科目名の一覧をもとにループ処理を行う
            for (String subjectName : countMap.keySet()) {
                int count = countMap.get(subjectName);
                // テストの実施回数が2回以上ある科目のみ平均点の計算対象とする
                if (count > 1) {
                    double avg = (double) sumMap.get(subjectName) / count;
                    // 計算結果を小数点第1位までの文字列にフォーマットして格納する
                    avgMap.put(subjectName, String.format("%.1f", avg));
                }
            }
            
            // 計算した平均点データをJSPへ渡すためにリクエスト属性へ設定する
            request.setAttribute("avg_map", avgMap);
            // 取得した学生エンティティをリクエスト属性に設定する
            request.setAttribute("student", student);
            // 取得した成績リストをリクエスト属性に設定する
            request.setAttribute("list", list);
            // 入力された正しい学生番号をリクエスト属性に設定する
            request.setAttribute("studentNo", studentNo);

        } catch (Exception e) {
            // 処理中に例外が発生した場合はスタックトレースを出力しシステムエラーメッセージを設定する
            e.printStackTrace();
            request.setAttribute("error", "システムエラーが発生しました");
        }

        // 学生が存在し正常に成績データが抽出できた場合のみ、結果を表示するJSPファイルへフォワードを行う
        request.getRequestDispatcher("/scoremanager/main/test_list_student.jsp").forward(request, response);
    }
}