package controller;

import com.google.gson.Gson;
import dao.CadastroProdutosDAO;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

@WebServlet("/api/resumo")
public class ResumoEstoqueController extends HttpServlet{
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
           throws IOException{

        CadastroProdutosDAO dao = new CadastroProdutosDAO();
        Map<String, Long> resumo = dao.buscarResumo();

        String json = new Gson().toJson(resumo);

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(json);
    }

}