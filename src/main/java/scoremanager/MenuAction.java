package scoremanager;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import tool.Action;

public class MenuAction extends Action {
    @Override
    public void execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
    	
        // メニュー画面へフォワード
    	
        request.getRequestDispatcher("/scoremanager/main/menu.jsp").forward(request, response);
    }
}