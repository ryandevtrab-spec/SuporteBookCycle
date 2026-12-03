package dto;
import java.util.List;

public class ChamadoDetalhesResponseDTO {
    private UsuarioResumoDTO cliente;
    private UsuarioResumoDTO vendedor;
    private List<LivroResumoDTO> livros;
    private String statusPedido;
    private String dataCompra;
    private String formaPagamento;
    private Integer totalParcelas;
    private Double valorTotal;

    // Getters e Setters (Gere todos os getters e setters padrão)
    public UsuarioResumoDTO getCliente() { return cliente; }
    public void setCliente(UsuarioResumoDTO cliente) { this.cliente = cliente; }
    public UsuarioResumoDTO getVendedor() { return vendedor; }
    public void setVendedor(UsuarioResumoDTO vendedor) { this.vendedor = vendedor; }
    public List<LivroResumoDTO> getLivros() { return livros; }
    public void setLivros(List<LivroResumoDTO> livros) { this.livros = livros; }
    public String getStatusPedido() { return statusPedido; }
    public void setStatusPedido(String statusPedido) { this.statusPedido = statusPedido; }
    public String getDataCompra() { return dataCompra; }
    public void setDataCompra(String dataCompra) { this.dataCompra = dataCompra; }
    public String getFormaPagamento() { return formaPagamento; }
    public void setFormaPagamento(String formaPagamento) { this.formaPagamento = formaPagamento; }
    public Integer getTotalParcelas() { return totalParcelas; }
    public void setTotalParcelas(Integer totalParcelas) { this.totalParcelas = totalParcelas; }
    public Double getValorTotal() { return valorTotal; }
    public void setValorTotal(Double valorTotal) { this.valorTotal = valorTotal; }
}