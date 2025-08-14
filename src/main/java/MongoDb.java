import com.mongodb.client.*;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.InsertOneResult;
import com.mongodb.client.result.UpdateResult;
import org.bson.Document;
import org.bson.codecs.configuration.CodecConfigurationException;
import org.bson.codecs.configuration.CodecProvider;
import org.bson.codecs.configuration.CodecRegistry;
import org.bson.codecs.pojo.PojoCodecProvider;
import org.bson.conversions.Bson;

import javax.validation.constraints.Null;
import java.util.ArrayList;
import java.util.List;

import static com.mongodb.MongoClientSettings.getDefaultCodecRegistry;
import static com.mongodb.client.model.Filters.*;
import static com.mongodb.client.model.Updates.inc;
import static org.bson.codecs.configuration.CodecRegistries.fromProviders;
import static org.bson.codecs.configuration.CodecRegistries.fromRegistries;


public class MongoDb {

    private static String uri = "mongodb+srv://forexample.mongodb.net/?retryWrites=true&w=majority";
    static CodecProvider pojoCodecProvider = PojoCodecProvider.builder().automatic(true).build();
    static CodecRegistry pojoCodecRegistry = fromRegistries(getDefaultCodecRegistry(), fromProviders(pojoCodecProvider));
    static MongoClient mongoClient = MongoClients.create(uri);
    static MongoDatabase database = mongoClient.getDatabase("stockmanage").withCodecRegistry(pojoCodecRegistry);
    static MongoCollection<Thing> collection = database.getCollection("stock", Thing.class);






    public static String createThing(int classNumber, String name) {
        if (classNumber == 1) {//一级分类，只需判断
            System.out.println("正在创建一级分类");
            if (isCategoryExist(name)) {
                System.out.println("创建失败，该分类已在数据库中！");
                System.out.println(collection.find(eq("name", name)));
                return "Add failed! " + name + " has existed！";
            }
            Document createThings = new Document().append("name", name).append("classNumber", classNumber);
            System.out.println("正在导入数据库中");
            InsertOneResult result = collection.insertOne(new Thing(name, classNumber));
            System.out.println("创建分类成功！" + result.getInsertedId());
            return "Add " + name + " successfully！";
        }
        else if (classNumber == 2) {//级别2
            String[] category = name.split("@");
            String category1 = category[0];//一级分类
            if (!isCategoryExist(category1)){//判断一级分类是否存在，若不存在则"不存在！请先创建一级分类"
                System.out.println( "一级分类 " + category1 + " 不存在！请先创建一级分类");
                return "First class " + category1 + " does not exist！please create this first please.";
            }
            if (isCategoryExist(name)) {//判断二级分类是否存在
                System.out.println("创建失败，该分类已在数据库中！");
                System.out.println(collection.find(eq("name", name)).first());
                return "Add failed! " + name + " has existed！";
            }
            Document createThings = new Document().append("name", name).append("classNumber", classNumber);
            InsertOneResult result = collection.insertOne(new Thing(name, classNumber));
            System.out.println("创建分类成功！" + result.getInsertedId());
            return "Add " + name + " successfully！";}
        else if (classNumber == 3){
            String[] category = name.split("@");
            String category1 = category[0];//一级分类
            String category2 = category[0] + "@" + category[1];
            if (!isCategoryExist(category1)){//判断一级分类是否存在，若不存在则"不存在！请先创建一级分类"
                return "First class " + category1 + " does not exist！please create this first please.";
            } else if (!isCategoryExist(category2)) {
                return "Second class " + category2 + " does not exist！please create this first please.";
            }
            if (isCategoryExist(name)) {//判断物品是否存在
                System.out.println("创建失败，该分类已在数据库中！");
                System.out.println(collection.find(eq("name", name)).first());
                return "Add failed! " + name + " has existed！";
            }
//            Document createThings = new Document().append("name", name).append("classNumber", classNumber).append("quantity", 0);
            InsertOneResult result = collection.insertOne(new Thing(name, classNumber, 0));
            System.out.println("创建分类成功！" + result.getInsertedId());
            return "Add " + name + " successfully！";
        }
        return "Failure to meet formatting requirements!";
    }


    public static String renameThing(String name, String changeName) {
        if (!isCategoryExist(name)) return name + "does not exist, rename failed！";
        Bson updates = Updates.set("name", changeName);
        collection.updateOne(eq("name", name),updates);
        return "rename successfully！\n" + name + "\nhave renamed as:\n" + changeName;
    }



    public static String deleteThing(String name) {
        if (!isCategoryExist(name)) return name + "does not exist, delete failed！";
        collection.deleteMany(regex("name", name));
        return "Delete successfully！";

    }

    public static boolean isCategoryExist(String name) {
        System.out.println("判断是否存在");
        System.out.println(collection.find(eq("name", name)).first());
        return collection.find(eq("name", name)).first() != null;
    }

    public static ArrayList<Thing> SearchThingsByName(String name) {//将所有姓名相同的导入到列表中,https://www.mongodb.com/docs/drivers/java/sync/current/fundamentals/data-formats/document-data-format-pojo/
        ArrayList<Thing> Things = new ArrayList<>();
        return collection.find(regex("name", name)).into(Things);
    }

    public static ArrayList<Thing> SearchThingsByNameAndClassName(String name, int className) {//将所有姓名相同的导入到列表中,https://www.mongodb.com/docs/drivers/java/sync/current/fundamentals/data-formats/document-data-format-pojo/
        ArrayList<Thing> Things = new ArrayList<>();
        return collection.find(and(regex("name", name), eq("className", className))).into(Things);//TODO 如何增加多个条件筛选？筛选出等级与name都符合条件的
    }

    public static ArrayList<Thing> SearchThingsByClassName(int className) {//将所有级别相同的导入到列表中,https://www.mongodb.com/docs/drivers/java/sync/current/fundamentals/data-formats/document-data-format-pojo/
        ArrayList<Thing> Things = new ArrayList<>();
        return collection.find(eq("className", className)).into(Things);
    }


    public static ArrayList<Thing> SearchThingsByQuantity(int quantity) {//将所有级别相同的导入到列表中,https://www.mongodb.com/docs/drivers/java/sync/current/fundamentals/data-formats/document-data-format-pojo/
        ArrayList<Thing> Things = new ArrayList<>();
        return collection.find(and(lt("quantity", quantity),eq("className", 3))).into(Things);
    }


    public static boolean updateItemQuality(String name, int wantNumber){
        Bson query = and(eq("name", name), eq("className", 3));
        try {
            Bson updates = inc("quantity", wantNumber);
            UpdateResult result = collection.updateOne(query, updates);
            System.out.println("Modified document count: " + result.getModifiedCount());
            return true;
        } catch (NullPointerException e){
            return false;
        }
    }


}
