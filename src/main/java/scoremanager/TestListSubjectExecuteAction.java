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
    	// セッションからログイン中の狂人情報を取得する
        HttpSession session = request.getSession();
        Teacher teacher = (Teacher) session.getAttribute("user");
        
        // 未ログイン状態である場合はログイン画面へ強制的にリダイレクトする
        if (teacher == null) {
            request.getRequestDispatcher("/scoremanager/main/login.jsp").forward(request, response);
            return;
        }

        // 画面の入力フォームやプルダウンから送信された入学年度パラメータを受け取る
        String entYearStr = request.getParameter("entYear");
        if (entYearStr == null) entYearStr = request.getParameter("ent_year");

        // 画面の入力フォームやプルダウンから送信されたクラス番号パラメータを受け取る
        String classNum = request.getParameter("classNum");
        if (classNum == null) classNum = request.getParameter("class_num");

     // 画面の入力フォームやプルダウンから送信された科目コードパラメータを受け取る
        String subjectCd = request.getParameter("subjectCd");
        if (subjectCd == null) subjectCd = request.getParameter("subject_cd");

        try {
        	// 必須の選択項目である入学年度または科目コードが未選択である場合はエラーを返す
            if (entYearStr == null || entYearStr.isEmpty() || subjectCd == null || subjectCd.isEmpty()) {
                request.setAttribute("error", "必須項目（年度、クラス、科目）を選択してください");
                
                // 検索画面に戻る際、プルダウンが崩れないよう動的データを再セットｓる
                StudentDao sDao = new StudentDao();
                request.setAttribute("ent_year_set", sDao.filterEntYear(teacher.getSchool()));
                
                request.getRequestDispatcher("/scoremanager/main/test_list.jsp").forward(request, response);
                return;
            }

            // 入学年度を数値型に変換する
            int entYear = Integer.parseInt(entYearStr);

            // 科目データアクセスオブジェクトを初期化し、科目コードに該当する科目エンティティを取得する
            SubjectDao subjectDao = new SubjectDao();
            Subject subject = subjectDao.get(subjectCd.trim(), teacher.getSchool());

            // 科目エンティティが正常に取得できた場合は、該当科目の成績一覧を抽出する
            if (subject != null) {
            	// 科目別成績参照用のデータアクセスオブジェクトを初期化して一覧を取得する。
                TestListSubjectDao dao = new TestListSubjectDao();
                List<TestListSubject> list = dao.filter(entYear, classNum.trim(), subject, teacher.getSchool());

                // 取得した結果と現在の検索条件をJSPへ引き渡すためにリクエスト属性へ格納する
                request.setAttribute("subject", subject);
                request.setAttribute("entYear", entYear);
                request.setAttribute("classNum", classNum);
                request.setAttribute("list", list);
            } else {
            	// 科目データが存在しない場合はエラーメッセージをリクエスト属性に設定する。
                request.setAttribute("error", "科目情報が正しく取得できませんでした");
            }

        } catch (NumberFormatException e) {
        	// 入学年度の文字列を数値変換する際に例外が発生した場合は、エラーメッセージを設定する
            request.setAttribute("error", "入学年度の形式が不正です");
        } catch (Exception e) {
        	// その他の予期せぬ例外が発生した場合は例外メッセージを設定する
            request.setAttribute("error", e.getMessage());
        }

        // 科目別得点参照の結果を表示するJSPファイルへフォワードを行う。
        request.getRequestDispatcher("/scoremanager/main/test_list_subject.jsp").forward(request, response);
    }
}