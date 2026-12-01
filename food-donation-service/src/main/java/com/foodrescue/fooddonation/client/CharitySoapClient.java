package com.foodrescue.fooddonation.client;

import com.foodrescue.fooddonation.soap.generated.IssueReceiptRequest;
import com.foodrescue.fooddonation.soap.generated.IssueReceiptResponse;
import com.foodrescue.fooddonation.soap.generated.RegisterDonationRequest;
import com.foodrescue.fooddonation.soap.generated.RegisterDonationResponse;
import com.foodrescue.fooddonation.soap.generated.VerifyCharityRequest;
import com.foodrescue.fooddonation.soap.generated.VerifyCharityResponse;
import com.foodrescue.fooddonation.util.XmlDates;
import java.math.BigDecimal;
import org.springframework.stereotype.Component;
import org.springframework.ws.client.core.WebServiceTemplate;
import org.springframework.ws.soap.client.SoapFaultClientException;

/** Client SOAP du partenaire : marshalling JAXB (classes générées depuis le XSD). */
@Component
public class CharitySoapClient implements CharityApi {

    private final WebServiceTemplate template;

    public CharitySoapClient(WebServiceTemplate charityWebServiceTemplate) {
        this.template = charityWebServiceTemplate;
    }

    @Override
    public boolean isApproved(String charityId) {
        VerifyCharityRequest request = new VerifyCharityRequest();
        request.setCharityId(charityId);
        VerifyCharityResponse response = (VerifyCharityResponse) send(request);
        return response.isApproved();
    }

    @Override
    public String register(CharityRequest r) {
        RegisterDonationRequest request = new RegisterDonationRequest();
        request.setDonationId(r.donationId());
        request.setCharityId(r.charityId());
        request.setRestaurantName(r.restaurantName());
        request.setFoodType(r.foodType());
        request.setQuantityKg(BigDecimal.valueOf(r.quantityKg()));
        request.setDonationDate(XmlDates.toXmlDate(r.donationDate()));
        RegisterDonationResponse response = (RegisterDonationResponse) send(request);
        return response.getRegistrationId();
    }

    @Override
    public String issueReceipt(String registrationId) {
        IssueReceiptRequest request = new IssueReceiptRequest();
        request.setRegistrationId(registrationId);
        IssueReceiptResponse response = (IssueReceiptResponse) send(request);
        return response.getReceiptNumber();
    }

    private Object send(Object request) {
        try {
            return template.marshalSendAndReceive(request);
        } catch (SoapFaultClientException e) {
            String code = e.getFaultCode() == null ? "" : e.getFaultCode().getLocalPart();
            if ("Client".equals(code) || "Sender".equals(code)) {
                throw new CharityBusinessException(e.getFaultStringOrReason());
            }
            throw e; // Fault "Server" : vraie panne, comptée par le circuit breaker
        }
    }
}
