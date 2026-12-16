package es.ugr.dss.dsshop.models;

public class Store {
    private Long id;
    private String name;
    private double latitude;
    private double longitude;

    public Long getId(){
        return id;
    }

    public String getName(){
        return name;
    }

    public double getLatitude(){
        return latitude;
    }

    public double getLongitude(){
        return longitude;
    }
}
