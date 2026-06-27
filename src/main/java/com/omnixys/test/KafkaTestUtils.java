package com.omnixys.test;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ConsumerFactory;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;

public final class KafkaTestUtils {

    private KafkaTestUtils() {}

    public static <K, V> void sendAndWait(KafkaTemplate<K, V> template, String topic, K key, V value)
            throws Exception {
        template.send(new ProducerRecord<>(topic, key, value)).get(10, TimeUnit.SECONDS);
    }

    public static <K, V> List<ConsumerRecord<K, V>> drainRecords(
            ConsumerFactory<K, V> consumerFactory,
            String topic,
            Duration timeout) {
        var consumer = consumerFactory.createConsumer("test-group", "test-client");
        consumer.subscribe(List.of(topic));
        List<ConsumerRecord<K, V>> records = new CopyOnWriteArrayList<>();
        long deadline = System.nanoTime() + timeout.toNanos();
        while (System.nanoTime() < deadline && records.size() < 10) {
            var polled = consumer.poll(Duration.ofMillis(100));
            polled.forEach(records::add);
        }
        consumer.close();
        return new ArrayList<>(records);
    }
}
