package service;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import dto.CepRequest;
import dto.ChamadoDTO;
import dto.ChamadoDetalhesResponseDTO;
import dto.EnderecoDTO;
import dto.LoginRequest;
import dto.LoginResponse;
import dto.ResolucaoChamadoDTO;
import dto.UsuarioDTO;
import feign.Feign;
import feign.form.FormEncoder;
import feign.gson.GsonDecoder;
import feign.gson.GsonEncoder;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class LoginService {

    private SuporteClient api;

    public LoginService() {
        // 1. Mantemos o seu formato de datas
        Gson gson = new GsonBuilder()
        // Envia LocalDate para a API
        .registerTypeAdapter(LocalDate.class, (JsonSerializer<LocalDate>) (src, typeOfSrc, context)
                -> new JsonPrimitive(src.format(DateTimeFormatter.ISO_LOCAL_DATE)))
        
        // Lê LocalDate vindo da API (pega os 10 primeiros caracteres YYYY-MM-DD)
        .registerTypeAdapter(LocalDate.class, (JsonDeserializer<LocalDate>) (json, typeOfT, context) -> {
            String dataStr = json.getAsString();
            if (dataStr == null || dataStr.isBlank()) {
                return null;
            }
            return LocalDate.parse(dataStr.substring(0, 10), DateTimeFormatter.ISO_LOCAL_DATE);
        })
        .create();

        // 2. O FormEncoder permite ao Feign lidar com JSON e com Multipart
        this.api = Feign.builder()
                .encoder(new FormEncoder(new GsonEncoder(gson)))
                .decoder(new GsonDecoder(gson))
                .target(SuporteClient.class, "https://buddy-dissuade-junkman.ngrok-free.dev");
    }

    public LoginResponse realizarLogin(String email, String senha) {
        try {
            LoginResponse resposta = api.realizarLogin(new LoginRequest(email, senha));
            resposta.setSucesso(true);
            return resposta;
        } catch (Exception e) {
            LoginResponse erro = new LoginResponse();
            erro.setSucesso(false);
            erro.setMensagemErro("Falha no login ou credenciais incorretas.");
            return erro;
        }
    }

    public EnderecoDTO consultarCep(String cep) {
        try {
            return api.consultarCep(new CepRequest(cep));
        } catch (Exception e) {
            System.err.println("Erro ao consultar CEP: " + e.getMessage());
            return null;
        }
    }

    public String realizarCadastro(UsuarioDTO u) {
        File arquivoTemporario = null;
        try {
            // 1. Pega a imagem dos resources e salva num arquivo temporário para o Feign ler
            InputStream is = getClass().getResourceAsStream("/imagens/perfil.png");
            arquivoTemporario = File.createTempFile("avatar_padrao", ".png");
            
            if (is != null) {
                Files.copy(is, arquivoTemporario.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }

            // 2. Extrai a data se não for nula
            String dataCad = (u.getData_cadastro() != null) ? u.getData_cadastro().toString() : null;

            // 3. Envia os dados (o Feign lê o JSON retornado sem lançar exceção)
            api.realizarCadastro(
                    u.getNome_usuario(), u.getEmail(), u.getSenha(),
                    u.getTelefone(), u.getCep(), u.getBairro(), u.getNumero(),
                    u.getCidade(), u.getRua(), u.getEstado(), u.getCpf(),
                    u.getDepartamento(), dataCad, arquivoTemporario
            );

            // 4. Como não deu exceção, retorna sucesso para a JFrmCadastro
            return "Sucesso";
            
        } catch (feign.FeignException e) {
            // Trata erros HTTP devolvidos pelo Spring Boot (ex: 400 Bad Request, 409 Conflito)
            System.err.println("Erro HTTP no cadastro: " + e.status() + " - " + e.contentUTF8());
            return "Erro: " + e.status() + " - Falha ao validar dados no servidor.";
        } catch (Exception e) {
            e.printStackTrace();
            return "Erro: " + e.getMessage();
        } finally {
            // Remove a imagem temporária do computador do usuário após o envio
            if (arquivoTemporario != null && arquivoTemporario.exists()) {
                arquivoTemporario.delete();
            }
        }
    }
    
    public List<ChamadoDTO> listarChamados() {
        try {
            // O Feign chama a API. 
            List<ChamadoDTO> lista = api.listarTodosChamados();
            
            // Se a API retornar 204 (No Content), o corpo vem vazio e a lista será nula.
            // Para não quebrar o seu Swing depois (NullPointerException), retornamos uma lista vazia.
            if (lista == null) {
                System.out.println("Nenhum chamado encontrado (204).");
                return new ArrayList<>();
            }
            
            return lista;
            
        } catch (Exception e) {
            // Aqui caem os erros reais (500 do Spring Boot, API fora do ar, erro de conversão, etc)
            System.err.println("Erro ao listar chamados: " + e.getMessage());
            return new ArrayList<>(); 
        }
    }
    public void atenderChamado(Integer idChamado, Integer idSuporte) {
        api.atenderChamado(idChamado, idSuporte);
    }
    public void resolverChamado(Integer idChamado, String textoResolucao) {
        ResolucaoChamadoDTO dto = new ResolucaoChamadoDTO(textoResolucao);
        api.resolverChamado(idChamado, dto);
    }
    public ChamadoDetalhesResponseDTO buscarDetalhesChamado(Integer idChamado) {
        return api.buscarDetalhesChamado(idChamado);
    }
    
}