package br.com.devops.devops.service;

import br.com.devops.devops.entity.Produto;
import br.com.devops.devops.model.CarrinhoItem;
import br.com.devops.devops.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
public class ProdutoService {
    private final ProdutoRepository produtoRepository;

    public ProdutoService(ProdutoRepository produtoRepository) {
        this.produtoRepository = produtoRepository;
    }

    public List<Produto> listarTodos() { return produtoRepository.findAll(); }
    public Optional<Produto> buscarPorId(Integer id) { return produtoRepository.findById(id); }
    public Produto salvar(Produto produto) { return produtoRepository.save(produto); }
    public void deletar(Integer id) { produtoRepository.deleteById(id); }

    public Produto atualizarQuantidade(Integer id, Integer quantidadeEstoque) {
        if (quantidadeEstoque == null || quantidadeEstoque < 0) {
            throw new IllegalArgumentException("Quantidade em estoque deve ser maior ou igual a zero");
        }

        Produto produto = produtoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado"));
        produto.setQuantidadeEstoque(quantidadeEstoque);
        return produtoRepository.save(produto);
    }

    public Produto atualizar(Integer id, Produto dados) {
        Produto produto = produtoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado"));
        produto.setNomeProduto(dados.getNomeProduto());
        produto.setDescricaoProduto(dados.getDescricaoProduto());
        produto.setPrecoProduto(dados.getPrecoProduto());
        produto.setQuantidadeEstoque(dados.getQuantidadeEstoque());
        produto.setImagemProduto(dados.getImagemProduto());
        return produtoRepository.save(produto);
    }

    public void validarEstoque(Produto produto, int quantidade) {
        if (quantidade < 1) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero.");
        }
        if (produto.getQuantidadeEstoque() < quantidade) {
            throw new IllegalArgumentException("Estoque insuficiente para " + produto.getNomeProduto() + ".");
        }
    }

    @Transactional
    public void finalizarCompra(List<CarrinhoItem> itens) {
        if (itens.isEmpty()) {
            throw new IllegalArgumentException("O carrinho está vazio.");
        }
        for (CarrinhoItem item : itens) {
            Produto produto = produtoRepository.findById(item.getProduto().getIdProduto())
                    .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado."));
            validarEstoque(produto, item.getQuantidade());
            produto.setQuantidadeEstoque(produto.getQuantidadeEstoque() - item.getQuantidade());
            produtoRepository.save(produto);
        }
    }
}
