package dto;

public class LoginResponse {
    // Campos vindos do JSON da API (nomes idênticos ao UsuarioResponseDTO)
    private Integer id_usuario;
    private String nome_usuario;
    private String imagem_perfil;
    private String email;

    // Campos de controle interno do Swing
    private boolean sucesso;
    private String mensagemErro;

    public Integer getId_usuario() {
        return id_usuario;
    }

    public void setId_usuario(Integer id_usuario) {
        this.id_usuario = id_usuario;
    }

    public String getNome_usuario() {
        return nome_usuario;
    }

    public void setNome_usuario(String nome_usuario) {
        this.nome_usuario = nome_usuario;
    }

    public String getImagem_perfil() {
        return imagem_perfil;
    }

    public void setImagem_perfil(String imagem_perfil) {
        this.imagem_perfil = imagem_perfil;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public boolean isSucesso() { 
        return sucesso; 
    }
    
    public void setSucesso(boolean sucesso) { 
        this.sucesso = sucesso; 
    }

    public String getMensagemErro() { 
        return mensagemErro; 
    }
    
    public void setMensagemErro(String mensagemErro) { 
        this.mensagemErro = mensagemErro; 
    }
}