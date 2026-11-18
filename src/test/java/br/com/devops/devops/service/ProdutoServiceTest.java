package br.com.devops.devops.service;

import br.com.devops.devops.entity.Produto;
import br.com.devops.devops.repository.ProdutoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProdutoServiceTest {

    private ProdutoRepository produtoRepository;
    private ProdutoService produtoService;

    @BeforeEach
    void setUp() {
        produtoRepository = mock(ProdutoRepository.class);
        produtoService = new ProdutoService(produtoRepository);
    }

    @Test
    void deveAtualizarQuantidadeEstoque() {
        Produto produto = new Produto();
        produto.setIdProduto(1);
        produto.setQuantidadeEstoque(5);

        when(produtoRepository.findById(1)).thenReturn(Optional.of(produto));
        when(produtoRepository.save(produto)).thenReturn(produto);

        Produto atualizado = produtoService.atualizarQuantidade(1, 12);

        assertSame(produto, atualizado);
        assertEquals(12, atualizado.getQuantidadeEstoque());
        verify(produtoRepository).save(produto);
    }

    @Test
    void deveAtualizarQuantidadeEstoqueParaZero() {
        Produto produto = new Produto();
        produto.setIdProduto(1);
        produto.setQuantidadeEstoque(5);

        when(produtoRepository.findById(1)).thenReturn(Optional.of(produto));
        when(produtoRepository.save(produto)).thenAnswer(invocacao -> {
            Produto produtoParaSalvar = invocacao.getArgument(0);
            assertEquals(0, produtoParaSalvar.getQuantidadeEstoque());
            return produtoParaSalvar;
        });

        Produto atualizado = produtoService.atualizarQuantidade(1, 0);

        assertEquals(0, atualizado.getQuantidadeEstoque());
        verify(produtoRepository).save(produto);
    }

    @Test
    void naoDeveAtualizarQuantidadeNegativa() {
        IllegalArgumentException erro = assertThrows(
                IllegalArgumentException.class,
                () -> produtoService.atualizarQuantidade(1, -1));

        assertEquals("Quantidade em estoque deve ser maior ou igual a zero", erro.getMessage());
        verify(produtoRepository, never()).findById(1);
        verify(produtoRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void naoDeveAtualizarProdutoInexistente() {
        when(produtoRepository.findById(99)).thenReturn(Optional.empty());

        IllegalArgumentException erro = assertThrows(
                IllegalArgumentException.class,
                () -> produtoService.atualizarQuantidade(99, 10));

        assertEquals("Produto não encontrado", erro.getMessage());
        verify(produtoRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }
}
