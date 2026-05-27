package scoremanager;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import bean.School;
import bean.Student;
import dao.ClassNumDao;
import dao.StudentDao;
import tool.Action;

public class StudentCreateExecuteAction extends Action {
    
    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {

        HttpSession session = request.getSession();
        School school = (School) session.getAttribute("school");

        String ent_year = request.getParameter("ent_year");
        String no = request.getParameter("no");
        String name = request.getParameter("name");
        String class_num = request.getParameter("class_num");
        
        StudentDao dao = new StudentDao();
        Student student = new Student();
        
        boolean hasError = false;

        // 入学年度の必須入力チェックを行います
        if (ent_year == null || ent_year.isBlank()) {
            request.setAttribute("error_ent_year", "入学年度を選択してください");
            hasError = true;
        }

        // 学生番号の必須入力チェックを行います
        if (no == null || no.isBlank()) {
            request.setAttribute("error_no", "学生番号を入力してください");
            hasError = true;
        }

        // 氏名の必須入力チェックを行います
        if (name == null || name.isBlank()) {
            request.setAttribute("error_name", "氏名を入力してください");
            hasError = true;
        }

        // クラス番号の必須選択チェックを行います
        if (class_num == null || class_num.isBlank()) {
            request.setAttribute("error_class_num", "クラスを選択してください");
            hasError = true;
        }
        
        if (hasError) {
            // エラー復帰画面でプルダウンが空になるのを防ぐため、選択肢データを再生成してセットします
            List<Integer> entYearList = dao.filterEntYear(school);
            if (entYearList == null) {
                entYearList = new ArrayList<>();
            }
            Calendar calendar = Calendar.getInstance();
            int currentYear = calendar.get(Calendar.YEAR);
            if (!entYearList.contains(currentYear)) {
                entYearList.add(currentYear);
            }
            if (!entYearList.contains(currentYear + 1)) {
                entYearList.add(currentYear + 1);
            }
            Collections.sort(entYearList);

            ClassNumDao classNumDao = new ClassNumDao();
            request.setAttribute("ent_year_set", entYearList);
            request.setAttribute("class_num_set", classNumDao.filter(school));

            // 入力されていた値を保持して画面へ戻します
            request.setAttribute("ent_year", ent_year);
            request.setAttribute("no", no);
            request.setAttribute("name", name);
            request.setAttribute("class_num", class_num);

            request.getRequestDispatcher("student_create.jsp").forward(request, response);
            return;
        }

        // 入力値に問題がない場合はエンティティへ値を設定し永続化を行います
        student.setSchool(school);
        student.setEntYear(Integer.parseInt(ent_year));
        student.setNo(no);
        student.setName(name);
        student.setClassNum(class_num); 
        student.setAttend(true);
        dao.save(student);
        
        request.getRequestDispatcher("student_create_done.jsp").forward(request, response);
    }
}