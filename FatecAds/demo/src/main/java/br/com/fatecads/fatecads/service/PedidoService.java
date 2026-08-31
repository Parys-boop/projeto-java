package br.com.fatecads.fatecads.service;

import br.com.fatecads.fatecads.entity.Pedido;
import br.com.fatecads.fatecads.repository.PedidoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class PedidoService {

    @Autowired
    private PedidoRepository pedidoRepository;

    public List<Pedido> listarTodos() {
        return pedidoRepository.findAll();
    }

    public Optional<Pedido> buscarPorId(Integer idPedido) {
        return pedidoRepository.findById(idPedido);
    }

    @Transactional
    public Pedido salvar(Pedido pedido) {
        if (pedido.getDataPedido() == null) {
            pedido.setDataPedido(LocalDate.now());
        }

        return pedidoRepository.save(pedido);
    }

    @Transactional
    public void excluirPorId(Integer idPedido) {
        pedidoRepository.deleteById(idPedido);
    }
}
