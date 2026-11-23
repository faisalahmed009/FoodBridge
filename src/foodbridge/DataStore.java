package foodbridge;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.function.Function;

public class DataStore {
    private final Path dataDir;
    public DataStore(){
        this.dataDir=Paths.get("data");
        try{Files.createDirectories(dataDir);}catch(IOException e){throw new RuntimeException("Cannot create data folder",e);}
    }
    public List<String> read(String file){
        Path p=dataDir.resolve(file);
        try{
            if(!Files.exists(p)) Files.createFile(p);
            return Files.readAllLines(p);
        }catch(IOException e){System.out.println("Storage read error: "+e.getMessage());return new ArrayList<>();}
    }
    public void write(String file,List<String> lines){
        try{Files.write(dataDir.resolve(file),lines,StandardOpenOption.CREATE,StandardOpenOption.TRUNCATE_EXISTING);}
        catch(IOException e){System.out.println("Storage write error: "+e.getMessage());}
    }
    public <T> List<T> load(String file,Function<String,T> parser){
        List<T> result=new ArrayList<>();
        for(String line:read(file)){T item=parser.apply(line);if(item!=null)result.add(item);}
        return result;
    }
    public <T> void save(String file,List<T> items,Function<T,String> serializer){
        List<String> lines=new ArrayList<>();
        for(T item:items)lines.add(serializer.apply(item));
        write(file,lines);
    }
}
