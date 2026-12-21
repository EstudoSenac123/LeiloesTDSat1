// Importa a classe responsável pela conexão com o banco de dados.
import java.sql.Connection;

// Importa a classe utilizada para executar comandos SQL com parâmetros.
import java.sql.PreparedStatement;

// Importa a classe utilizada para receber os resultados das consultas SQL.
import java.sql.ResultSet;

// Importa a classe responsável por tratar erros relacionados ao banco de dados.
import java.sql.SQLException;

// Importa a lista dinâmica utilizada para armazenar os produtos consultados.
import java.util.ArrayList;

// Importa a classe responsável por exibir mensagens na tela.
import javax.swing.JOptionPane;

/**
 * Classe responsável pelas operações de acesso
 * aos dados dos produtos no banco de dados.
 *
 * Contém métodos para cadastrar, consultar e vender produtos.
 *
 * @author Adm
 * @version 3.0
 */
public class ProdutosDAO {

    /**
     * Método responsável por cadastrar um novo produto
     * no banco de dados.
     *
     * @param produto objeto que contém os dados do produto.
     */
    public void cadastrarProduto(ProdutosDTO produto) {

        // Comando SQL responsável por inserir um produto na tabela produtos.
        String sql = "INSERT INTO produtos (nome, valor, status) VALUES (?, ?, ?)";

        // Estabelece a conexão com o banco de dados.
        // O try-with-resources fecha a conexão automaticamente.
        try (Connection conn = new conectaDAO().connectDB()) {

            // Verifica se a conexão foi estabelecida corretamente.
            if (conn == null) {
                return;
            }

            // Prepara o comando SQL para receber os valores do produto.
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {

                // Informa o nome do produto no primeiro parâmetro.
                stmt.setString(1, produto.getNome());

                // Informa o valor do produto no segundo parâmetro.
                stmt.setInt(2, produto.getValor());

                // Informa o status do produto no terceiro parâmetro.
                stmt.setString(3, produto.getStatus());

                // Executa o comando SQL para salvar o produto.
                stmt.executeUpdate();

                // Exibe uma mensagem confirmando o cadastro.
                JOptionPane.showMessageDialog(
                    null,
                    "Produto cadastrado com sucesso!"
                );
            }

        // Captura possíveis erros durante o cadastro.
        } catch (SQLException erro) {

            // Exibe uma mensagem informando o erro ocorrido.
            JOptionPane.showMessageDialog(
                null,
                "Erro ao cadastrar produto: " + erro.getMessage()
            );
        }
    }

