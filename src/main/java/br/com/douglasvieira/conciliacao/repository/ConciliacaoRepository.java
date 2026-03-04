package br.com.douglasvieira.conciliacao.repository;

import br.com.douglasvieira.conciliacao.domain.Conciliacao;
import br.com.douglasvieira.conciliacao.enums.StatusConciliacao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ConciliacaoRepository extends MongoRepository<Conciliacao, String> {

    Page<Conciliacao> findByStatus(StatusConciliacao status, Pageable pageable);
}
