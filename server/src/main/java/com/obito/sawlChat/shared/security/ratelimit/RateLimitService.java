package com.obito.sawlChat.shared.security.ratelimit;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RateLimitService {
	private final int capacity = 20;
	private final long minutesDuration = 1;
	private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

	public Bucket resolveBucket(String key) {
		return buckets.computeIfAbsent(key, k -> createBucket());
	}

	public Bucket createBucket() {
		Bandwidth limit = Bandwidth.builder()
				.capacity(capacity)
				.refillGreedy(
						capacity,
						Duration.ofMinutes(minutesDuration))
				.build();

		Bucket bucket = Bucket.builder().addLimit(limit).build();
		return bucket;
	}
}
