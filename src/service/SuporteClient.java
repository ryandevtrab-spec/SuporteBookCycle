/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service;
import dto.EnderecoDTO;
import dto.LoginRequest;
import dto.LoginResponse;
import dto.CepRequest;
import dto.ChamadoDTO;
import dto.ChamadoDetalhesResponseDTO;
import dto.ResolucaoChamadoDTO;
import feign.Headers;
import feign.Param;
import feign.RequestLine;
import java.util.List;
import java.io.File;
/**
 *
 * @author ryanm
 */
public interface SuporteClient {

    @RequestLine("POST /api/realizarLogin")
    @Headers({
        "Content-Type: application/json",
        "Accept: application/json",
        "ngrok-skip-browser-warning: true"
    })
    LoginResponse realizarLogin(LoginRequest request);
    //--------------------------------------------------------------------------
    //--------------------------------------------------------------------------
    @RequestLine("POST /api/consultar-cep")
    @Headers({
        "Content-Type: application/json",
        "Accept: application/json",
        "ngrok-skip-browser-warning: true"
    })
    EnderecoDTO consultarCep(CepRequest request);
    //--------------------------------------------------------------------------
    //--------------------------------------------------------------------------
    // Mapeamento Multipart: Os @Param casam com os campos esperados pelo Spring Boot
    @RequestLine("POST /api/cadastrarSuporte")
    @Headers({
        "Content-Type: multipart/form-data",
        "Accept: application/json",
        "ngrok-skip-browser-warning: true"
    })
   Object realizarCadastro(
        @Param("nome_usuario") String nome,
        @Param("email") String email,
        @Param("senha") String senha,
        @Param("telefone") String telefone,
        @Param("cep") String cep,
        @Param("bairro") String bairro,
        @Param("numero") String numero,
        @Param("cidade") String cidade,
        @Param("rua") String rua,
        @Param("estado") String estado,
        @Param("cpf") String cpf,
        @Param("departamento") String departamento,
        @Param("data_cadastro") String dataCadastro,
        @Param("arquivoImagem") File arquivoImagem // Arquivo físico
    );
    //--------------------------------------------------------------------------
    //--------------------------------------------------------------------------
    @RequestLine("GET /chamado/listarTodos")
    @Headers({
        "Accept: application/json",
        "ngrok-skip-browser-warning: true"
    })
    List<ChamadoDTO>listarTodosChamados();
    //--------------------------------------------------------------------------
    //--------------------------------------------------------------------------
    @RequestLine("PUT /chamado/{idChamado}/atender?idSuporte={idSuporte}")
    void atenderChamado(
            @Param("idChamado") Integer idChamado,
            @Param("idSuporte") Integer idSuporte
    );
    @RequestLine("POST /chamado/{idChamado}/resolver")
    @Headers("Content-Type: application/json")
    void resolverChamado(
            @Param("idChamado") Integer idChamado,
            ResolucaoChamadoDTO dto
    );
    @RequestLine("GET /chamado/{idChamado}/detalhes")
    @Headers("ngrok-skip-browser-warning: true")        
    ChamadoDetalhesResponseDTO buscarDetalhesChamado(@Param("idChamado") Integer idChamado);
}