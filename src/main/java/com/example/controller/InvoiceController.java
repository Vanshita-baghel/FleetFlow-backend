package com.example.controller;

import java.io.InputStream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.service.InvoiceService;

@RestController
@RequestMapping("/api/invoice")
public class InvoiceController {

    @Autowired
    private InvoiceService invoiceService;

    @GetMapping("/trip/{tripId}")
    public ResponseEntity<byte[]> getInvoice(@PathVariable Long tripId){
        InputStream pdf= invoiceService.generateTripInvoice(tripId);

        HttpHeaders headers= new HttpHeaders();

        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment()
                                        .filename("trip_"+tripId+"_invoice.pdf")
                                        .build()
        );
        try{
            byte[] pdfBytes= pdf.readAllBytes();
            return ResponseEntity.ok().headers(headers).body(pdfBytes);
        }
        catch(Exception e){
            throw new RuntimeException("Error reading PDF");
        }
    }
    
}
