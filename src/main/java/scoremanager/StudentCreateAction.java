package scoremanager;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import bean.School;
import dao.ClassNumDao;
import dao.StudentDao;
import tool.Action;

public class StudentCreateAction extends Action {
    
    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
        
        HttpSession session = request.getSession();
        School school = (School) session.getAttribute("school");

        StudentDao studentDao = new StudentDao();
        ClassNumDao classNumDao = new ClassNumDao();

        // データベースに登録されている既存の入学年度の一覧を取得します
        List<Integer> entYearList = studentDao.filterEntYear(school);
        if (entYearList == null) {
            entYearList = new ArrayList<>();
        }

        // 現在のサーバー時間から今年度の数値を算出します
        Calendar calendar = Calendar.getInstance();
        int currentYear = calendar.get(Calendar.YEAR);

        // リスト内に今年度、および来年度の選択肢が存在しない場合は動的に追加します
        if (!entYearList.contains(currentYear)) {
            entYearList.add(currentYear);
        }
        if (!entYearList.contains(currentYear + 1)) {
            entYearList.add(currentYear + 1);
        }

        // 画面上での表示順序を整えるため、年度のリストを昇順にソートします
        Collections.sort(entYearList);

        // 各種プルダウンにバインドするためのデータをリクエスト属性に設定します
        request.setAttribute("ent_year_set", entYearList);
        request.setAttribute("class_num_set", classNumDao.filter(school));
        request.setAttribute("school_cd", school.getCd());
        
        request.getRequestDispatcher("student_create.jsp").forward(request, response);
    }
}