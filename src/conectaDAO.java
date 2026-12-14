import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

/**
 * Sistema de Leilões - Senac
 *
 * Classe responsável por estabelecer a conexão
 * entre a aplicação Java e o banco de dados MySQL.
 *
 * @author Adm
 * @version 1.0
 */
public class conectaDAO {

    /**
     * Estabelece conexão com o banco de dados uc11.
     *
     * @return conexão ativa ou null caso ocorra algum erro
     */
    public Connection connectDB() {

        Connection conn = null;

        try {

            // Dados de conexão com o MySQL.
            String url = "jdbc:mysql://localhost:3306/uc11?useSSL=false";

            String usuario = "root";
            String senha = "Senac";

            // Estabelece a conexão.
            conn = DriverManager.getConnection(
                url,
                usuario,
                senha
            );

        } catch (SQLException erro) {

            JOptionPane.showMessageDialog(
                null,
                "Não foi possível conectar ao banco de dados.\n"
                + erro.getMessage(),
                "Erro de conexão",
                JOptionPane.ERROR_MESSAGE
            );
        }

        return conn;
    }
}