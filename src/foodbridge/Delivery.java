package foodbridge;

import java.time.LocalDateTime;

public class Delivery {
    private final String id, requestId, volunteerId;
    private String status;
    private final LocalDateTime assignedAt;

    public Delivery(String id,String requestId,String volunteerId,String status,LocalDateTime assignedAt){
        this.id=id;this.requestId=requestId;this.volunteerId=volunteerId;
        this.status=status;this.assignedAt=assignedAt;
    }
    public String getId(){return id;} public String getRequestId(){return requestId;}
    public String getVolunteerId(){return volunteerId;} public String getStatus(){return status;} public LocalDateTime getAssignedAt(){return assignedAt;}
    public void setStatus(String status){this.status=status;}
    public String toDataLine(){
        return String.join("|",Codec.enc(id),Codec.enc(requestId),Codec.enc(volunteerId),
            Codec.enc(status),Codec.enc(assignedAt.toString()));
    }
    public static Delivery fromDataLine(String line){
        try{String[] p=line.split("\\|",-1);if(p.length!=5)return null;
            return new Delivery(Codec.dec(p[0]),Codec.dec(p[1]),Codec.dec(p[2]),
                Codec.dec(p[3]),LocalDateTime.parse(Codec.dec(p[4])));
        }catch(Exception e){return null;}
    }
}
