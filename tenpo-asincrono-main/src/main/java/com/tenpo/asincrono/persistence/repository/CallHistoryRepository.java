package com.tenpo.asincrono.persistence.repository;


import com.tenpo.asincrono.persistence.entity.CallHistory;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface CallHistoryRepository extends ReactiveCrudRepository<CallHistory, Long> {

}


