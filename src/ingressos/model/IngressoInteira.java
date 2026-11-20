package ingressos.model;

import ingressos.exception.DadoInvalidoException;
import ingressos.exception.NegocioException;
import ingressos.exception.TransicaoInvalidaException;
import java.time.LocalDateTime;

public class IngressoInteira extends Ingresso {
    private int transferencias;

    public IngressoInteira(int id, int eventoId, int clienteId, int numeroLote, double precoLote, LocalDateTime dataReserva) {
        super(id, eventoId, clienteId, numeroLote, precoLote, dataReserva);
        this.transferencias = 0;
    }

    @Override
    public double calcularValor() {
        return getPrecoLote();
    }

    @Override
    public void transferirPara(int novoClienteId) {
        if (getStatus() != StatusIngresso.PAGO) {
            throw new TransicaoInvalidaException("Só ingresso PAGO pode ser transferido");
        }
        if (transferencias >= 1) {
            throw new NegocioException("Este ingresso já foi transferido uma vez");
        }
        if (novoClienteId == getClienteId()) {
            throw new DadoInvalidoException("O ingresso já pertence a este cliente");
        }
        alterarTitular(novoClienteId);
        transferencias++;
    }

    public int getTransferencias() {
        return transferencias;
    }
}