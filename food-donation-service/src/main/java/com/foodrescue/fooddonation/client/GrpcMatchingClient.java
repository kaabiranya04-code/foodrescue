package com.foodrescue.fooddonation.client;

import com.foodrescue.fooddonation.grpc.generated.MatchRequest;
import com.foodrescue.fooddonation.grpc.generated.MatchResponse;
import com.foodrescue.fooddonation.grpc.generated.MatchingServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Client gRPC (unary) avec deadline ; traduit les codes gRPC en résultats métier. */
@Component
public class GrpcMatchingClient implements MatchingApi, DisposableBean {

    private final ManagedChannel channel;
    private final MatchingServiceGrpc.MatchingServiceBlockingStub stub;
    private final long deadlineMs;

    public GrpcMatchingClient(@Value("${matching.grpc.host:localhost}") String host,
                              @Value("${matching.grpc.port:9090}") int port,
                              @Value("${matching.grpc.deadline-ms:2000}") long deadlineMs) {
        this.channel = ManagedChannelBuilder.forAddress(host, port).usePlaintext().build();
        this.stub = MatchingServiceGrpc.newBlockingStub(channel);
        this.deadlineMs = deadlineMs;
    }

    @Override
    public MatchOutcome findBestMatch(MatchCommand command) {
        MatchRequest request = MatchRequest.newBuilder()
                .setDonationId(command.donationId())
                .setFoodType(command.foodType())
                .setQuantityKg(command.quantityKg())
                .setRegion(command.region())
                .setHoursBeforeExpiry(command.hoursBeforeExpiry())
                .build();
        try {
            MatchResponse response = stub.withDeadlineAfter(deadlineMs, TimeUnit.MILLISECONDS)
                    .findBestMatch(request);
            return MatchOutcome.matched(response.getCharityId(), response.getCharityName(), response.getScore());
        } catch (StatusRuntimeException e) {
            if (e.getStatus().getCode() == Status.Code.NOT_FOUND) {
                return MatchOutcome.noMatch();
            }
            throw new MatchingUnavailableException(
                    "Service de matching indisponible (" + e.getStatus().getCode() + ")", e);
        }
    }

    @Override
    public void destroy() {
        channel.shutdown();
    }
}
