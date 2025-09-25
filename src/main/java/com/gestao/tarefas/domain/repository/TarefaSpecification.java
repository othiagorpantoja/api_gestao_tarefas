package com.gestao.tarefas.domain.repository;

import com.gestao.tarefas.domain.entity.Tarefa;
import com.gestao.tarefas.domain.entity.Usuario;
import com.gestao.tarefas.domain.entity.Projeto;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TarefaSpecification {

    public static Specification<Tarefa> hasTitulo(String titulo) {
        return (root, query, criteriaBuilder) -> {
            if (titulo == null || titulo.trim().isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.like(
                criteriaBuilder.lower(root.get("titulo")),
                "%" + titulo.toLowerCase() + "%"
            );
        };
    }

    public static Specification<Tarefa> hasStatus(Tarefa.StatusTarefa status) {
        return (root, query, criteriaBuilder) -> {
            if (status == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("status"), status);
        };
    }

    public static Specification<Tarefa> hasPrioridade(Tarefa.PrioridadeTarefa prioridade) {
        return (root, query, criteriaBuilder) -> {
            if (prioridade == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("prioridade"), prioridade);
        };
    }

    public static Specification<Tarefa> hasResponsavel(Usuario responsavel) {
        return (root, query, criteriaBuilder) -> {
            if (responsavel == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("responsavel"), responsavel);
        };
    }

    public static Specification<Tarefa> hasProjeto(Projeto projeto) {
        return (root, query, criteriaBuilder) -> {
            if (projeto == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("projeto"), projeto);
        };
    }

    public static Specification<Tarefa> hasCriador(Usuario criador) {
        return (root, query, criteriaBuilder) -> {
            if (criador == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("criador"), criador);
        };
    }

    public static Specification<Tarefa> hasDataLimiteBetween(LocalDate inicio, LocalDate fim) {
        return (root, query, criteriaBuilder) -> {
            if (inicio == null && fim == null) {
                return criteriaBuilder.conjunction();
            }
            if (inicio == null) {
                return criteriaBuilder.lessThanOrEqualTo(root.get("dataLimite"), fim);
            }
            if (fim == null) {
                return criteriaBuilder.greaterThanOrEqualTo(root.get("dataLimite"), inicio);
            }
            return criteriaBuilder.between(root.get("dataLimite"), inicio, fim);
        };
    }

    public static Specification<Tarefa> isAtrasada() {
        return (root, query, criteriaBuilder) -> {
            LocalDate hoje = LocalDate.now();
            return criteriaBuilder.and(
                criteriaBuilder.lessThan(root.get("dataLimite"), hoje),
                criteriaBuilder.notEqual(root.get("status"), Tarefa.StatusTarefa.CONCLUIDA),
                criteriaBuilder.notEqual(root.get("status"), Tarefa.StatusTarefa.CANCELADA)
            );
        };
    }

    public static Specification<Tarefa> isProximaVencimento(int dias) {
        return (root, query, criteriaBuilder) -> {
            LocalDate hoje = LocalDate.now();
            LocalDate proximosDias = hoje.plusDays(dias);
            return criteriaBuilder.and(
                criteriaBuilder.between(root.get("dataLimite"), hoje, proximosDias),
                criteriaBuilder.notEqual(root.get("status"), Tarefa.StatusTarefa.CONCLUIDA),
                criteriaBuilder.notEqual(root.get("status"), Tarefa.StatusTarefa.CANCELADA)
            );
        };
    }

    public static Specification<Tarefa> hasTempoEstimadoBetween(Integer minTempo, Integer maxTempo) {
        return (root, query, criteriaBuilder) -> {
            if (minTempo == null && maxTempo == null) {
                return criteriaBuilder.conjunction();
            }
            if (minTempo == null) {
                return criteriaBuilder.lessThanOrEqualTo(root.get("tempoEstimado"), maxTempo);
            }
            if (maxTempo == null) {
                return criteriaBuilder.greaterThanOrEqualTo(root.get("tempoEstimado"), minTempo);
            }
            return criteriaBuilder.between(root.get("tempoEstimado"), minTempo, maxTempo);
        };
    }

    public static Specification<Tarefa> hasTempoGastoMaiorQue(Integer tempo) {
        return (root, query, criteriaBuilder) -> {
            if (tempo == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.greaterThan(root.get("tempoGasto"), tempo);
        };
    }

    public static Specification<Tarefa> isTarefaPrincipal() {
        return (root, query, criteriaBuilder) -> {
            return criteriaBuilder.isNull(root.get("tarefaPai"));
        };
    }

    public static Specification<Tarefa> isSubtarefa() {
        return (root, query, criteriaBuilder) -> {
            return criteriaBuilder.isNotNull(root.get("tarefaPai"));
        };
    }

    public static Specification<Tarefa> hasComentarios() {
        return (root, query, criteriaBuilder) -> {
            return criteriaBuilder.isNotEmpty(root.get("comentarios"));
        };
    }

    public static Specification<Tarefa> foiCriadaEntre(LocalDate inicio, LocalDate fim) {
        return (root, query, criteriaBuilder) -> {
            if (inicio == null && fim == null) {
                return criteriaBuilder.conjunction();
            }
            if (inicio == null) {
                return criteriaBuilder.lessThanOrEqualTo(root.get("dataCriacao"), fim.atStartOfDay());
            }
            if (fim == null) {
                return criteriaBuilder.greaterThanOrEqualTo(root.get("dataCriacao"), inicio.atStartOfDay());
            }
            return criteriaBuilder.between(root.get("dataCriacao"), inicio.atStartOfDay(), fim.atTime(23, 59, 59));
        };
    }

    public static Specification<Tarefa> foiConcluidaEntre(LocalDate inicio, LocalDate fim) {
        return (root, query, criteriaBuilder) -> {
            if (inicio == null && fim == null) {
                return criteriaBuilder.conjunction();
            }
            if (inicio == null) {
                return criteriaBuilder.and(
                    criteriaBuilder.equal(root.get("status"), Tarefa.StatusTarefa.CONCLUIDA),
                    criteriaBuilder.lessThanOrEqualTo(root.get("dataConclusao"), fim)
                );
            }
            if (fim == null) {
                return criteriaBuilder.and(
                    criteriaBuilder.equal(root.get("status"), Tarefa.StatusTarefa.CONCLUIDA),
                    criteriaBuilder.greaterThanOrEqualTo(root.get("dataConclusao"), inicio)
                );
            }
            return criteriaBuilder.and(
                criteriaBuilder.equal(root.get("status"), Tarefa.StatusTarefa.CONCLUIDA),
                criteriaBuilder.between(root.get("dataConclusao"), inicio, fim)
            );
        };
    }

    // Método para combinar múltiplas specifications
    public static Specification<Tarefa> combine(List<Specification<Tarefa>> specifications) {
        return specifications.stream()
            .reduce(Specification::and)
            .orElse((root, query, criteriaBuilder) -> criteriaBuilder.conjunction());
    }
}
