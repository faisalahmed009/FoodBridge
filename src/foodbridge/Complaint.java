package foodbridge;

import java.time.LocalDateTime;

public class Complaint {
    private final String id, userId, message;
    private final LocalDateTime createdAt;
    private String status, adminNote;

    public Complaint(String id,String userId,String message,LocalDateTime createdAt,
                     String status,String adminNote){
        this.id=id;this.userId=userId;this.message=message;this.createdAt=createdAt;
        this.status=status;this.adminNote=adminNote;
    }
    public String getId(){return id;} public String getUserId(){return userId;}
    public String getMessage(){return message;} public String getStatus(){return status;} public LocalDateTime getCreatedAt(){return createdAt;}
    public String getAdminNote(){return adminNote;}
    public void resolve(String note){status="RESOLVED";adminNote=note;}
    public String toDataLine(){
        return String.join("|",Codec.enc(id),Codec.enc(userId),Codec.enc(message),
            Codec.enc(createdAt.toString()),Codec.enc(status),Codec.enc(adminNote));
    }
    public static Complaint fromDataLine(String line){
        try{String[] p=line.split("\\|",-1);if(p.length!=6)return null;
            return new Complaint(Codec.dec(p[0]),Codec.dec(p[1]),Codec.dec(p[2]),
                LocalDateTime.parse(Codec.dec(p[3])),Codec.dec(p[4]),Codec.dec(p[5]));
        }catch(Exception e){return null;}
    }
}
