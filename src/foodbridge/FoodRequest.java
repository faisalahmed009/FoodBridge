package foodbridge;

import java.time.LocalDateTime;

public class FoodRequest {
    private final String id, foodId, ngoId;
    private final int quantity;
    private final LocalDateTime createdAt;
    private String status;

    public FoodRequest(String id,String foodId,String ngoId,int quantity,
                       LocalDateTime createdAt,String status){
        this.id=id;this.foodId=foodId;this.ngoId=ngoId;this.quantity=quantity;
        this.createdAt=createdAt;this.status=status;
    }
    public String getId(){return id;} public String getFoodId(){return foodId;}
    public String getNgoId(){return ngoId;} public int getQuantity(){return quantity;}
    public String getStatus(){return status;} public void setStatus(String s){status=s;}
    public LocalDateTime getCreatedAt(){return createdAt;}

    public String toDataLine(){
        return String.join("|",Codec.enc(id),Codec.enc(foodId),Codec.enc(ngoId),
            Integer.toString(quantity),Codec.enc(createdAt.toString()),Codec.enc(status));
    }
    public static FoodRequest fromDataLine(String line){
        try{String[] p=line.split("\\|",-1);if(p.length!=6)return null;
            return new FoodRequest(Codec.dec(p[0]),Codec.dec(p[1]),Codec.dec(p[2]),
                Integer.parseInt(p[3]),LocalDateTime.parse(Codec.dec(p[4])),Codec.dec(p[5]));
        }catch(Exception e){return null;}
    }
}
