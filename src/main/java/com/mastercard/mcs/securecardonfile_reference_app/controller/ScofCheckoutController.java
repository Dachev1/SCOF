package com.mastercard.mcs.securecardonfile_reference_app.controller;

import java.io.IOException;
import java.net.URISyntaxException;
import java.security.GeneralSecurityException;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.mastercard.mcs.securecardonfile_reference_app.service.MasterCardScofCheckoutService;
import com.mcs.securecardonfile.checkout.model.CheckoutRequest;

import jakarta.servlet.http.HttpServletRequest;

@RestController
public class ScofCheckoutController {

    private final MasterCardScofCheckoutService checkoutService;

    public ScofCheckoutController(MasterCardScofCheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    @PostMapping("/transaction/credentials")
    public ResponseEntity<Object> transactionCredentials(@RequestBody CheckoutRequest checkoutRequest,
            HttpServletRequest request) throws URISyntaxException, IOException, GeneralSecurityException {

        final String flowId = request.getHeader("X-SRC-CX-FLOW-ID");
        final String responseHost = request.getHeader("X-SRC-RESPONSE-HOST");

        return checkoutService.customFetchTransactionCredentials(checkoutRequest, flowId, responseHost);
    }
}
