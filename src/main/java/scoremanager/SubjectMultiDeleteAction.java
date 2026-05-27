package scoremanager;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import bean.School;
import dao.SubjectDao;
import tool.Action;

public class SubjectMultiDeleteAction extends Action {
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {

        HttpSession session = request.getSession();
        School school = (School)session.getAttribute("school");

        String[] cdList = request.getParameterValues("cdList");

        if (cdList != null) {
            SubjectDao dao = new SubjectDao();

            for (String cd : cdList) {
                dao.deleteByCd(school.getCd(), cd);
            }
        }

        request.getRequestDispatcher("subject_delete_done.jsp").forward(request, response);
    }
}
