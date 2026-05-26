package scoremanager;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import bean.School;
import bean.Student;
import bean.Subject;
import bean.Test;
import dao.StudentDao;
import dao.TestDao;
import tool.Action;

@MultipartConfig
public class TestCsvImportAction extends Action {

    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {

        Part filePart = request.getPart("csv");
        BufferedReader reader = new BufferedReader(
            new InputStreamReader(filePart.getInputStream(), "UTF-8")
        );

        TestDao dao = new TestDao();
        StudentDao sDao = new StudentDao();
        List<Test> list = new ArrayList<>();

        String line;
        reader.readLine(); // ヘッダー行スキップ

        School school = (School) request.getSession().getAttribute("school");

        while ((line = reader.readLine()) != null) {
            String[] cols = line.split(",");

            String studentNo = cols[0];   // ★ CSV の学生番号
            String subjectCd = cols[2];   // ★ CSV の科目コード

            // ▼ DB から学生情報を取得（class_num を含む）
            Student stu = sDao.get(studentNo);

            // ▼ 科目
            Subject sub = new Subject();
            sub.setCd(subjectCd);

            // ▼ 成績データ
            Test t = new Test();
            t.setStudent(stu);
            t.setSubject(sub);
            t.setSchool(school);
            t.setNo(Integer.parseInt(cols[3]));
            t.setPoint(Integer.parseInt(cols[4]));

            // ★ class_num をセット（これが重要）
            t.setClassNum(stu.getClassNum());

            list.add(t);
        }

        boolean result = dao.saveOrUpdate(list);

        request.setAttribute("result", result);
        request.getRequestDispatcher("test_csv_import_done.jsp").forward(request, response);
    }
}
