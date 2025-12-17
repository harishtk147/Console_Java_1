import com.mongodb.client.*;
import org.bson.Document;

public class MongoUtil {
    private static final MongoClient client =
            MongoClients.create("mongodb://localhost:27017");

    public static MongoCollection<Document> getCollection() {
        MongoDatabase db = client.getDatabase("bankdb");
        return db.getCollection("accounts");
    }
}
