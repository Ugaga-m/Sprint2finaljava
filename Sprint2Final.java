import java.util.Stack;

import javax.xml.crypto.dsig.keyinfo.KeyValue;

import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;



// standard stacks can only hold 1 thing at a time 
//Create your own object class for the rate stack
class KeyValuePair<S, F> {
       public String currency;
       public Float exchangeRate;

       public KeyValuePair(){}

       public KeyValuePair (String key, Float exchangeRate){
            this.currency = key;
            this.exchangeRate = exchangeRate;
       }

       public String getCurrency(){
            return currency;
       }

       public Float getExchangeRate(){
            return exchangeRate;
       }
    }


// Main class for the project
public class Sprint2Final{

    // find the rate, calculate result
    public static float calculateResult(Stack <KeyValuePair<String, Float>> rateStack, String newCurrency, float money) {
        float answer;

        for(int i=0; i<=rateStack.size(); i++){
            KeyValuePair <String, Float> checkMatch = rateStack.pop();
            
            String currentCurrency = checkMatch.getCurrency();

            if(currentCurrency.equals(newCurrency)){
                System.out.println("got match");

                answer = money * checkMatch.getExchangeRate();
                System.out.println(answer);
                return answer;
            }
        }
        return 0;
    }

    // Connect to the API and retrieve the initial data
    @SuppressWarnings("deprecation")
    public static JSONObject connect(String apiAddress) {
        try {
            // Create URL object with the API address
            URL url = new URL (apiAddress);


            // Open a connection to the URL
           HttpURLConnection connection = (HttpURLConnection) url.openConnection();

            // Set the request method to GET
            connection.setRequestMethod("GET");


            // Set the timeout for the connection
            connection.setConnectTimeout(5000);

            // Check if the request was successful (HTTP status 200)
            if (connection.getResponseCode() == HttpURLConnection.HTTP_OK) {
                // Read the response
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                String line;
                StringBuilder response = new StringBuilder();

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                // Parse the JSON response
                JSONObject jsonResponseObject = new JSONObject(response.toString());
                return jsonResponseObject;
            } else {
                // Handle error response
                System.out.println("Error: " + connection.getResponseCode() + " " + connection.getResponseMessage());
            }
            // Close the connection
            connection.disconnect();

        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Main method to run the project
    

    
    public static void main(String[] args) {

        //get user input
        Scanner scanner = new Scanner(System.in);
        System.out.println("USD to what currency:");

        String newCurrency = scanner.nextLine();

        System.out.println("Enter $ value to convert:");
        float money = scanner.nextFloat();

        System.out.println("Converting: " + money+ "USD to " + newCurrency);
        scanner.close();
    
        // API Address
        String apiAddress = "";

        JSONObject jsonResponseObject = connect(apiAddress);

        // Extract information to a JSON, currency and rate
        JSONObject ratesJson = jsonResponseObject.getJSONObject("conversion_rates");
        System.out.println(ratesJson);
        //creating stack 
        Stack <KeyValuePair<String, Float>> rateStack = new Stack<>();

        for (String currCode: ratesJson.keySet()) {
            KeyValuePair <String, Float> valtoPush = new KeyValuePair(currCode, ratesJson.getFloat(currCode)); 
            rateStack.push(valtoPush);
        }
        float result = calculateResult(rateStack, newCurrency, money);
        System.out.println(result);
    
    }
}