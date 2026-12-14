import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.JOptionPane;

/**
 * Classe responsável pelas operações de acesso
 * aos dados dos produtos no banco de dados.
 *
 * @author Adm
 * @version 1.0
 */
public class ProdutosDAO {

    /**
     * Cadastra um novo produto no banco de dados.
     *
     * @param produto objeto contendo os dados do produto
     */
    public void cadastrarProduto(ProdutosDTO produto) {

        String sql = "INSERT INTO produtos (nome, valor, status) VALUES (?, ?, ?)";

        try (Connection conn = new conectaDAO().connectDB()) {

            if (conn == null) {
                return;
            }

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setString(1, produto.getNome());
                stmt.setInt(2, produto.getValor());
                stmt.setString(3, produto.getStatus());

                stmt.executeUpdate();

                JOptionPane.showMessageDialog(
                    null,
                    "Produto cadastrado com sucesso!"
                );
            }

        } catch (SQLException erro) {
            JOptionPane.showMessageDialog(
                null,
                "Erro ao cadastrar produto: " + erro.getMessage()
            );
        }
    }

    /**
     * Consulta todos os produtos cadastrados.
     *
     * @return lista contendo os produtos encontrados
     */
    public ArrayList<ProdutosDTO> listarProdutos() {

        ArrayList<ProdutosDTO> lista = new ArrayList<>();

        String sql = "SELECT id, nome, valor, status FROM produtos";

        try (Connection conn = new conectaDAO().connectDB()) {

            if (conn == null) {
                return lista;
            }

            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    ProdutosDTO produto = new ProdutosDTO();

                    produto.setId(rs.getInt("id"));
                    produto.setNome(rs.getString("nome"));
                    produto.setValor(rs.getInt("valor"));
                    produto.setStatus(rs.getString("status"));

                    lista.add(produto);
                }
            }

        } catch (SQLException erro) {
            JOptionPane.showMessageDialog(
                null,
                "Erro ao consultar produtos: " + erro.getMessage()
            );
        }

        return lista;
    }
}