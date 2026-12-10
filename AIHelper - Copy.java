package smartquiztutor;


import java.nio.charset.StandardCharsets;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.OutputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.io.FileReader;// opens the confiuration file to read the API key


public class AIHelper {

    private static final String API_URL =
            "https://api.ilmu.ai/v1/chat/completions";

    private static final String MODEL = "nemo-super";


        private static String getApiKey() throws AIServiceException {
        try (BufferedReader reader = new BufferedReader(new FileReader("config.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.startsWith("ILMU_API_KEY=")) {
                    String key = line.substring("ILMU_API_KEY=".length()).trim();
                    if (key.isEmpty() || key.equals("put_your_key_here")) {
                        throw new AIServiceException("API key is missing in config.txt.");
                    }
                    return key;
                }
            }
            throw new AIServiceException("API key not found in config.txt.");
        } catch (IOException e) {
            throw new AIServiceException("Could not read config.txt.");
        }
    }
 private static String escapeJson(String text) {
    return text.replace("\\", "\\\\")
               .replace("\"", "\\\"")
               .replace("\n", "\\n")
               .replace("\r", "\\r");
 }

 private static String extractAnswer(String json)
        throws AIServiceException {

    // Find the content field
    int contentIndex = json.indexOf("\"content\"");//indexOf() returns the index of the first occurrence of the specified substring in the string. If the substring is not found, it returns -1.

    if (contentIndex == -1) {
        throw new AIServiceException("AI response not found!");
    }

    // Find the opening quotation mark of the answer
    int start = json.indexOf("\"", json.indexOf(":", contentIndex) + 1);

    if (start == -1) {
        throw new AIServiceException("Invalid AI response!");
    }

    start++;

    // Find the closing quotation mark
    int end = start;

    while (end < json.length()) {

        if (json.charAt(end) == '\\') {
            end += 2;
        } else if (json.charAt(end) == '"') {
            break;
        } else {
            end++;
        }
    }

    if (end >= json.length()) {
        throw new AIServiceException("Invalid AI response!");
    }

    // Extract and decode the answer
    String answer = json.substring(start, end); //extracts the substring from the start index to the end index, which is the answer from the AI response

    answer = answer.replace("\\n", "\n")
                   .replace("\\r", "\r")
                   .replace("\\t", "\t")
                   .replace("\\\"", "\"")
                   .replace("\\\\", "\\");

    return answer;

 } 
 public static String ask(String prompt) throws AIServiceException {

        HttpURLConnection connection = null;

 try {
    // Get the API key
    String apiKey = getApiKey();

    // Connect to the ILMU API
    URL url = new URL(API_URL);
    connection = (HttpURLConnection) url.openConnection();//opens a connection to ILMU API and casts it to HttpURLConnection

    // Set connection properties
    connection.setRequestMethod("POST");// tells the server that we are sending data to it
    connection.setRequestProperty("Content-Type", "application/json"); //Tells the server we are sending JSON 
    connection.setRequestProperty("Authorization", "Bearer " + apiKey);//Sends your API key securely in the request header

    // Allow sending data
    connection.setDoOutput(true);//Allows Java to send the prompt data to the server

    // Set time limits
    connection.setConnectTimeout(10000);//Sets a time limit of 10 seconds for the connection to be established
    connection.setReadTimeout(10000);

    // Prepare the JSON request

    String jsonInput = "{"
        + "\"model\":\"" + MODEL + "\","
        + "\"messages\":["
        + "{"
        + "\"role\":\"user\","
        + "\"content\":\"" + escapeJson(prompt) + "\""
        + "}"
        + "]"
        + "}";

        // Send the request to ILMU

        try (OutputStream output = connection.getOutputStream()) {
    
            output.write(jsonInput.getBytes(StandardCharsets.UTF_8));
   
            output.flush();
 }


 // Get the response from ILMU
 int responseCode = connection.getResponseCode();//checks whether ILMU accepted the request and returns a status code. 200 means success, 400 means bad request, 401 means unauthorized, 500 means server error, etc.

 if (responseCode != 200) {
    throw new AIServiceException(
        "ILMU API error. Status code: " + responseCode
    );
 }

 // Read the response
 BufferedReader reader = new BufferedReader(
    new InputStreamReader(connection.getInputStream())//get input stream from the connection and wraps it in an InputStreamReader to read the response as text
 );

 StringBuilder response = new StringBuilder();
 String line;// stringbuilder collects the text response from the server line by line and appends it to a single string

 while ((line = reader.readLine()) != null) {
    response.append(line);
 }

 reader.close();

 String responseText = response.toString();//tostring converts into a normal string and returns it to the caller


 return extractAnswer(responseText);




 } catch (IOException e) {
    throw new AIServiceException("Could not connect to ILMU API!");
 }finally {
    if (connection != null) {
        connection.disconnect();
    }
 }
 

 }
}




