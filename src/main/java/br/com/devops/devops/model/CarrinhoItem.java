package br.com.devops.devops.model;

import java.math.BigDecimal;

import br.com.devops.devops.entity.Produto;
import lombok.Getter;

@Getter
public class CarrinhoItem {
    private final Produto produto;
    private int quantidade;

    public CarrinhoItem(Produto produto, int quantidade) {
        this.produto = produto;
        this.quantidade = quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public BigDecimal getSubtotal() {
        return produto.getPrecoProduto().multiply(BigDecimal.valueOf(quantidade));
    }
}
