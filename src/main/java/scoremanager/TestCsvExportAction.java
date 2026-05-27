package scoremanager;

import java.io.PrintWriter;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import bean.School;
import bean.Test;
import dao.TestDao;
import tool.Action;

public class TestCsvExportAction extends Action {

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {

        HttpSession session = request.getSession();
        School school = (School) session.getAttribute("school");

        // ▼ 検索条件
        String entYear = request.getParameter("ent_year");
        String classNum = request.getParameter("class_num");
        String subjectCd = request.getParameter("subject_cd");
        String num = request.getParameter("num");
        String studentNo = request.getParameter("student_no");

        // ▼ 成績一覧取得
        TestDao dao = new TestDao();
        List<Test> list = dao.filter(
            school,
            entYear,
            classNum,
            subjectCd,
            num,
            studentNo
        );

        // ▼ CSV ダウンロード設定（Excel で文字化けしない Shift_JIS）
        response.setContentType("text/csv; charset=Shift_JIS");
        response.setHeader("Content-Disposition", "attachment; filename=\"score_list.csv\"");

        PrintWriter out = response.getWriter();

        // ▼ ヘッダー
        out.println("学生番号,氏名,科目,回数,点数");

        // ▼ データ行
        for (Test t : list) {
            out.printf(
                "%s,%s,%s,%d,%d%n",
                t.getStudent().getNo(),
                t.getStudent().getName(),
                t.getSubject().getCd(),
                t.getNo(),
                t.getPoint()
            );
        }

        out.flush();
    }
}
