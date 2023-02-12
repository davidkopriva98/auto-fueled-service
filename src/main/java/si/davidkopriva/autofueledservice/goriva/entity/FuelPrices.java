package si.davidkopriva.autofueledservice.goriva.entity;

public record FuelPrices(
    Double petrol95,
    Double petrol98,
    Double petrol100,
    Double dizel,
    Double dizelPremium,
    Double lgp,
    String name) {}
