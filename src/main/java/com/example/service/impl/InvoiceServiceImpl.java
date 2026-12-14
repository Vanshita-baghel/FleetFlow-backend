package com.example.service.impl;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.entity.Trip;
import com.example.repository.TripRepository;
import com.example.service.InvoiceService;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;

@Service
public class InvoiceServiceImpl implements InvoiceService{
    
    @Autowired
    private TripRepository tripRepository;

    public ByteArrayInputStream generateTripInvoice(Long tripId){
        Trip trip= tripRepository.findById(tripId).orElseThrow(()-> new RuntimeException("trip not found!"));

        Document document= new Document();
        ByteArrayOutputStream out= new ByteArrayOutputStream();

        try{
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Paragraph title= new Paragraph("FleetFlow Trip Invoice", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            document.add(new Paragraph(" "));

            //trip info
            document.add(new Paragraph("Trip ID: "+ trip.getTripId()));
            document.add(new Paragraph("From: "+ trip.getFromLocation()));
            document.add(new Paragraph("To: "+ trip.getDestination()));
            document.add(new Paragraph("Vehicle: "+ trip.getVehicle().getVehicleId()));
            document.add(new Paragraph("Driver: "+ trip.getDriver().getName()));
            document.add(new Paragraph("Weight: "+ trip.getMaterialWeight()));
            document.add(new Paragraph("Freight: "+ trip.getFreightAmount()));
            document.add(new Paragraph("Start date: "+ trip.getStartDate()));
            document.add(new Paragraph("End date: "+ trip.getEndDate()));
            document.add(new Paragraph("Status: "+ trip.getStatus()));

            document.add(new Paragraph(" "));
            document.add(new Paragraph("Thank You for using FleetFlow!❤️"));

            document.close();
        }
        catch(Exception e){
            throw new RuntimeException("Error generating bill pdf: "+ e);
        }

        return new ByteArrayInputStream(out.toByteArray());

    }
}
