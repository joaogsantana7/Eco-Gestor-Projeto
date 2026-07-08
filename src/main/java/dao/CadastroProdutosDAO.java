
package dao;

import connection.ConnectionFactory;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.CadastroProdutoModel;

public class CadastroProdutosDAO {

    public boolean salvar(CadastroProdutoModel produto){
        String sql = "INSERT INTO produtos " +
                "(codigo_barras, nome_produto, fabricante, marca, data_fabricacao, data_vencimento, quantidade, valor, total, status, local_armazenamento) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConnectionFactory.getConnection();) {
            
            PreparedStatement stmt = conn.prepareStatement(sql);

            stmt.setString(1, produto.getCodigoBarras());
            stmt.setString(2, produto.getNomeProduto());
            stmt.setString(3, produto.getFabricante());
            stmt.setString(4, produto.getMarca());
            stmt.setDate(5, java.sql.Date.valueOf(produto.getDataFabricacao()));
            stmt.setDate(6, java.sql.Date.valueOf(produto.getDataVencimento()));
            stmt.setLong(7, produto.getQuantidade());
            stmt.setString(8, produto.getValor());
            stmt.setString(9, produto.getTotal());
            stmt.setString(10, produto.getStatus());
            stmt.setString(11, produto.getLocalArmazenamento());

            stmt.executeUpdate();

            return true;

        } catch (SQLException e){
            e.printStackTrace();
            return false;
        }
    }
    
    public List<CadastroProdutoModel> listarComFiltro(String nome, String tipo, String data){
        List<CadastroProdutoModel> lista = new ArrayList<>();
        
        StringBuilder sql = new StringBuilder("SELECT * FROM produtos WHERE 1=1");
        
        if(nome != null && !nome.isEmpty()){
            sql.append(" AND LOWER(nome_produto) LIKE ?");
        }
        if(tipo != null && !tipo.isEmpty()){
            sql.append(" AND status = ?");
        }
        
        if(data != null && !data.isEmpty()){
            sql.append(" AND data_fabricacao = ?");
        }
        
        try(Connection conn = ConnectionFactory.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql.toString())){
            
            int index = 1;
            
            if(nome != null && !nome.isEmpty()){
                stmt.setString(index++, "%" + nome.toLowerCase() + "%");
            }
            if(tipo != null && !tipo.isEmpty()){
                stmt.setString(index++, tipo);
            }
            if(data != null && !data.isEmpty()){
                stmt.setString(index++, data);
            }
            
            ResultSet rs = stmt.executeQuery(); 
            
            while(rs.next()){
                CadastroProdutoModel p = new CadastroProdutoModel();
                
                p.setCodigoBarras(rs.getString("codigo_barras"));
                p.setNomeProduto(rs.getString("nome_produto"));
                p.setFabricante(rs.getString("fabricante"));
                p.setMarca(rs.getString("marca"));
                p.setDataFabricacao(rs.getString("data_fabricacao"));
                p.setDataVencimento(rs.getString("data_vencimento"));
                p.setQuantidade(rs.getLong("quantidade"));
                p.setValor(rs.getString("valor"));
                p.setTotal(rs.getString("total"));
                p.setStatus(rs.getString("status"));
                p.setLocalArmazenamento(rs.getString("local_armazenamento"));

                lista.add(p);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return lista;
    }

    public CadastroProdutoModel buscarPorCodigoBarras(String codigoBarras){
        String sql = "SELECT * FROM produtos WHERE codigo_barras = ?";

        try(Connection conn = ConnectionFactory.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)){

            stmt.setString(1, codigoBarras);

            try(ResultSet rs = stmt.executeQuery()){
                if(rs.next()){
                    CadastroProdutoModel p = new CadastroProdutoModel();

                    p.setCodigoBarras(rs.getString("codigo_barras"));
                    p.setNomeProduto(rs.getString("nome_produto"));
                    p.setFabricante(rs.getString("fabricante"));
                    p.setMarca(rs.getString("marca"));
                    p.setDataFabricacao(rs.getString("data_fabricacao"));
                    p.setDataVencimento(rs.getString("data_vencimento"));
                    p.setQuantidade(rs.getLong("quantidade"));
                    p.setValor(rs.getString("valor"));
                    p.setTotal(rs.getString("total"));
                    p.setStatus(rs.getString("status"));
                    p.setLocalArmazenamento(rs.getString("local_armazenamento"));

                    return p;
                }
            }
        } catch (SQLException e){
            e.printStackTrace();
        }
        return null;
    }

    public boolean atualizarMovimentacao(String codigoBarras, String movimentacao, long quantidadeMovimentada){
        String sql;

        if("entrada".equals(movimentacao)){
            sql = "UPDATE produtos SET quantidade = quantidade + ?, status = ? WHERE codigo_barras = ?";
        } else if("saida".equals(movimentacao)){
            sql = "UPDATE produtos SET quantidade = quantidade - ?, status = ? WHERE codigo_barras = ?";
        } else {
            return false;
        }

        try(Connection conn = ConnectionFactory.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)){

            stmt.setLong(1, quantidadeMovimentada);
            stmt.setString(2, movimentacao);
            stmt.setString(3, codigoBarras);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e){
            e.printStackTrace();
            return false;
        }
    }

    public Map<String, Long> buscarResumo(){
        Map<String, Long> resumo = new HashMap<>();
        resumo.put("total", 0L);

        String sql = "SELECT COALESCE(SUM(quantidade),0) AS total FROM produtos";

        try(Connection conn = ConnectionFactory.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery()){

            if(rs.next()){
                resumo.put("total", rs.getLong("total"));
            }
        } catch (SQLException e){
            e.printStackTrace();
        }

        return resumo;
    }
}
    
