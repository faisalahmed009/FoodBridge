package foodbridge;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

public class FoodItem {
    private final String id, donorId, name, category, location, notes;
    private final int quantity;
    private final String unit;
    private final LocalDateTime expiry;
    private String status;

    public FoodItem(String id, String donorId, String name, String category,
                    int quantity, String unit, LocalDateTime expiry,
                    String location, String notes, String status) {
        this.id=id; this.donorId=donorId; this.name=name; this.category=category;
        this.quantity=quantity; this.unit=unit; this.expiry=expiry;
        this.location=location; this.notes=notes; this.status=status;
    }

    public String getId(){return id;} public String getDonorId(){return donorId;}
    public String getName(){return name;} public String getCategory(){return category;}
    public int getQuantity(){return quantity;} public String getUnit(){return unit;}
    public LocalDateTime getExpiry(){return expiry;} public String getLocation(){return location;}
    public String getNotes(){return notes;} public String getStatus(){return status;}
    public void setStatus(String status){this.status=status;}

    public boolean isExpired(){return !expiry.isAfter(LocalDateTime.now());}

    public String toDataLine(){
        return String.join("|", Codec.enc(id),Codec.enc(donorId),Codec.enc(name),
            Codec.enc(category),Integer.toString(quantity),Codec.enc(unit),
            Codec.enc(expiry.toString()),Codec.enc(location),Codec.enc(notes),Codec.enc(status));
    }
    public static FoodItem fromDataLine(String line){
        try{
            String[] p=line.split("\\|",-1); if(p.length!=10)return null;
            return new FoodItem(Codec.dec(p[0]),Codec.dec(p[1]),Codec.dec(p[2]),
                Codec.dec(p[3]),Integer.parseInt(p[4]),Codec.dec(p[5]),
                LocalDateTime.parse(Codec.dec(p[6])),Codec.dec(p[7]),Codec.dec(p[8]),Codec.dec(p[9]));
        }catch(Exception e){return null;}
    }
}
