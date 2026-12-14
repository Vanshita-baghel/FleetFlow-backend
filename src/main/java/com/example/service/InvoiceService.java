package com.example.service;

import java.io.ByteArrayInputStream;

public interface InvoiceService {
    
    ByteArrayInputStream generateTripInvoice(Long tripId);
}
