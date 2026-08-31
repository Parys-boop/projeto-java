package br.com.devops.devops.controller;

import br.com.devops.devops.entity.Produto;
import br.com.devops.devops.service.ProdutoService;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/produto")
public class ProdutoController {

    private static final String PASTA_UPLOAD = "uploads/produtos/";

    private final ProdutoService produtoService;

    public ProdutoController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    @GetMapping("/listar")
    public String listar(Model model) {
        model.addAttribute("produtos", produtoService.listarTodos());
        return "produto/listarProdutos";
    }

    @GetMapping("/formulario")
    public String formulario(Model model) {
        model.addAttribute("produto", new Produto());
        return "produto/formularioProduto";
    }

    //Salva o cadastro do produto
    @PostMapping("/salvar")
    public String salvar(Produto produto, @RequestParam(value = "arquivoImagem", required = false) MultipartFile arquivoImagem,
            RedirectAttributes redirectAttributes) {
        salvarImagem(produto, arquivoImagem);
        produtoService.salvar(produto);
        redirectAttributes.addFlashAttribute("mensagem", "Produto salvo com sucesso!");
        return "redirect:/produto/listar";
    }
    
    //Busca um produto para ser editado por ID
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model, RedirectAttributes redirectAttributes) {
        return produtoService.buscarPorId(id).map(produto -> {
            model.addAttribute("produto", produto);
            return "produto/formularioProduto";
        }).orElseGet(() -> {
            redirectAttributes.addFlashAttribute("erro", "Produto não encontrado.");
            return "redirect:/produto/listar";
        });
    }
    //Atualiza um produto por ID
    @PostMapping("/atualizar/{id}")
    public String atualizar(@PathVariable Integer id, Produto produto,
            @RequestParam(value = "arquivoImagem", required = false) MultipartFile arquivoImagem, RedirectAttributes redirectAttributes) {
        if (arquivoImagem == null || arquivoImagem.isEmpty()) {
            produtoService.buscarPorId(id).ifPresent(produtoSalvo -> produto.setImagemProduto(produtoSalvo.getImagemProduto()));
        } else {
            salvarImagem(produto, arquivoImagem);
        }
        produtoService.atualizar(id, produto);
        redirectAttributes.addFlashAttribute("mensagem", "Produto atualizado com sucesso!");
        return "redirect:/produto/listar";
    }

    @PostMapping("/atualizar-quantidade/{id}")
    public String atualizarQuantidade(@PathVariable Integer id,
            @RequestParam Integer quantidadeEstoque,
            RedirectAttributes redirectAttributes) {
        try {
            produtoService.atualizarQuantidade(id, quantidadeEstoque);
            redirectAttributes.addFlashAttribute("mensagem", "Quantidade do produto atualizada com sucesso!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/produto/listar";
    }

    //Metodo para excluir um produto por ID
    @GetMapping("/deletar/{id}")
    public String deletar(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        produtoService.deletar(id);
        redirectAttributes.addFlashAttribute("mensagem", "Produto deletado com sucesso!");
        return "redirect:/produto/listar";
    }

    private void salvarImagem(Produto produto, MultipartFile arquivoImagem) {
        if (arquivoImagem == null || arquivoImagem.isEmpty()) {
            return;
        }

        try {
            Path pasta = Paths.get("").toAbsolutePath().resolve(PASTA_UPLOAD);
            Files.createDirectories(pasta);

            String nomeOriginal = arquivoImagem.getOriginalFilename();
            String extensao = "";
            if (nomeOriginal != null && nomeOriginal.contains(".")) {
                extensao = nomeOriginal.substring(nomeOriginal.lastIndexOf("."));
            }

            String nomeArquivo = UUID.randomUUID().toString() + extensao;
            Path caminhoArquivo = pasta.resolve(nomeArquivo);
            arquivoImagem.transferTo(caminhoArquivo.toAbsolutePath().toFile());
            produto.setImagemProduto(nomeArquivo);
        } catch (IOException e) {
            throw new RuntimeException("Erro ao salvar imagem do produto", e);
        }
    }
}
