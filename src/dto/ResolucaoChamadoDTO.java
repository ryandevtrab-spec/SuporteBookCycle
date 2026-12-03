/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dto;
public class ResolucaoChamadoDTO {
    private String textoResolucao;

    public ResolucaoChamadoDTO() {
    }

    public ResolucaoChamadoDTO(String textoResolucao) {
        this.textoResolucao = textoResolucao;
    }

    public String getTextoResolucao() {
        return textoResolucao;
    }

    public void setTextoResolucao(String textoResolucao) {
        this.textoResolucao = textoResolucao;
    }
}