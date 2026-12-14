package com.daragetsu.figurines.utility;

import com.daragetsu.figurines.Figurines;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.nio.file.FileVisitOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.stream.Stream;

//SORRY TO WHOMEVER MIGHT FIND THIS
//WHY DO WE NEED SO MANY TRYS!?
@SuppressWarnings("ResultOfMethodCallIgnored")
public class OBJHandler {
    public static void HandleOBJ(File world){
        File OBJFolder = new File(world, Figurines.MODID+"/objmtl");
        if(!OBJFolder.exists()){
            OBJFolder.mkdirs();
            return;
        }
        ArrayList<OBJECT> objects = getObjects(world);
        handleBlockstates(objects, world);
        for(OBJECT obj : objects){
            ArrayList<String> MTLSTRINGS = new ArrayList<>();
            StringBuilder builder = new StringBuilder();
            File main = new File(world, "generated/"+Figurines.MODID+"/resources/assets/"+Figurines.MODID);
            try(BufferedReader reader = new BufferedReader(new FileReader(obj.mtl))) {
                String line;
                while((line = reader.readLine())!=null){
                    if(line.contains("map_Kd")){
                        String toEdit = line.substring("map_Kd ".length());
                        String file = toEdit.substring(toEdit.lastIndexOf("/")+1);
                        String s = "map_Kd #"+file.toLowerCase()+"\n";
                        builder.append(s);
                        MTLSTRINGS.add(file.toLowerCase());
                    }else{
                        String s = line+"\n";
                        builder.append(s);
                    }
                }
            }catch (Exception e){
                e.printStackTrace();
            }

            String[] array = builder.toString().split("\n");
            StringBuilder newBuilder = new StringBuilder();
            for(int i = 0; i < array.length; i++){
                String s = array[i];
                if((s.isBlank() && i != 2)){
                    String last = array[i-1];
                    if(!last.contains("map_")){
                        String toAppend = "map_Kd #"+MTLSTRINGS.getFirst()+"\n";
                        newBuilder.append(toAppend);
                    }
                }
                newBuilder.append(s+"\n");
            }
            if(!array[array.length-1].contains("map_")){
                String toAppend = "map_Kd #"+MTLSTRINGS.getFirst()+"\n";
                newBuilder.append(toAppend);
            }

            File f = new File(main, "models/obj/"+obj.folderName);
            f.mkdirs();
            try(FileWriter writer = new FileWriter(new File(f, obj.mtl.getName()))) {
                writer.write(newBuilder.toString());
            }catch (Exception e){
                e.printStackTrace();
            }
            try{
                Files.copy(obj.obj.toPath(), new File(main, "models/obj/"+obj.folderName+"/"+obj.obj.getName()).toPath());
            }catch (Exception e){
                e.printStackTrace();
            }
            File t = new File(main, "textures/block/"+obj.folderName);
            t.mkdirs();
            for(File fil : obj.textures){
                try{
                    Files.copy(fil.toPath(), new File(main, "textures/block/"+obj.folderName+"/"+fil.getName().toLowerCase()).toPath());
                }catch (Exception e){
                    e.printStackTrace();
                }
            }
            handleJSON(world, obj.obj, obj.folderName, MTLSTRINGS);
        }
        Figurines.numOfObjs = objects.size();
    }
    private static ArrayList<OBJECT> getObjects(File world){
        File OBJFolder = new File(world, Figurines.MODID+"/objmtl");
        ArrayList<OBJECT> objects = new ArrayList<>();
        try(Stream<Path> stream = Files.walk(OBJFolder.toPath(), FileVisitOption.FOLLOW_LINKS)) {
            stream.forEach((e)->{
                String filename = e.toFile().getAbsolutePath();
                int n = filename.lastIndexOf('.');
                if(n==-1)return;
                String extension =  filename.substring(n + 1);
                if(!(extension.equals("obj")))return;
                File file = e.toFile();
                String foldername = "";
                if(file.getParent().contains("/")){
                    foldername = file.getParent().substring(file.getParent().lastIndexOf("/")+1);
                }else{
                    foldername = file.getParent().substring(file.getParent().lastIndexOf("\\")+1);
                }
                File texturesFolder = new File(world, Figurines.MODID+"/textures/"+foldername);
                objects.add(
                        new OBJECT(
                                foldername,
                                file,
                                new File(
                                        file.getAbsolutePath().substring(0, file.getAbsolutePath().lastIndexOf('.'))+".mtl"), getTextures(texturesFolder)));
            });
        }catch (Exception e){
            e.printStackTrace();
        }
        return objects;
    }
    private static ArrayList<File> getTextures(File texturesFolder){
        ArrayList<File> textures = new ArrayList<>();
        try(Stream<Path> stream = Files.walk(texturesFolder.toPath(), FileVisitOption.FOLLOW_LINKS)) {
            stream.filter(Files::isRegularFile).forEach((e)->{
                textures.add(e.toFile());
            });
        }catch (Exception e){
            e.printStackTrace();
        }
        return textures;
    }
    private static void handleJSON(File world, File obj, String folderName, ArrayList<String> STRINGS){
        StringBuilder builder = new StringBuilder();
        builder.append("""
                {
                  "loader": "neoforge:obj",
                """);
        builder.append("\"model\": \"figurines:models/obj/"+folderName+"/"+obj.getName()+"\",");
        builder.append("""
                "textures": {
                """);
        for(int i = 0; i < STRINGS.size(); i++){
            if(i==STRINGS.size()-1){
                String filename = STRINGS.get(i);
                int n = filename.lastIndexOf('.');
                String file =  filename.substring(0, n);
                builder.append("\""+STRINGS.get(i)+"\": \"figurines:block/"+folderName+"/"+file+"\"");
            }else{
                String filename = STRINGS.get(i);
                int n = filename.lastIndexOf('.');
                String file =  filename.substring(0, n);
                builder.append("\""+STRINGS.get(i)+"\": \"figurines:block/"+folderName+"/"+file+"\",");
            }
        }
        builder.append("""
                  },
                  "automatic_culling": false,
                  "shade_quads": false,
                  "flip_v": true,
                  "emissive_ambient": false
                }""");
        File main = new File(world, "generated/"+Figurines.MODID+"/resources/assets/"+Figurines.MODID);
        File f = new File(main, "models/block/"+obj.getName().substring(0, obj.getName().lastIndexOf('.'))+".json");
        f.getParentFile().mkdirs();
        try(FileWriter writer = new FileWriter(f)) {
            writer.write(builder.toString());
        }catch (Exception e){
            e.printStackTrace();
        }
    }
    private static void handleBlockstates(ArrayList<OBJECT> objects, File world){
        File main = new File(world, "generated/"+Figurines.MODID+"/resources/assets/"+Figurines.MODID);
        File f = new File(main, "blockstates/figurine_block.json");
        f.getParentFile().mkdirs();
        try(FileWriter writer = new FileWriter(f)){
            StringBuilder builder = new StringBuilder();
            builder.append("""
                    {
                      "variants": {
                    """);
            for(int i = 0; i < objects.size(); i++){
                if(i==objects.size()-1){
                    builder.append("\"showcasing="+i+"\": {\n" +
                            "      \"model\": \"figurines:block/"+objects.get(i).obj.getName().substring(0, objects.get(i).obj.getName().lastIndexOf('.'))+"\"\n" +
                            "    }");
                }else{
                    builder.append("\"showcasing="+i+"\": {\n" +
                            "      \"model\": \"figurines:block/"+objects.get(i).obj.getName().substring(0, objects.get(i).obj.getName().lastIndexOf('.'))+"\"\n" +
                            "    },");
                }
            }
            builder.append("""
                      }
                    }
                    """);
            writer.write(builder.toString());
        }catch (Exception e){
            e.printStackTrace();
        }
    }
    public record OBJECT(
            String folderName,
            File obj,
            File mtl,
            ArrayList<File> textures
    ){
        public OBJECT(String folderName, File obj, File mtl, ArrayList<File> textures){
            this.obj = obj;
            this.folderName = folderName;
            this.mtl = mtl;
            this.textures = textures;
        }
    }
}