    /**
     * Método responsável por consultar todos os produtos
     * cadastrados no banco de dados.
     *
     * @return lista contendo todos os produtos cadastrados.
     */
    public ArrayList<ProdutosDTO> listarProdutos() {

        // Cria uma lista vazia para armazenar os produtos encontrados.
        ArrayList<ProdutosDTO> lista = new ArrayList<>();

        // Comando SQL que consulta todos os registros da tabela produtos.
        String sql = "SELECT id, nome, valor, status FROM produtos";

        // Estabelece a conexão com o banco de dados.
        try (Connection conn = new conectaDAO().connectDB()) {

            // Verifica se a conexão está disponível.
            if (conn == null) {
                return lista;
            }

            // Prepara e executa o comando de consulta.
            try (PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {

                // Percorre todos os registros retornados pelo banco.
                while (rs.next()) {

                    // Cria um objeto para representar cada produto.
                    ProdutosDTO produto = new ProdutosDTO();

                    // Recupera o ID do produto.
                    produto.setId(rs.getInt("id"));

                    // Recupera o nome do produto.
                    produto.setNome(rs.getString("nome"));

                    // Recupera o valor do produto.
                    produto.setValor(rs.getInt("valor"));

                    // Recupera o status do produto.
                    produto.setStatus(rs.getString("status"));

                    // Adiciona o produto encontrado à lista.
                    lista.add(produto);
                }
            }

        // Captura possíveis erros durante a consulta.
        } catch (SQLException erro) {

            // Exibe uma mensagem informando o erro ocorrido.
            JOptionPane.showMessageDialog(
                null,
                "Erro ao consultar produtos: " + erro.getMessage()
            );
        }

        // Retorna a lista com os produtos encontrados.
        return lista;
    }

    /**
     * Método responsável por realizar a venda de um produto.
     * Atualiza o status do produto para "Vendido".
     *
     * @param id identificador do produto que será vendido.
     * @return true se o produto foi atualizado; false caso contrário.
     */
    public boolean venderProduto(int id) {

        // Comando SQL que altera o status do produto para Vendido.
        // Também verifica se o produto ainda não foi vendido.
        String sql = "UPDATE produtos SET status = ? WHERE id = ? AND status <> ?";

        // Estabelece a conexão com o banco de dados.
        try (Connection conn = new conectaDAO().connectDB()) {

            // Se não houver conexão, informa que a venda não foi realizada.
            if (conn == null) {
                return false;
            }

            // Prepara o comando SQL para receber os parâmetros.
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {

                // Define o novo status do produto.
                stmt.setString(1, "Vendido");

                // Informa o ID do produto que será atualizado.
                stmt.setInt(2, id);

                // Impede que um produto já vendido seja vendido novamente.
                stmt.setString(3, "Vendido");

                // Executa a atualização no banco de dados.
                int linhasAfetadas = stmt.executeUpdate();

                // Retorna true se algum registro foi atualizado.
                return linhasAfetadas > 0;
            }

        // Captura possíveis erros durante a operação de venda.
        } catch (SQLException erro) {

            // Exibe uma mensagem informando o erro ocorrido.
            JOptionPane.showMessageDialog(
                null,
                "Erro ao vender produto: " + erro.getMessage()
            );

            // Retorna false porque a venda não foi concluída.
            return false;
        }
    }

    /**
     * Método responsável por consultar somente os produtos vendidos.
     *
     * @return lista contendo apenas os produtos com status Vendido.
     */
    public ArrayList<ProdutosDTO> listarProdutosVendidos() {

        // Cria uma lista vazia para armazenar os produtos vendidos.
        ArrayList<ProdutosDTO> lista = new ArrayList<>();

        // Comando SQL que seleciona somente produtos com status Vendido.
        String sql = "SELECT id, nome, valor, status FROM produtos WHERE status = ?";

        // Estabelece a conexão com o banco de dados.
        try (Connection conn = new conectaDAO().connectDB()) {

            // Verifica se a conexão está disponível.
            if (conn == null) {
                return lista;
            }

            // Prepara o comando SQL para receber o status desejado.
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {

                // Define que a consulta deve buscar produtos vendidos.
                stmt.setString(1, "Vendido");

                // Executa a consulta e recebe os resultados.
                try (ResultSet rs = stmt.executeQuery()) {

                    // Percorre todos os produtos vendidos encontrados.
                    while (rs.next()) {

                        // Cria um objeto para representar o produto vendido.
                        ProdutosDTO produto = new ProdutosDTO();

                        // Recupera o ID do produto.
                        produto.setId(rs.getInt("id"));

                        // Recupera o nome do produto.
                        produto.setNome(rs.getString("nome"));

                        // Recupera o valor do produto.
                        produto.setValor(rs.getInt("valor"));

                        // Recupera o status do produto.
                        produto.setStatus(rs.getString("status"));

                        // Adiciona o produto vendido à lista.
                        lista.add(produto);
                    }
                }
            }

        // Captura possíveis erros durante a consulta dos produtos vendidos.
        } catch (SQLException erro) {

            // Exibe uma mensagem informando o erro ocorrido.
            JOptionPane.showMessageDialog(
                null,
                "Erro ao consultar produtos vendidos: " + erro.getMessage()
            );
        }

        // Retorna a lista contendo somente os produtos vendidos.
        return lista;
    }
}