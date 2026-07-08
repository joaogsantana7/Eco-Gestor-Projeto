package controller;

import com.google.gson.Gson;
import dao.CadastroProdutosDAO;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import model.CadastroProdutoModel;

@WebServlet("/api/produto")
public class ProdutoController extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String codigoBarras = request.getParameter("codigoBarras");

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        CadastroProdutosDAO dao = new CadastroProdutosDAO();
        CadastroProdutoModel produto = dao.buscarPorCodigoBarras(codigoBarras);

        if (produto == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            Map<String, String> erro = new HashMap<>();
            erro.put("erro", "Produto não encontrado");
            response.getWriter().write(new Gson().toJson(erro));
            return;
        }

        response.getWriter().write(new Gson().toJson(produto));
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String codigoBarras = request.getParameter("codigoBarras");
        String movimentacao = request.getParameter("movimentacao");
        String quantidadeParam = request.getParameter("quantidade");

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        CadastroProdutosDAO dao = new CadastroProdutosDAO();

        if (dao.buscarPorCodigoBarras(codigoBarras) == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            Map<String, String> erro = new HashMap<>();
            erro.put("erro", "Produto não encontrado");
            response.getWriter().write(new Gson().toJson(erro));
            return;
        }

        long quantidade;
        try {
            quantidade = Long.parseLong(quantidadeParam);
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            Map<String, String> erro = new HashMap<>();
            erro.put("erro", "Quantidade inválida");
            response.getWriter().write(new Gson().toJson(erro));
            return;
        }

        boolean atualizado = dao.atualizarMovimentacao(codigoBarras, movimentacao, quantidade);

        if (!atualizado) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            Map<String, String> erro = new HashMap<>();
            erro.put("erro", "Não foi possível atualizar o produto");
            response.getWriter().write(new Gson().toJson(erro));
            return;
        }

        CadastroProdutoModel produtoAtualizado = dao.buscarPorCodigoBarras(codigoBarras);
        response.getWriter().write(new Gson().toJson(produtoAtualizado));
    }
}
