/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dto;

import java.time.LocalDate;
import java.util.List;

public class ChamadoDTO {
    private Integer idChamado;
    private Integer idSuporte;
    private String tipoSolicitacao;
    private String descricao;
    private String status;
    private String prioridade;
    private LocalDate dataAbertura;
    private LocalDate dataFechamento;
    
    // Novo atributo para receber as imagens vindas do Spring Boot
    private List<String> imagens;

    public Integer getIdSuporte() {
        return idSuporte;
    }

    public void setIdSuporte(Integer idSuporte) {
        this.idSuporte = idSuporte;
    }

    
    public Integer getIdChamado() { return idChamado; }
    public String getTipoSolicitacao() { return tipoSolicitacao; }
    public String getDescricao() { return descricao; }
    public String getStatus() { return status; }
    public String getPrioridade() { return prioridade; }
    public LocalDate getDataAbertura() { return dataAbertura; }
    public LocalDate getDataFechamento() { return dataFechamento; }

    public List<String> getImagens() {
        return imagens;
    }

    public void setAnexos(List<String> imagens) {
        this.imagens = imagens;
    }

    public void setIdChamado(Integer idChamado) {
        this.idChamado = idChamado;
    }

    public void setTipoSolicitacao(String tipoSolicitacao) {
        this.tipoSolicitacao = tipoSolicitacao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setPrioridade(String prioridade) {
        this.prioridade = prioridade;
    }

    public void setDataAbertura(LocalDate dataAbertura) {
        this.dataAbertura = dataAbertura;
    }

    public void setDataFechamento(LocalDate dataFechamento) {
        this.dataFechamento = dataFechamento;
    }

    public void setImagens(List<String> imagens) {
        this.imagens = imagens;
    }
    
    
}