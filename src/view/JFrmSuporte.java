/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package view;

import dto.LoginResponse;
import java.awt.Color;
import java.awt.Graphics;
import javax.swing.JPanel;
import dto.ChamadoDTO;
import dto.ChamadoDetalhesResponseDTO;
import service.LoginService;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import javax.swing.JOptionPane;
import java.net.HttpURLConnection;
import java.net.URL;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.SwingWorker;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.Icon;
import javax.swing.JLabel;
import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/**
 *
 * @author ryanm
 */
public class JFrmSuporte extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(JFrmSuporte.class.getName());
    private List<ChamadoDTO> listaChamados = new java.util.ArrayList<>();
    private List<String> anexosAtuais = new java.util.ArrayList<>();
    private List<ChamadoDTO> listaFiltrada = new java.util.ArrayList<>();
    private int indiceAnexoAtual = 0;
    private BufferedImage imagemOriginalAtual = null;
    Color verdeEsmeralda = Color.decode("#2E8B57");
    Color minhaCor = new Color(verdeEsmeralda.hashCode());
    Color laranja = Color.decode("#f69d1e");
    private ChamadoDTO chamadoSelecionadoAtual;
    Integer idSuporteLogado = 0;

    /**
     * Creates new form JFrmSuporte
     */
    public JFrmSuporte() {
        initComponents();
        this.idSuporteLogado = 2;
        arredondarPainelSemBorda(jPanelFiltroChamado, 25);
        arredondarPainelSemBorda(jPanelFiltroPrioridade, 25);
        jPanel2.setOpaque(false);
        jPanel2.setBorder(new view.style.BordaArredondada(25));
        estilizarTabelaChamados();
        carregarTabelaChamados();
        limparDetalhes();
        // Abre os detalhes automaticamente ao clicar em qualquer linha (ou navegar pelas setas)
        tblChamados.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int linha = tblChamados.getSelectedRow();
                if (linha != -1 && linha < listaFiltrada.size()) {
                    // Pega o chamado básico da linha selecionada
                    var chamadoBasico = listaFiltrada.get(linha);

                    // 1. Mantém o que você já fazia (preencher protocolo, descrição, abrir painel, etc)
                    exibirDetalhesNaTela(chamadoBasico);

                    // 2. NOVO: Dispara a busca na API sem travar a tela
                    buscarEPreencherDetalhes(chamadoBasico.getIdChamado());
                }
            }
        });
        ImageIcon icone = new ImageIcon("src/imagens/load.png");
        Icon foto = new ImageIcon(icone.getImage().getScaledInstance(btnAtualizar.getWidth(), btnAtualizar.getHeight(), Image.SCALE_SMOOTH));
        btnAtualizar.setIcon(foto);
    }

    public JFrmSuporte(Integer id, LoginResponse respostaApi) {
        initComponents();
        this.idSuporteLogado = respostaApi.getId_usuario();
        arredondarPainelSemBorda(jPanelFiltroChamado, 25);
        arredondarPainelSemBorda(jPanelFiltroPrioridade, 25);
        jPanel2.setOpaque(false);
        jPanel2.setBorder(new view.style.BordaArredondada(25));
        estilizarTabelaChamados();
        carregarTabelaChamados();
        carregarFotoPerfil(respostaApi);
        // Abre os detalhes automaticamente ao clicar em qualquer linha (ou navegar pelas setas)
        tblChamados.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int linha = tblChamados.getSelectedRow();
                if (linha != -1 && linha < listaFiltrada.size()) {
                    // Pega o chamado básico da linha selecionada
                    var chamadoBasico = listaFiltrada.get(linha);

                    // 1. Mantém o que você já fazia (preencher protocolo, descrição, abrir painel, etc)
                    exibirDetalhesNaTela(chamadoBasico);

                    // 2. NOVO: Dispara a busca na API sem travar a tela
                    buscarEPreencherDetalhes(chamadoBasico.getIdChamado());
                }
            }
        });
        limparDetalhes();
        ImageIcon icone = new ImageIcon("src/imagens/load.png");
        Icon foto = new ImageIcon(icone.getImage().getScaledInstance(btnAtualizar.getWidth(), btnAtualizar.getHeight(), Image.SCALE_SMOOTH));
        btnAtualizar.setIcon(foto);
    }

    private void buscarEPreencherDetalhes(Integer idChamado) {
        // Coloque um texto temporário nos seus labels do pnlDetalhes enquanto a API carrega
        lblNomeCliente.setText("Carregando...");
        lblNomeVendedor.setText("Carregando...");
        lblLivros.setText("Carregando...");
        lblStatusPedido.setText("...");

        SwingWorker<ChamadoDetalhesResponseDTO, Void> worker = new SwingWorker<>() {
            @Override
            protected ChamadoDetalhesResponseDTO doInBackground() throws Exception {
                // Instancie a sua classe de serviço que chama o FeignClient
                LoginService servico = new LoginService();
                return servico.buscarDetalhesChamado(idChamado);
            }

            @Override
            protected void done() {
                try {
                    // Aqui pegamos o JSON já convertido no DTO que retorna do Spring
                    ChamadoDetalhesResponseDTO detalhes = get();

                    // --- Preenchendo a tela ---
                    lblNomeCliente.setText(detalhes.getCliente() != null ? detalhes.getCliente().getNome() : "Não informado");
                    lblNomeVendedor.setText(detalhes.getVendedor() != null ? detalhes.getVendedor().getNome() : "Não informado");

                    if (detalhes.getCliente() != null) {
                        carregarImagemDaInternet(detalhes.getCliente().getImagemPerfil(), lblFotoCliente);
                    }
                    if (detalhes.getVendedor() != null) {
                        carregarImagemDaInternet(detalhes.getVendedor().getImagemPerfil(), lblFotoVendedor);
                    }

                    lblStatusPedido.setText(detalhes.getStatusPedido());

                    // Ajuste de data simples
                    if (detalhes.getDataCompra() != null && !detalhes.getDataCompra().isEmpty()) {
                        try {
                            // Converte a string yyyy-MM-dd para LocalDate
                            LocalDate dataParsed = LocalDate.parse(detalhes.getDataCompra());
                            // Cria o formatador para o padrão brasileiro
                            DateTimeFormatter formatadorBr = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                            // Aplica no JLabel
                            lblDataCompra.setText(dataParsed.format(formatadorBr));
                        } catch (Exception ex) {
                            // Se der erro na conversão, mostra como veio da API
                            lblDataCompra.setText(detalhes.getDataCompra());
                        }
                    } else {
                        lblDataCompra.setText("Não informada");
                    }

                    // Preenchendo o(s) livro(s)
                    if (detalhes.getLivros() != null && !detalhes.getLivros().isEmpty()) {
                        lblLivros.setText(detalhes.getLivros().get(0).getTitulo());
                        lblValor.setText(String.format("R$ %.2f", detalhes.getLivros().get(0).getPreco()));
                    } else {
                        lblLivros.setText("Nenhum livro");
                        lblValor.setText("-");
                    }

                    // --- Preenchendo dados de Pagamento ---
                    // Forma de Pagamento
                    lblFormaPagamento.setText(detalhes.getFormaPagamento() != null
                            ? detalhes.getFormaPagamento() : "Não informada");

                    // Total de Parcelas (ex: mostra "3x" ou "À vista")
                    if (detalhes.getTotalParcelas() != null && detalhes.getTotalParcelas() > 1) {
                        lblTotalParcelas.setText(detalhes.getTotalParcelas() + "x");
                    } else if (detalhes.getTotalParcelas() != null && detalhes.getTotalParcelas() == 1) {
                        lblTotalParcelas.setText("À vista (1x)");
                    } else {
                        lblTotalParcelas.setText("-");
                    }

                    // Valor Total do Pedido (Formatado como moeda)
                    if (detalhes.getValorTotal() != null) {
                        lblValorTotalPedido.setText(String.format("R$ %.2f", detalhes.getValorTotal()));
                    } else {
                        lblValorTotalPedido.setText("R$ 0,00");
                    }

                } catch (Exception e) {
                    System.err.println("Erro ao carregar os detalhes do chamado: " + e.getMessage());
                    lblNomeCliente.setText("Erro ao carregar");
                }
            }
        };
        worker.execute();
    }

    private void aplicarGradientePainel() {
        JPanel painelGradiente = new JPanel(new java.awt.BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                int width = getWidth();
                int height = getHeight();
                if (width <= 0 || height <= 0) {
                    return;
                }

                Graphics2D g2d = (Graphics2D) g.create();
                try {
                    g2d.setRenderingHint(
                            RenderingHints.KEY_RENDERING,
                            RenderingHints.VALUE_RENDER_QUALITY
                    );

                    // 1. Convertendo as cores Hexadecimais do seu XML
                    Color amareloClaro = Color.decode("#F4C542");
                    Color verdeEsmeralda = Color.decode("#2E8B57");
                    Color brancoGelo = Color.decode("#F8F9FA");

                    // 2. Definindo a posição de cada cor (0.0 = início, 0.5 = centro, 1.0 = fim)
                    float[] posicoes = {0.0f, 0.5f, 1.0f};
                    Color[] cores = {amareloClaro, verdeEsmeralda, brancoGelo};

                    // 3. Criando o degradê diagonal (Topo-Direito para Base-Esquerda)
                    java.awt.LinearGradientPaint gradiente = new java.awt.LinearGradientPaint(
                            width, 0, // Ponto inicial (X, Y)
                            0, height, // Ponto final (X, Y)
                            posicoes,
                            cores
                    );

                    g2d.setPaint(gradiente);
                    g2d.fillRect(0, 0, width, height);
                } finally {
                    g2d.dispose();
                }
            }
        };

        jPanel1.setOpaque(false);
        setContentPane(painelGradiente);
        painelGradiente.add(jPanel1, java.awt.BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private void aplicarFiltroTabela() {
        String statusSelecionado = (cmbFiltroStatus != null && cmbFiltroStatus.getSelectedItem() != null)
                ? cmbFiltroStatus.getSelectedItem().toString().trim().toUpperCase()
                : "TODOS";

        String prioridadeSelecionada = (cmbFiltroPrioridade != null && cmbFiltroPrioridade.getSelectedItem() != null)
                ? cmbFiltroPrioridade.getSelectedItem().toString().trim().toUpperCase()
                : "TODAS";

        listaFiltrada.clear();
        DefaultTableModel model = (DefaultTableModel) tblChamados.getModel();
        model.setRowCount(0);

        java.time.format.DateTimeFormatter fmtBr = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");

        for (ChamadoDTO c : listaChamados) {
            // 1. Verifica o filtro de Status
            String statusChamado = (c.getStatus() != null) ? c.getStatus().trim().toUpperCase() : "";
            boolean bateStatus = statusSelecionado.equals("TODOS") || statusChamado.equals(statusSelecionado);

            // 2. Verifica o filtro de Prioridade (normaliza "MÉDIA" com acento para "MEDIA")
            String prioChamado = (c.getPrioridade() != null)
                    ? c.getPrioridade().trim().toUpperCase().replace("É", "E")
                    : "";
            boolean batePrioridade = prioridadeSelecionada.equals("TODAS") || prioChamado.equals(prioridadeSelecionada);

            // Só adiciona na tabela se passar nos DOIS filtros simultaneamente
            if (bateStatus && batePrioridade) {
                listaFiltrada.add(c);
                String dataFormatada = (c.getDataAbertura() != null) ? c.getDataAbertura().format(fmtBr) : "";

                model.addRow(new Object[]{
                    c.getIdChamado(),
                    c.getTipoSolicitacao(),
                    c.getStatus(),
                    c.getPrioridade(),
                    dataFormatada
                });
            }
        }

        // Seleciona o primeiro item filtrado ou limpa o painel de detalhes se não houver resultados
        if (!listaFiltrada.isEmpty()) {
            tblChamados.setRowSelectionInterval(0, 0);
        } else {
            limparDetalhes();
        }
    }

    private void arredondarPainelSemBorda(javax.swing.JPanel painel, int raio) {
        painel.setOpaque(false);
        painel.setBorder(new view.style.BordaArredondada(raio));
        painel.setUI(new javax.swing.plaf.basic.BasicPanelUI() {
            @Override
            public void paint(Graphics g, javax.swing.JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                try {
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(c.getBackground());
                    g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), raio, raio);
                } finally {
                    g2.dispose();
                }
                super.paint(g, c);
            }
        });
    }

    private void carregarTabelaChamados() {
        if (btnAtualizar != null) {
            btnAtualizar.setEnabled(false);
            btnAtualizar.setText("Atualizando...");
        }
        SwingWorker<List<ChamadoDTO>, Void> worker = new SwingWorker<>() {

            @Override
            protected List<ChamadoDTO> doInBackground() {
                LoginService servico = new LoginService();
                return servico.listarChamados();
            }

            @Override
            protected void done() {
                try {
                    List<ChamadoDTO> chamados = get();

                    // Salva a lista completa vinda da API
                    listaChamados = (chamados != null) ? chamados : new java.util.ArrayList<>();

                    if (listaChamados.isEmpty()) {
                        System.out.println("Nenhum chamado retornado pela API.");
                    }

                    // Preenche a JTable aplicando o status selecionado no cmbFiltroStatus
                    aplicarFiltroTabela();

                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(JFrmSuporte.this,
                            "Erro ao carregar a lista de chamados.",
                            "Erro", JOptionPane.ERROR_MESSAGE);
                } finally {
                    if (btnAtualizar != null) {
                        btnAtualizar.setEnabled(true);
                        btnAtualizar.setText("Atualizar");
                    }
                }
            }
        };

        worker.execute();
    }

    private void aplicarIconeRedimensionado(ImageIcon iconeOriginal, int largura, int altura) {
        if (iconeOriginal == null || iconeOriginal.getImage() == null) {
            return;
        }

        int diametro = Math.min(largura, altura);

        // 1. Converte o Image para BufferedImage para poder manipular os pixels com precisão
        java.awt.Image imgRaw = iconeOriginal.getImage();
        int origW = imgRaw.getWidth(null);
        int origH = imgRaw.getHeight(null);

        if (origW <= 0 || origH <= 0) {
            return;
        }

        BufferedImage original = new BufferedImage(origW, origH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D gOrig = original.createGraphics();
        gOrig.drawImage(imgRaw, 0, 0, null);
        gOrig.dispose();

        // 2. Recorta o centro da imagem em formato quadrado (evita esticar ou achatar rostos)
        int ladoQuadrado = Math.min(origW, origH);
        int xCrop = (origW - ladoQuadrado) / 2;
        int yCrop = (origH - ladoQuadrado) / 2;
        BufferedImage quadrada = original.getSubimage(xCrop, yCrop, ladoQuadrado, ladoQuadrado);

        // 3. Redução progressiva em etapas com Bicubic (garante nitidez máxima)
        BufferedImage atual = quadrada;
        int tamanhoAtual = ladoQuadrado;

        while (tamanhoAtual / 2 >= diametro) {
            tamanhoAtual /= 2;
            BufferedImage temp = new BufferedImage(tamanhoAtual, tamanhoAtual, BufferedImage.TYPE_INT_ARGB);
            Graphics2D gTemp = temp.createGraphics();
            gTemp.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            gTemp.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            gTemp.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            gTemp.drawImage(atual, 0, 0, tamanhoAtual, tamanhoAtual, null);
            gTemp.dispose();
            atual = temp;
        }

        // 4. Cria o círculo final com AlphaComposite (bordas perfeitamente lisas, zero serrilhado)
        BufferedImage imagemCircular = new BufferedImage(diametro, diametro, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = imagemCircular.createGraphics();

        try {
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

            // Desenha a máscara circular
            g2d.setColor(java.awt.Color.WHITE);
            g2d.fill(new java.awt.geom.Ellipse2D.Double(0, 0, diametro, diametro));

            // Aplica a foto apenas dentro da área desenhada acima
            g2d.setComposite(java.awt.AlphaComposite.SrcIn);
            g2d.drawImage(atual, 0, 0, diametro, diametro, null);
        } finally {
            g2d.dispose();
        }

        lblFotoPerfil.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblFotoPerfil.setIcon(new ImageIcon(imagemCircular));
    }

    private void carregarFotoPerfil(LoginResponse respostaApi) {
        int largura = lblFotoPerfil.getWidth() > 0 ? lblFotoPerfil.getWidth() : 226;
        int altura = lblFotoPerfil.getHeight() > 0 ? lblFotoPerfil.getHeight() : 194;
        lblNomeAtendente.setText(respostaApi.getNome_usuario());

        // Agora usando o getter exato: getImagem_perfil()
        if (respostaApi == null || respostaApi.getImagem_perfil() == null || respostaApi.getImagem_perfil().isBlank()) {
            aplicarIconeRedimensionado(new ImageIcon(getClass().getResource("/imagens/perfil.png")), largura, altura);
            return;
        }

        String urlImagem = respostaApi.getImagem_perfil().trim();

        new SwingWorker<ImageIcon, Void>() {
            @Override
            protected ImageIcon doInBackground() throws Exception {
                URL url = new URL(urlImagem);
                HttpURLConnection conexao = (HttpURLConnection) url.openConnection();
                conexao.setRequestProperty("User-Agent", "Mozilla/5.0");
                conexao.setRequestProperty("ngrok-skip-browser-warning", "true");
                conexao.setConnectTimeout(5000);
                conexao.setReadTimeout(5000);

                BufferedImage imgBuffer = ImageIO.read(conexao.getInputStream());
                return (imgBuffer != null) ? new ImageIcon(imgBuffer) : null;
            }

            @Override
            protected void done() {
                try {
                    ImageIcon icone = get();
                    if (icone != null) {
                        aplicarIconeRedimensionado(icone, largura, altura);
                    } else {
                        aplicarIconeRedimensionado(new ImageIcon(getClass().getResource("/imagens/perfil.png")), largura, altura);
                    }
                } catch (Exception e) {
                    System.err.println("Erro ao baixar foto de perfil: " + e.getMessage());
                    aplicarIconeRedimensionado(new ImageIcon(getClass().getResource("/imagens/perfil.png")), largura, altura);
                }
            }
        }.execute();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        jPanel5 = new javax.swing.JPanel();
        jPanel1 = new view.style.PainelComFundo("src/imagens/fundoSemLivro.png");
        jScrollPane1 = new javax.swing.JScrollPane();
        tblChamados = new javax.swing.JTable();
        jPanel3 = jPanel3 = new javax.swing.JPanel() {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                super.paintComponent(g);
                int width = getWidth();
                int height = getHeight();
                if (width <= 0 || height <= 0) return;

                java.awt.Graphics2D g2d = (java.awt.Graphics2D) g.create();
                try {
                    g2d.setRenderingHint(java.awt.RenderingHints.KEY_RENDERING, java.awt.RenderingHints.VALUE_RENDER_QUALITY);
                    java.awt.Color[] cores = {
                        java.awt.Color.decode("#333333"),
                        java.awt.Color.decode("#2E8B57"),
                        java.awt.Color.decode("#F8F9FA")
                    };
                    float[] posicoes = {0.0f, 0.5f, 1.0f};
                    g2d.setPaint(new java.awt.LinearGradientPaint(width, 0, 0, height, posicoes, cores));
                    g2d.fillRect(0, 0, width, height);
                } finally {
                    g2d.dispose();
                }
            }
        };
        lblFotoPerfil = new javax.swing.JLabel();
        lblNomeAtendente = new javax.swing.JLabel();
        btnAtualizar = new javax.swing.JLabel();
        jPanelFiltroPrioridade = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        cmbFiltroPrioridade = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        jPanelFiltroChamado = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        cmbFiltroStatus = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        pnlDetalhes = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        txtDescricaoChamado = new javax.swing.JTextArea();
        lblFotoChamado = new javax.swing.JLabel();
        btnFotoAnterior = new javax.swing.JButton();
        lblContadorFotos = new javax.swing.JLabel();
        btnProximaFoto = new javax.swing.JButton();
        btnAtenderChamado = new javax.swing.JButton();
        jPanel2 = jPanel2 = new javax.swing.JPanel() {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                int width = getWidth();
                int height = getHeight();
                if (width <= 0 || height <= 0) return;

                java.awt.Graphics2D g2d = (java.awt.Graphics2D) g.create();
                try {
                    g2d.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                    g2d.setRenderingHint(java.awt.RenderingHints.KEY_RENDERING, java.awt.RenderingHints.VALUE_RENDER_QUALITY);

                    java.awt.Color[] cores = {
                        java.awt.Color.decode("#333333"),
                        java.awt.Color.decode("#2E8B57")
                    };
                    float[] posicoes = {0.0f, 1.0f};

                    g2d.setPaint(new java.awt.LinearGradientPaint(width, 0, 0, height, posicoes, cores));
                    g2d.fillRoundRect(0, 0, width, height, 25, 25); // Pinta o gradiente já arredondado
                } finally {
                    g2d.dispose();
                }
            }
        };
        lblTituloChamado = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel() {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                int width = getWidth();
                int height = getHeight();
                if (width <= 0 || height <= 0) return;

                java.awt.Graphics2D g2d = (java.awt.Graphics2D) g.create();
                try {
                    g2d.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                    g2d.setRenderingHint(java.awt.RenderingHints.KEY_RENDERING, java.awt.RenderingHints.VALUE_RENDER_QUALITY);

                    java.awt.Color[] cores = {
                        java.awt.Color.decode("#2E8B57"),
                        java.awt.Color.decode("#333333")
                    };
                    float[] posicoes = {0.0f, 1.0f};

                    g2d.setPaint(new java.awt.LinearGradientPaint(width, 0, 0, height, posicoes, cores));
                    g2d.fillRoundRect(0, 0, width, height, 25, 25); // Pinta o gradiente já arredondado
                } finally {
                    g2d.dispose();
                }
            }
        };
        jLabel6 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        pnlResposta = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        txtRespostaSuporte = new javax.swing.JTextArea();
        btnEnviarConcluir = new javax.swing.JButton();
        pnlDetalhe = new javax.swing.JPanel();
        jLabel11 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        lblValor = new javax.swing.JLabel();
        lblDataCompra = new javax.swing.JLabel();
        lblLivros = new javax.swing.JLabel();
        jPanel7 = jPanel7 = new javax.swing.JPanel() {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                int width = getWidth();
                int height = getHeight();
                if (width <= 0 || height <= 0) return;

                java.awt.Graphics2D g2d = (java.awt.Graphics2D) g.create();
                try {
                    g2d.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                    g2d.setRenderingHint(java.awt.RenderingHints.KEY_RENDERING, java.awt.RenderingHints.VALUE_RENDER_QUALITY);

                    java.awt.Color[] cores = {
                        java.awt.Color.decode("#FEC21C"),
                        java.awt.Color.decode("#609A86")
                    };
                    float[] posicoes = {0.0f, 1.0f};

                    g2d.setPaint(new java.awt.LinearGradientPaint(width, 0, 0, height, posicoes, cores));
                    g2d.fillRoundRect(0, 0, width, height, 25, 25); // Pinta o gradiente já arredondado
                } finally {
                    g2d.dispose();
                }
            }
        };
        lblNomeCliente = new javax.swing.JLabel();
        lblFotoCliente = new javax.swing.JLabel();
        jPanel8 = jPanel8 = new javax.swing.JPanel() {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                int width = getWidth();
                int height = getHeight();
                if (width <= 0 || height <= 0) return;

                java.awt.Graphics2D g2d = (java.awt.Graphics2D) g.create();
                try {
                    g2d.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                    g2d.setRenderingHint(java.awt.RenderingHints.KEY_RENDERING, java.awt.RenderingHints.VALUE_RENDER_QUALITY);

                    java.awt.Color[] cores = {
                        java.awt.Color.decode("#FEC21C"),
                        java.awt.Color.decode("#609A86")
                    };
                    float[] posicoes = {0.0f, 1.0f};

                    g2d.setPaint(new java.awt.LinearGradientPaint(width, 0, 0, height, posicoes, cores));
                    g2d.fillRoundRect(0, 0, width, height, 25, 25); // Pinta o gradiente já arredondado
                } finally {
                    g2d.dispose();
                }
            }
        };
        lblFotoVendedor = new javax.swing.JLabel();
        lblNomeVendedor = new javax.swing.JLabel();
        jPanel9 = new javax.swing.JPanel();
        lblStatusPedido = new javax.swing.JLabel();
        jSeparator1 = new javax.swing.JSeparator();
        jLabel17 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        lblValorTotalPedido = new javax.swing.JLabel();
        lblTotalParcelas = new javax.swing.JLabel();
        lblFormaPagamento = new javax.swing.JLabel();
        jPanel6 = jPanel6 = new javax.swing.JPanel() {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                int width = getWidth();
                int height = getHeight();
                if (width <= 0 || height <= 0) return;

                java.awt.Graphics2D g2d = (java.awt.Graphics2D) g.create();
                try {
                    g2d.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                    g2d.setRenderingHint(java.awt.RenderingHints.KEY_RENDERING, java.awt.RenderingHints.VALUE_RENDER_QUALITY);

                    java.awt.Color[] cores = {
                        java.awt.Color.decode("#333333"),
                        java.awt.Color.decode("#2E8B57")
                    };
                    float[] posicoes = {0.0f, 1.0f};

                    g2d.setPaint(new java.awt.LinearGradientPaint(width, 0, 0, height, posicoes, cores));
                    g2d.fillRoundRect(0, 0, width, height, 25, 25); // Pinta o gradiente já arredondado
                } finally {
                    g2d.dispose();
                }
            }
        };
        jLabel7 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Atendimento ao cliente");

        jPanel5.setLayout(new java.awt.GridBagLayout());

        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        tblChamados.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Tipo Solicitação", "Status", "Prioridade", "Data"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblChamados.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblChamadosMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblChamados);

        jPanel1.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 187, 440, 230));

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setForeground(new java.awt.Color(255, 255, 255));

        lblNomeAtendente.setBackground(new java.awt.Color(0, 0, 0));
        lblNomeAtendente.setFont(new java.awt.Font("Segoe UI", 3, 14)); // NOI18N
        lblNomeAtendente.setForeground(new java.awt.Color(0, 0, 0));
        lblNomeAtendente.setText("Teste Fonte");
        lblNomeAtendente.setToolTipText("");

        btnAtualizar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnAtualizarMouseClicked(evt);
            }
        });

        jPanelFiltroPrioridade.setBackground(new java.awt.Color(204, 204, 204));
        jPanelFiltroPrioridade.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel2.setBackground(new java.awt.Color(0, 0, 0));
        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(0, 0, 0));
        jLabel2.setText("Filtrar prioridade:");
        jPanelFiltroPrioridade.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 10, 110, -1));

        cmbFiltroPrioridade.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "TODAS", "ALTA", "MEDIA", "BAIXA" }));
        cmbFiltroPrioridade.addActionListener(this::cmbFiltroPrioridadeActionPerformed);
        jPanelFiltroPrioridade.add(cmbFiltroPrioridade, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 30, 110, -1));

        jLabel4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/filtros.png"))); // NOI18N
        jPanelFiltroPrioridade.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 30, 30));

        jPanelFiltroChamado.setBackground(new java.awt.Color(204, 204, 204));
        jPanelFiltroChamado.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setBackground(new java.awt.Color(0, 0, 0));
        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 0, 0));
        jLabel1.setText("Filtrar chamados:");
        jPanelFiltroChamado.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 10, 100, -1));

        cmbFiltroStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "TODOS", "ABERTO", "EM_ANDAMENTO", "CONCLUIDO" }));
        cmbFiltroStatus.addActionListener(this::cmbFiltroStatusActionPerformed);
        jPanelFiltroChamado.add(cmbFiltroStatus, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 30, 110, -1));

        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/calendario.png"))); // NOI18N
        jPanelFiltroChamado.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 30, 30));

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblFotoPerfil, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(lblNomeAtendente, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 693, Short.MAX_VALUE)
                .addComponent(jPanelFiltroPrioridade, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanelFiltroChamado, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnAtualizar, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(21, 21, 21))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanelFiltroChamado, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addComponent(lblFotoPerfil, javax.swing.GroupLayout.PREFERRED_SIZE, 78, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(lblNomeAtendente, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jPanelFiltroPrioridade, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAtualizar, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(9, 9, 9))
        );

        jPanel1.add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1330, 86));

        pnlDetalhes.setBackground(new java.awt.Color(204, 204, 204));
        pnlDetalhes.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        txtDescricaoChamado.setEditable(false);
        txtDescricaoChamado.setColumns(20);
        txtDescricaoChamado.setLineWrap(true);
        txtDescricaoChamado.setRows(5);
        txtDescricaoChamado.setWrapStyleWord(true);
        jScrollPane2.setViewportView(txtDescricaoChamado);

        pnlDetalhes.add(jScrollPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(6, 47, 539, 131));

        lblFotoChamado.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                lblFotoChamadoMouseClicked(evt);
            }
        });
        pnlDetalhes.add(lblFotoChamado, new org.netbeans.lib.awtextra.AbsoluteConstraints(78, 243, 390, 195));

        btnFotoAnterior.setText("<");
        btnFotoAnterior.addActionListener(this::btnFotoAnteriorActionPerformed);
        pnlDetalhes.add(btnFotoAnterior, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 300, -1, -1));

        lblContadorFotos.setText("jLabel1");
        pnlDetalhes.add(lblContadorFotos, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 230, -1, -1));

        btnProximaFoto.setText(">");
        btnProximaFoto.addActionListener(this::btnProximaFotoActionPerformed);
        pnlDetalhes.add(btnProximaFoto, new org.netbeans.lib.awtextra.AbsoluteConstraints(500, 300, -1, -1));

        btnAtenderChamado.setText("ATENDER");
        btnAtenderChamado.addActionListener(this::btnAtenderChamadoActionPerformed);
        pnlDetalhes.add(btnAtenderChamado, new org.netbeans.lib.awtextra.AbsoluteConstraints(460, 190, -1, -1));

        jPanel1.add(pnlDetalhes, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 190, 570, 460));

        jPanel2.setBackground(new java.awt.Color(153, 153, 153));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblTituloChamado.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTituloChamado.setForeground(new java.awt.Color(255, 255, 255));
        lblTituloChamado.setText("TITULO");
        jPanel2.add(lblTituloChamado, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 10, -1, -1));

        jLabel5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/balao-de-pensamento.png"))); // NOI18N
        jPanel2.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 0, 40, 50));

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(450, 140, 570, 70));

        jPanel4.setBackground(new java.awt.Color(153, 153, 153));
        jPanel4.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/fone-de-ouvido.png"))); // NOI18N
        jPanel4.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 0, 40, 50));

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(255, 255, 255));
        jLabel9.setText("Chamados");
        jPanel4.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 10, -1, -1));

        jPanel1.add(jPanel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 140, 440, 230));

        pnlResposta.setBackground(new java.awt.Color(204, 204, 204));

        jLabel8.setFont(new java.awt.Font("Segoe UI", 2, 14)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(0, 0, 0));
        jLabel8.setText("Mensagem de notificação  ao usuário:");

        txtRespostaSuporte.setColumns(20);
        txtRespostaSuporte.setLineWrap(true);
        txtRespostaSuporte.setRows(5);
        txtRespostaSuporte.setWrapStyleWord(true);
        jScrollPane3.setViewportView(txtRespostaSuporte);

        btnEnviarConcluir.setText("Enviar e Concluir");
        btnEnviarConcluir.addActionListener(this::btnEnviarConcluirActionPerformed);

        javax.swing.GroupLayout pnlRespostaLayout = new javax.swing.GroupLayout(pnlResposta);
        pnlResposta.setLayout(pnlRespostaLayout);
        pnlRespostaLayout.setHorizontalGroup(
            pnlRespostaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlRespostaLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlRespostaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlRespostaLayout.createSequentialGroup()
                        .addComponent(jLabel8)
                        .addGap(0, 191, Short.MAX_VALUE))
                    .addComponent(jScrollPane3)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlRespostaLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnEnviarConcluir)))
                .addContainerGap())
        );
        pnlRespostaLayout.setVerticalGroup(
            pnlRespostaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlRespostaLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel8)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnEnviarConcluir)
                .addContainerGap(41, Short.MAX_VALUE))
        );

        jPanel1.add(pnlResposta, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 430, 440, 220));

        pnlDetalhe.setBackground(new java.awt.Color(204, 204, 204));
        pnlDetalhe.setBorder(javax.swing.BorderFactory.createTitledBorder(""));
        pnlDetalhe.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(0, 0, 0));
        jLabel11.setText("Valor:");
        pnlDetalhe.add(jLabel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 210, -1, -1));

        jLabel14.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(0, 0, 0));
        jLabel14.setText("Status do pedido:");
        pnlDetalhe.add(jLabel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 420, -1, 30));

        jLabel15.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        jLabel15.setForeground(new java.awt.Color(0, 0, 0));
        jLabel15.setText("Data do pedido:");
        pnlDetalhe.add(jLabel15, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 0, -1, -1));

        jLabel16.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel16.setForeground(new java.awt.Color(0, 0, 0));
        jLabel16.setText("Livro:");
        pnlDetalhe.add(jLabel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 186, 40, 20));

        lblValor.setForeground(new java.awt.Color(0, 0, 0));
        lblValor.setText("totalR$");
        pnlDetalhe.add(lblValor, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 210, -1, -1));

        lblDataCompra.setForeground(new java.awt.Color(0, 0, 0));
        lblDataCompra.setText("data");
        pnlDetalhe.add(lblDataCompra, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 0, 70, -1));

        lblLivros.setForeground(new java.awt.Color(0, 0, 0));
        lblLivros.setText("titulo");
        pnlDetalhe.add(lblLivros, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 186, -1, 20));

        jPanel7.setBackground(new java.awt.Color(51, 102, 255));
        jPanel7.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblNomeCliente.setBackground(new java.awt.Color(0, 0, 0));
        lblNomeCliente.setFont(new java.awt.Font("Courier New", 1, 12)); // NOI18N
        lblNomeCliente.setForeground(new java.awt.Color(0, 0, 0));
        lblNomeCliente.setText("nome");
        jPanel7.add(lblNomeCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 30, -1, -1));
        jPanel7.add(lblFotoCliente, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 50, 60));

        pnlDetalhe.add(jPanel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 30, 270, 60));

        jPanel8.setBackground(new java.awt.Color(51, 102, 255));
        jPanel8.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());
        jPanel8.add(lblFotoVendedor, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 50, 60));

        lblNomeVendedor.setFont(new java.awt.Font("Courier New", 1, 12)); // NOI18N
        lblNomeVendedor.setForeground(new java.awt.Color(0, 0, 0));
        lblNomeVendedor.setText("nome");
        jPanel8.add(lblNomeVendedor, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 30, -1, -1));

        pnlDetalhe.add(jPanel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 110, 270, 60));

        jPanel9.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        lblStatusPedido.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblStatusPedido.setForeground(new java.awt.Color(0, 0, 0));
        lblStatusPedido.setText("Status");
        jPanel9.add(lblStatusPedido, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 0, 80, 30));

        pnlDetalhe.add(jPanel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 420, 90, 30));
        pnlDetalhe.add(jSeparator1, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 260, 270, 20));

        jLabel17.setBackground(new java.awt.Color(0, 0, 0));
        jLabel17.setFont(new java.awt.Font("Arial", 2, 13)); // NOI18N
        jLabel17.setForeground(new java.awt.Color(0, 0, 0));
        jLabel17.setText("Detalhes do pagamento:");
        pnlDetalhe.add(jLabel17, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 240, -1, 20));

        jLabel12.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(0, 0, 0));
        jLabel12.setText("Cliente");
        pnlDetalhe.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, 30));

        jLabel13.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(0, 0, 0));
        jLabel13.setText("Vendedor");
        pnlDetalhe.add(jLabel13, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 94, 60, 20));

        jLabel18.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        jLabel18.setForeground(new java.awt.Color(0, 0, 0));
        jLabel18.setText("Valor total:");
        pnlDetalhe.add(jLabel18, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 320, -1, -1));

        jLabel19.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        jLabel19.setForeground(new java.awt.Color(0, 0, 0));
        jLabel19.setText("Forma de pagamento:");
        pnlDetalhe.add(jLabel19, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 280, -1, -1));

        jLabel20.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        jLabel20.setForeground(new java.awt.Color(0, 0, 0));
        jLabel20.setText("Total de parcelas:");
        pnlDetalhe.add(jLabel20, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 300, -1, -1));

        lblValorTotalPedido.setText("total");
        pnlDetalhe.add(lblValorTotalPedido, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 320, 100, -1));

        lblTotalParcelas.setText("parcelas");
        pnlDetalhe.add(lblTotalParcelas, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 300, 120, -1));

        lblFormaPagamento.setText("forma de pagamento");
        pnlDetalhe.add(lblFormaPagamento, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 280, 130, -1));

        jPanel1.add(pnlDetalhe, new org.netbeans.lib.awtextra.AbsoluteConstraints(1030, 190, 290, 460));

        jPanel6.setBackground(new java.awt.Color(153, 153, 153));
        jPanel6.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("Detalhes do pedido");
        jPanel6.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 10, 140, -1));

        jLabel10.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagens/ver-detalhes.png"))); // NOI18N
        jPanel6.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 0, 40, 50));

        jPanel1.add(jPanel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(1030, 140, 290, 170));

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.ipadx = -8;
        gridBagConstraints.ipady = 64;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        jPanel5.add(jPanel1, gridBagConstraints);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void tblChamadosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblChamadosMouseClicked
        // Verifica se foi clique duplo (2 cliques)
        if (evt.getClickCount() == 2) {
            int linha = tblChamados.getSelectedRow();

            if (linha != -1 && linha < listaChamados.size()) {
                ChamadoDTO selecionado = listaChamados.get(linha);
                exibirDetalhesNaTela(selecionado);
            }
        }
    }//GEN-LAST:event_tblChamadosMouseClicked

    private void cmbFiltroStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbFiltroStatusActionPerformed
        aplicarFiltroTabela();
    }//GEN-LAST:event_cmbFiltroStatusActionPerformed

    private void cmbFiltroPrioridadeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbFiltroPrioridadeActionPerformed
        aplicarFiltroTabela();
    }//GEN-LAST:event_cmbFiltroPrioridadeActionPerformed

    private void btnAtualizarMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnAtualizarMouseClicked
        if (cmbFiltroStatus != null) {
            cmbFiltroStatus.setSelectedIndex(0);
        }
        if (cmbFiltroPrioridade != null) {
            cmbFiltroPrioridade.setSelectedIndex(0);
        }

        // 2. Limpa a seleção e o painel de detalhes enquanto carrega
        tblChamados.clearSelection();
        limparDetalhes();

        // 3. Recarrega os chamados da API
        carregarTabelaChamados();
    }//GEN-LAST:event_btnAtualizarMouseClicked

    private void btnProximaFotoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProximaFotoActionPerformed
        if (indiceAnexoAtual < anexosAtuais.size() - 1) {
            indiceAnexoAtual++;
            carregarImagemAnexoAtual();
        }
    }//GEN-LAST:event_btnProximaFotoActionPerformed

    private void btnFotoAnteriorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFotoAnteriorActionPerformed
        if (indiceAnexoAtual > 0) {
            indiceAnexoAtual--;
            carregarImagemAnexoAtual();
        }
    }//GEN-LAST:event_btnFotoAnteriorActionPerformed

    private void lblFotoChamadoMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_lblFotoChamadoMouseClicked
        if (imagemOriginalAtual != null) {
            abrirImagemAmpliada(imagemOriginalAtual);
        }
    }//GEN-LAST:event_lblFotoChamadoMouseClicked

    private void btnEnviarConcluirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEnviarConcluirActionPerformed
        if (chamadoSelecionadoAtual == null) {
            return;
        }

        String textoResolucao = txtRespostaSuporte.getText().trim();
        if (textoResolucao.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Escreva a resposta antes de finalizar o chamado.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            txtRespostaSuporte.requestFocus();
            return;
        }

        Integer idChamado = chamadoSelecionadoAtual.getIdChamado();
        btnEnviarConcluir.setEnabled(false);
        btnEnviarConcluir.setText("Enviando...");

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                LoginService servico = new LoginService();
                servico.resolverChamado(idChamado, textoResolucao);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();

                    // Mesmo status definido no ChamadoService ("FINALIZADO")
                    chamadoSelecionadoAtual.setStatus("CONCLUIDO");

                    // Atualiza a tabela (badge/cor) e oculta o painel de resposta
                    aplicarFiltroTabela();
                    pnlResposta.setVisible(false);
                    txtRespostaSuporte.setText("");

                    JOptionPane.showMessageDialog(JFrmSuporte.this,
                            "Chamado finalizado e notificação enviada ao usuário!",
                            "Sucesso", JOptionPane.INFORMATION_MESSAGE);

                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(JFrmSuporte.this,
                            "Erro ao finalizar o chamado. Verifique se ele já está em atendimento.",
                            "Erro", JOptionPane.ERROR_MESSAGE);
                } finally {
                    btnEnviarConcluir.setEnabled(true);
                    btnEnviarConcluir.setText("Enviar Notificação e Concluir");
                }
            }
        };

        worker.execute();
    }//GEN-LAST:event_btnEnviarConcluirActionPerformed

    private void btnAtenderChamadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAtenderChamadoActionPerformed
        if (chamadoSelecionadoAtual == null) {
            return;
        }

        Integer idChamado = chamadoSelecionadoAtual.getIdChamado();
        btnAtenderChamado.setEnabled(false);
        btnAtenderChamado.setText("Iniciando...");

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                LoginService servico = new LoginService();
                servico.atenderChamado(idChamado, idSuporteLogado);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    chamadoSelecionadoAtual.setStatus("EM_ANDAMENTO");
                    chamadoSelecionadoAtual.setIdSuporte(idSuporteLogado);

                    // Atualiza a cor na JTable e libera a caixa de resposta
                    aplicarFiltroTabela();
                    btnAtenderChamado.setVisible(false);
                    pnlResposta.setVisible(true);
                    txtRespostaSuporte.setText("");
                    txtRespostaSuporte.requestFocus();

                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(JFrmSuporte.this,
                            "Erro ao iniciar atendimento do chamado.",
                            "Erro", JOptionPane.ERROR_MESSAGE);
                } finally {
                    btnAtenderChamado.setEnabled(true);
                    btnAtenderChamado.setText("Atender Chamado");
                }
            }
        };
        worker.execute();
    }//GEN-LAST:event_btnAtenderChamadoActionPerformed
    private void abrirImagemAmpliada(BufferedImage imgOriginal) {
        javax.swing.JDialog dialog = new javax.swing.JDialog(this, "Visualização do Anexo", true);
        dialog.setDefaultCloseOperation(javax.swing.JDialog.DISPOSE_ON_CLOSE);

        // Pega o tamanho da tela do computador e limita a 85% para caber confortavelmente
        java.awt.Dimension tela = java.awt.Toolkit.getDefaultToolkit().getScreenSize();
        int maxW = (int) (tela.width * 0.85);
        int maxH = (int) (tela.height * 0.85);

        int largOrig = imgOriginal.getWidth();
        int altOrig = imgOriginal.getHeight();

        // Mantém o tamanho original se couber na tela, ou reduz proporcionalmente se for gigante
        double escala = Math.min(1.0, Math.min((double) maxW / largOrig, (double) maxH / altOrig));
        int largFinal = (int) (largOrig * escala);
        int altFinal = (int) (altOrig * escala);

        Image imgAmpliada = imgOriginal.getScaledInstance(largFinal, altFinal, Image.SCALE_SMOOTH);

        javax.swing.JLabel lblZoom = new javax.swing.JLabel(new ImageIcon(imgAmpliada));
        lblZoom.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblZoom.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        lblZoom.setToolTipText("Clique na imagem para fechar");

        // Fecha ao clicar na imagem
        lblZoom.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                dialog.dispose();
            }
        });

        // Fecha também ao apertar a tecla ESC
        dialog.getRootPane().registerKeyboardAction(
                e -> dialog.dispose(),
                javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0),
                javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        dialog.getContentPane().setBackground(Color.DARK_GRAY);
        dialog.add(lblZoom);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void exibirDetalhesNaTela(ChamadoDTO chamado) {
        this.chamadoSelecionadoAtual = chamado;
        pnlDetalhes.setVisible(true);
        lblTituloChamado.setText("Chamado #" + chamado.getIdChamado() + " - " + chamado.getTipoSolicitacao());
        txtDescricaoChamado.setText(chamado.getDescricao());

        // Agora lê direto de getImagens()
        this.anexosAtuais = (chamado.getImagens() != null) ? chamado.getImagens() : new java.util.ArrayList<>();
        this.indiceAnexoAtual = 0;
        carregarImagemAnexoAtual();
        String status = (chamado.getStatus() != null) ? chamado.getStatus().trim().toUpperCase() : "";

        if (status.equals("ABERTO")) {
            // Ainda não foi atendido: mostra apenas o botão "Atender Chamado"
            btnAtenderChamado.setVisible(true);
            btnAtenderChamado.setEnabled(true);
            pnlResposta.setVisible(false);
        } else if (status.equals("EM_ANDAMENTO")) {
            // Já está em atendimento: oculta "Atender" e libera a caixa de mensagem
            btnAtenderChamado.setVisible(false);
            pnlResposta.setVisible(true);
            txtRespostaSuporte.setText("");
            txtRespostaSuporte.requestFocus();
            btnEnviarConcluir.setEnabled(true);
        } else {
            // CONCLUIDO: oculta ambos os controles de ação
            btnAtenderChamado.setVisible(false);
            pnlResposta.setVisible(false);
        }
    }

    private void carregarImagemAnexoAtual() {
        lblFotoChamado.setIcon(null);
        this.imagemOriginalAtual = null;
        lblFotoChamado.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));

        if (anexosAtuais.isEmpty()) {
            lblFotoChamado.setText("Sem imagem anexada");
            btnFotoAnterior.setVisible(false);
            btnProximaFoto.setVisible(false);
            lblContadorFotos.setText("");
            return;
        }

        // Habilita os botões < e > e mostra "1 / 3" quando houver mais de 1 imagem
        boolean temVariasFotos = anexosAtuais.size() > 1;
        btnFotoAnterior.setVisible(temVariasFotos);
        btnProximaFoto.setVisible(temVariasFotos);
        lblContadorFotos.setText(temVariasFotos ? (indiceAnexoAtual + 1) + " / " + anexosAtuais.size() : "");

        String urlFoto = anexosAtuais.get(indiceAnexoAtual);

        if (urlFoto == null || urlFoto.isBlank()) {
            lblFotoChamado.setText("URL da imagem vazia");
            return;
        }

        lblFotoChamado.setText("Carregando foto...");

        new SwingWorker<ImageIcon, Void>() {
            @Override
            protected ImageIcon doInBackground() throws Exception {
                String urlTratada = urlFoto.trim();

                // 1. Garante HTTPS para evitar bloqueio de redirecionamento do HttpURLConnection
                if (urlTratada.startsWith("http://")) {
                    urlTratada = urlTratada.replaceFirst("http://", "https://");
                }

                // 2. Se for Cloudinary, força a entrega em JPG (resolve imagens .webp ou .heic que o ImageIO não lê)
                if (urlTratada.contains("res.cloudinary.com") && urlTratada.contains("/upload/")) {
                    urlTratada = urlTratada.replace("/upload/", "/upload/f_jpg/");
                }

                URL url = new URL(urlTratada);
                HttpURLConnection conexao = (HttpURLConnection) url.openConnection();
                conexao.setRequestProperty("User-Agent", "Mozilla/5.0");
                conexao.setConnectTimeout(5000);
                conexao.setReadTimeout(5000);

                int status = conexao.getResponseCode();
                if (status != HttpURLConnection.HTTP_OK) {
                    System.err.println("Falha HTTP (" + status + ") na URL: " + urlTratada);
                    return null;
                }

                BufferedImage img = ImageIO.read(conexao.getInputStream());
                if (img == null) {
                    System.err.println("ImageIO não suportou o formato da URL: " + urlTratada);
                }
                return (img != null) ? new ImageIcon(img) : null;
            }

            @Override
            protected void done() {
                try {
                    ImageIcon icone = get();
                    if (icone != null) {
                        // 1. Salva a imagem original em alta resolução para o zoom
                        BufferedImage bImage = new BufferedImage(
                                icone.getIconWidth(), icone.getIconHeight(), BufferedImage.TYPE_INT_ARGB);
                        Graphics2D g = bImage.createGraphics();
                        g.drawImage(icone.getImage(), 0, 0, null);
                        g.dispose();
                        imagemOriginalAtual = bImage;

                        // 2. Muda o cursor para "mãozinha" indicando que a foto é clicável
                        lblFotoChamado.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
                        lblFotoChamado.setToolTipText("Clique para ampliar a imagem");

                        // 3. Redimensiona e exibe a miniatura no painel de detalhes
                        int maxW = lblFotoChamado.getWidth() > 0 ? lblFotoChamado.getWidth() : 340;
                        int maxH = lblFotoChamado.getHeight() > 0 ? lblFotoChamado.getHeight() : 215;

                        double escala = Math.min((double) maxW / icone.getIconWidth(), (double) maxH / icone.getIconHeight());
                        int novaLarg = (int) (icone.getIconWidth() * escala);
                        int novaAlt = (int) (icone.getIconHeight() * escala);

                        Image imgRedim = icone.getImage().getScaledInstance(novaLarg, novaAlt, Image.SCALE_SMOOTH);
                        lblFotoChamado.setText("");
                        lblFotoChamado.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
                        lblFotoChamado.setIcon(new ImageIcon(imgRedim));
                    } else {
                        lblFotoChamado.setText("Não foi possível carregar a foto.");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    lblFotoChamado.setText("Erro ao baixar a foto.");
                }
            }
        }.execute();
    }

    private void limparDetalhes() {
        this.chamadoSelecionadoAtual = null;
        lblTituloChamado.setText("Selecione um chamado na tabela");
        txtDescricaoChamado.setText("");
        lblFotoChamado.setIcon(null);
        lblFotoChamado.setText("Nenhuma foto selecionada");
        lblFotoChamado.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        this.imagemOriginalAtual = null;
        this.anexosAtuais.clear();

        btnFotoAnterior.setVisible(false);
        btnProximaFoto.setVisible(false);
        lblContadorFotos.setText("");
        btnAtenderChamado.setVisible(false);
        pnlResposta.setVisible(false);
        txtRespostaSuporte.setText("");
        if (lblNomeCliente != null) {
            lblNomeCliente.setText("Selecione um chamado");
            lblNomeVendedor.setText("-");
            lblStatusPedido.setText("-");
            lblDataCompra.setText("-");
            lblLivros.setText("-");
            lblValor.setText("-");
            // Novos campos de pagamento
            lblFormaPagamento.setText("-");
            lblTotalParcelas.setText("-");
            lblValorTotalPedido.setText("-");

            lblFotoCliente.setIcon(null);
            lblFotoCliente.setText("-");
            lblFotoVendedor.setIcon(null);
            lblFotoVendedor.setText("-");
        }
    }

    private Image tornarImagemCircular(Image imagemOriginal, int diametro) {
        // Cria uma imagem transparente (ARGB) do tamanho exato
        BufferedImage imagemCircular = new BufferedImage(diametro, diametro, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = imagemCircular.createGraphics();

        // Aplica antialiasing para que as bordas do círculo fiquem bem suaves
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        // Desenha o círculo base (máscara)
        g2.fillOval(0, 0, diametro, diametro);

        // Define a regra de composição: a imagem só vai aparecer DENTRO do círculo
        g2.setComposite(AlphaComposite.SrcIn);

        // Redimensiona a imagem original e a desenha sobre a máscara
        Image imagemRedimensionada = imagemOriginal.getScaledInstance(diametro, diametro, Image.SCALE_SMOOTH);
        g2.drawImage(imagemRedimensionada, 0, 0, null);

        g2.dispose();

        return imagemCircular;
    }

    private void estilizarTabelaChamados() {
        // Aumenta um pouco a altura da linha para as cores respirarem melhor
        tblChamados.setRowHeight(28);

        javax.swing.table.DefaultTableCellRenderer renderizadorColorido = new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(
                    javax.swing.JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {

                java.awt.Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
                setFont(getFont().deriveFont(java.awt.Font.BOLD));

                // Mantém a cor padrão de destaque quando a linha estiver selecionada
                if (isSelected) {
                    c.setBackground(table.getSelectionBackground());
                    c.setForeground(table.getSelectionForeground());
                    return c;
                }

                String texto = (value != null) ? value.toString().trim().toUpperCase() : "";

                // Coluna 2: STATUS
                if (column == 2) {
                    switch (texto) {
                        case "ABERTO":
                            c.setBackground(new Color(255, 243, 205)); // Amarelo suave
                            c.setForeground(new Color(133, 100, 4));
                            break;
                        case "EM_ANDAMENTO":
                            c.setBackground(new Color(209, 236, 241)); // Azul claro
                            c.setForeground(new Color(12, 84, 96));
                            break;
                        case "CONCLUIDO":
                        case "CONCLUÍDO":
                            c.setBackground(new Color(212, 237, 218)); // Verde suave
                            c.setForeground(new Color(21, 87, 36));
                            break;
                        default:
                            c.setBackground(Color.WHITE);
                            c.setForeground(Color.BLACK);
                    }
                } // Coluna 3: PRIORIDADE (cores mais intensas)
                else if (column == 3) {
                    switch (texto) {
                        case "ALTA":
                            c.setBackground(new Color(220, 53, 69));   // Vermelho intenso
                            c.setForeground(Color.WHITE);
                            break;
                        case "MÉDIA":
                        case "MEDIA":
                            c.setBackground(new Color(245, 130, 32));  // Laranja vibrante
                            c.setForeground(Color.WHITE);
                            break;
                        case "BAIXA":
                            c.setBackground(new Color(40, 167, 69));   // Verde esmeralda (ou new Color(108, 117, 125) para cinza escuro)
                            c.setForeground(Color.WHITE);
                            break;
                        default:
                            c.setBackground(Color.WHITE);
                            c.setForeground(Color.BLACK);
                    }
                }

                return c;
            }
        };

        // Aplica o renderizador nas colunas de Status (2) e Prioridade (3)
        tblChamados.getColumnModel().getColumn(2).setCellRenderer(renderizadorColorido);
        tblChamados.getColumnModel().getColumn(3).setCellRenderer(renderizadorColorido);

        // Centraliza também a coluna ID (0) e Data (4) para alinhar o visual
        javax.swing.table.DefaultTableCellRenderer centralizado = new javax.swing.table.DefaultTableCellRenderer();
        centralizado.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        tblChamados.getColumnModel().getColumn(0).setCellRenderer(centralizado);
        tblChamados.getColumnModel().getColumn(4).setCellRenderer(centralizado);
    }

    private void carregarImagemDaInternet(String urlTexto, JLabel labelAlvo) {
        if (urlTexto == null || urlTexto.trim().isEmpty()) {
            labelAlvo.setIcon(null);
            labelAlvo.setText("Sem foto");
            return;
        }

        labelAlvo.setText("Carregando...");
        labelAlvo.setIcon(null);

        SwingWorker<ImageIcon, Void> worker = new SwingWorker<>() {
            @Override
            protected ImageIcon doInBackground() throws Exception {
                URL url = new URL(urlTexto);
                Image imagem = ImageIO.read(url);

                // Pega o tamanho atual do JLabel ou define um padrão de 60x60
                int largura = labelAlvo.getWidth() > 0 ? labelAlvo.getWidth() : 60;
                int altura = labelAlvo.getHeight() > 0 ? labelAlvo.getHeight() : 60;
                int diametro = Math.min(largura, altura);

                // Aplica o corte circular
                Image imagemCircular = tornarImagemCircular(imagem, diametro);

                return new ImageIcon(imagemCircular);
            }

            @Override
            protected void done() {
                try {
                    ImageIcon icone = get();
                    labelAlvo.setText(""); // Remove o texto de carregamento
                    labelAlvo.setIcon(icone);
                } catch (Exception e) {
                    labelAlvo.setText("Erro");
                }
            }
        };
        worker.execute();
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new JFrmSuporte().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAtenderChamado;
    private javax.swing.JLabel btnAtualizar;
    private javax.swing.JButton btnEnviarConcluir;
    private javax.swing.JButton btnFotoAnterior;
    private javax.swing.JButton btnProximaFoto;
    private javax.swing.JComboBox<String> cmbFiltroPrioridade;
    private javax.swing.JComboBox<String> cmbFiltroStatus;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JPanel jPanelFiltroChamado;
    private javax.swing.JPanel jPanelFiltroPrioridade;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JLabel lblContadorFotos;
    private javax.swing.JLabel lblDataCompra;
    private javax.swing.JLabel lblFormaPagamento;
    private javax.swing.JLabel lblFotoChamado;
    private javax.swing.JLabel lblFotoCliente;
    private javax.swing.JLabel lblFotoPerfil;
    private javax.swing.JLabel lblFotoVendedor;
    private javax.swing.JLabel lblLivros;
    private javax.swing.JLabel lblNomeAtendente;
    private javax.swing.JLabel lblNomeCliente;
    private javax.swing.JLabel lblNomeVendedor;
    private javax.swing.JLabel lblStatusPedido;
    private javax.swing.JLabel lblTituloChamado;
    private javax.swing.JLabel lblTotalParcelas;
    private javax.swing.JLabel lblValor;
    private javax.swing.JLabel lblValorTotalPedido;
    private javax.swing.JPanel pnlDetalhe;
    private javax.swing.JPanel pnlDetalhes;
    private javax.swing.JPanel pnlResposta;
    private javax.swing.JTable tblChamados;
    private javax.swing.JTextArea txtDescricaoChamado;
    private javax.swing.JTextArea txtRespostaSuporte;
    // End of variables declaration//GEN-END:variables
}
