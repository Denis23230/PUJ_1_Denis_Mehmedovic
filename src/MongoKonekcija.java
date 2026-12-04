import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import java.util.Arrays;

public class MongoKonekcija {
    private static MongoClient client = MongoClients.create("mongodb://localhost:27017");
    private static MongoDatabase database = client.getDatabase("pawpal_kartoteka");

    public static MongoCollection<Document> getPsiCollection() {
        MongoCollection<Document> kolekcija = database.getCollection("psi");

        if (kolekcija.countDocuments() == 0) {
            kolekcija.insertMany(Arrays.asList(
                    new Document("ime", "Rex").append("dob", 3).append("pasmina", "Mješanac").append("status", "U skloništu").append("velicina", "Srednji"),
                    new Document("ime", "Luna").append("dob", 2).append("pasmina", "Labrador").append("status", "U skloništu").append("velicina", "Veliki"),
                    new Document("ime", "Boris").append("dob", 7).append("pasmina", "Mješanac").append("status", "U skloništu").append("velicina", "Veliki"),
                    new Document("ime", "Zara").append("dob", 1).append("pasmina", "Husky").append("status", "U skloništu").append("velicina", "Srednji")
            ));
        }

        return kolekcija;
    }
}