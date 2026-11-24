package com.twitter.twitter.service;

import java.util.concurrent.Callable;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

final class BlockingIo {

    private BlockingIo() {
    }

    static <T> Mono<T> call(Callable<T> task) {
        return Mono.fromCallable(task).subscribeOn(Schedulers.boundedElastic());
    }
}
