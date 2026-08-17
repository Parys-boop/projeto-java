package br.com.fatecads.fatecads.controller;

import br.com.fatecads.fatecads.entity.Produto;
import br.com.fatecads.fatecads.service.ProdutoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/produtos")
public class ProdutoController {

    @Autowired
    private ProdutoService produtoService;

    @GetMapping({"", "/listar"})
    public String listarProdutos(Model model) {
        model.addAttribute("listaProdutos", produtoService.listarTodos());
        return "produtos/lista";
    }

    @GetMapping("/novo")
    public String novoProduto(Model model) {
        model.addAttribute("produto", new Produto());
        return "produtos/formulario";
    }

    @GetMapping("/editar/{id}")
    public String editarProduto(@PathVariable("id") Integer idProduto, Model model) {
        Produto produto = produtoService.buscarPorId(idProduto).orElseGet(Produto::new);
        model.addAttribute("produto", produto);
        return "produtos/formulario";
    }

    @PostMapping("/salvar")
    public String salvarProduto(Produto produto) {
        produtoService.salvar(produto);
        return "redirect:/produtos";
    }

    @PostMapping("/excluir/{id}")
    public String excluirProduto(@PathVariable("id") Integer idProduto) {
        produtoService.excluirPorId(idProduto);
        return "redirect:/produtos";
    }
}
