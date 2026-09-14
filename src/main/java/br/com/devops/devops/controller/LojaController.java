package br.com.devops.devops.controller;

import br.com.devops.devops.entity.Produto;
import br.com.devops.devops.model.Carrinho;
import br.com.devops.devops.service.ProdutoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class LojaController {
    private static final String CARRINHO = "carrinho";
    private final ProdutoService produtoService;

    public LojaController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    @GetMapping("/catalogo")
    public String catalogo(Model model, HttpSession session) {
        model.addAttribute("produtos", produtoService.listarTodos());
        model.addAttribute("carrinho", obterCarrinho(session));
        return "loja/catalogo";
    }

    @PostMapping("/carrinho/adicionar/{id}")
    public String adicionar(@PathVariable Integer id, @RequestParam(defaultValue = "1") int quantidade,
            HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            Produto produto = produtoService.buscarPorId(id)
                    .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado."));
            Carrinho carrinho = obterCarrinho(session);
            produtoService.validarEstoque(produto, carrinho.getQuantidadeDoProduto(id) + quantidade);
            carrinho.adicionar(produto, quantidade);
            redirectAttributes.addFlashAttribute("mensagem", "Produto adicionado ao carrinho.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/catalogo";
    }

    @GetMapping("/carrinho")
    public String carrinho(Model model, HttpSession session) {
        model.addAttribute("carrinho", obterCarrinho(session));
        return "loja/carrinho";
    }

    @PostMapping("/carrinho/atualizar/{id}")
    public String atualizar(@PathVariable Integer id, @RequestParam int quantidade, HttpSession session,
            RedirectAttributes redirectAttributes) {
        try {
            Produto produto = produtoService.buscarPorId(id)
                    .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado."));
            if (quantidade < 0) {
                throw new IllegalArgumentException("A quantidade não pode ser negativa.");
            }
            if (quantidade > 0) {
                produtoService.validarEstoque(produto, quantidade);
            }
            obterCarrinho(session).atualizar(id, quantidade);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/carrinho";
    }

    @PostMapping("/carrinho/remover/{id}")
    public String remover(@PathVariable Integer id, HttpSession session) {
        obterCarrinho(session).remover(id);
        return "redirect:/carrinho";
    }

    @PostMapping("/carrinho/finalizar")
    public String finalizar(HttpSession session, RedirectAttributes redirectAttributes) {
        Carrinho carrinho = obterCarrinho(session);
        try {
            produtoService.finalizarCompra(carrinho.getItens());
            carrinho.limpar();
            redirectAttributes.addFlashAttribute("mensagem", "Compra finalizada com sucesso.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/carrinho";
    }

    private Carrinho obterCarrinho(HttpSession session) {
        Carrinho carrinho = (Carrinho) session.getAttribute(CARRINHO);
        if (carrinho == null) {
            carrinho = new Carrinho();
            session.setAttribute(CARRINHO, carrinho);
        }
        return carrinho;
    }
}
