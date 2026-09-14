package br.com.devops.devops.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import br.com.devops.devops.entity.Produto;

public class Carrinho {
    private final List<CarrinhoItem> itens = new ArrayList<>();

    public List<CarrinhoItem> getItens() {
        return itens;
    }

    public void adicionar(Produto produto, int quantidade) {
        CarrinhoItem item = itens.stream()
                .filter(atual -> atual.getProduto().getIdProduto().equals(produto.getIdProduto()))
                .findFirst()
                .orElse(null);
        if (item == null) {
            itens.add(new CarrinhoItem(produto, quantidade));
        } else {
            item.setQuantidade(item.getQuantidade() + quantidade);
        }
    }

    public void atualizar(Integer produtoId, int quantidade) {
        itens.stream()
                .filter(item -> item.getProduto().getIdProduto().equals(produtoId))
                .findFirst()
                .ifPresent(item -> item.setQuantidade(quantidade));
        itens.removeIf(item -> item.getQuantidade() <= 0);
    }

    public void remover(Integer produtoId) {
        itens.removeIf(item -> item.getProduto().getIdProduto().equals(produtoId));
    }

    public BigDecimal getTotal() {
        return itens.stream().map(CarrinhoItem::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public int getQuantidadeItens() {
        return itens.stream().mapToInt(CarrinhoItem::getQuantidade).sum();
    }

    public int getQuantidadeDoProduto(Integer produtoId) {
        return itens.stream()
                .filter(item -> item.getProduto().getIdProduto().equals(produtoId))
                .mapToInt(CarrinhoItem::getQuantidade)
                .findFirst()
                .orElse(0);
    }

    public void limpar() {
        itens.clear();
    }
}
