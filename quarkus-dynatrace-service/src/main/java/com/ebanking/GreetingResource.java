package com.ebanking;

import io.opentelemetry.api.metrics.LongCounter;
import io.opentelemetry.api.metrics.Meter;
import jakarta.annotation.PostConstruct;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.Tracer;
import jakarta.inject.Inject;
import org.eclipse.microprofile.opentracing.Traced;

@Path("/hello")
public class GreetingResource {

    @Inject
    Tracer tracer; // Inject OpenTelemetry Tracer

    @Inject
    Meter meter;

    private LongCounter helloCounter;

    @PostConstruct
    void setupMetrics() {
        helloCounter = meter.counterBuilder("hello_endpoint_calls")
                .setDescription("Counts the number of calls to the /hello endpoint")
                .setUnit("1")
                .build();
    }

    @GET
    @Traced
    public String hello() {
        Span span = tracer.spanBuilder("custom-business-logic").startSpan();
        try {
            helloCounter.add(1); // Increment the custom counter
            span.setAttribute("user.name", "john.doe");
            doSomeWork(span);
            return "Hello from Quarkus with tracing!";
        } finally {
            span.end();
        }
    }

    private void doSomeWork(Span span) {
       System.out.println("*****************************");
        String x = span.getSpanContext().getSpanId();
        System.out.println("Span ID: " + x);
       System.out.println("*****************************");
    }
}