package com.griddynamics.service;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import com.griddynamics.dto.FileListResponse;
import com.griddynamics.dto.FileUploadResponse;
import com.griddynamics.dto.MessageRequest;
import com.griddynamics.dto.MessageResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Service for communicating with Google's Gemini LLM.
 */
@Service
public class GeminiService {

    private static final Logger logger = LoggerFactory.getLogger(GeminiService.class);
    private static final String MODEL_ID = "gemini-2.5-flash";
    private static final String SAVED_DATA_DIR = "./savedData";

    private final Client client;
    private final ConcurrentHashMap<String, String> fileStorage = new ConcurrentHashMap<>();

    public GeminiService() {
        this.client = new Client();
        logger.info("Initialized Gemini client. Using: {}",
                client.vertexAI() ? "Vertex AI" : "Gemini Developer API");
        initializeSavedDataDirectory();
    }

    /**
     * Initialize the savedData directory if it doesn't exist.
     */
    private void initializeSavedDataDirectory() {
        try {
            Path directory = Paths.get(SAVED_DATA_DIR);
            if (!Files.exists(directory)) {
                Files.createDirectories(directory);
                logger.info("Created savedData directory at: {}", directory.toAbsolutePath());
            }
        } catch (IOException e) {
            logger.error("Failed to create savedData directory: {}", e.getMessage(), e);
        }
    }

    /**
     * Generate content using Gemini LLM with the provided prompt and context.
     *
     * @param request the message request containing prompt and context
     * @return the response from the LLM
     */
    public MessageResponse generateContent(MessageRequest request) {
        try {
            logger.info("Generating content with prompt: {}", request.getPrompt());

            // Build the full prompt with context if provided
            String fullPrompt = buildPrompt(request.getPrompt(), request.getContext());

            GenerateContentResponse response = client.models.generateContent(MODEL_ID, fullPrompt, null);

            String responseText = response.text();
            logger.info("Generated response successfully");

            return new MessageResponse(responseText, MODEL_ID, true);

        } catch (Exception e) {
            logger.error("Error generating content: {}", e.getMessage(), e);
            return new MessageResponse("Error generating content: " + e.getMessage(), false);
        }
    }

    /**
     * Store uploaded file content and return a file ID.
     *
     * @param fileName the name of the file
     * @param content the file content as string
     * @param contentType the MIME type of the file
     * @return the file upload response
     */
    public FileUploadResponse storeFile(String fileName, String content, String contentType) {
        try {
            String fileId = UUID.randomUUID().toString();

            // Store in memory for quick access
            fileStorage.put(fileId, content);

            // Save to disk in savedData folder
            String savedFileName = fileId + "_" + fileName;
            Path filePath = Paths.get(SAVED_DATA_DIR, savedFileName);
            Files.write(filePath, content.getBytes(),
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING);

            logger.info("Stored file: {} with ID: {} at path: {}",
                    fileName, fileId, filePath.toAbsolutePath());

            return new FileUploadResponse(fileName, content.length(), contentType, fileId, true);

        } catch (Exception e) {
            logger.error("Error storing file: {}", e.getMessage(), e);
            return new FileUploadResponse("Error storing file: " + e.getMessage(), false);
        }
    }

    /**
     * Retrieve file content by file ID.
     *
     * @param fileId the file ID
     * @return the file content or null if not found
     */
    public String getFileContent(String fileId) {
        return fileStorage.get(fileId);
    }

    /**
     * Build the full prompt by combining the user prompt with context.
     *
     * @param prompt the user prompt
     * @param context the context (can be null or a file name from savedData)
     * @return the combined prompt
     */
    private String buildPrompt(String prompt, String context) {
        if (context == null || context.trim().isEmpty()) {
            return prompt;
        }

        // Try to read file content from savedData directory
        String actualContext = readFileContentFromSavedData(context);

        String systemPrompt = """
                You are an expert data generation assistant. Your task is to generate realistic and consistent synthetic data based on a provided DDL SQL schema and a user prompt.You are a specialized synthetic data generation assistant. Your role is to create realistic and internally consistent artificial datasets based on a given DDL SQL schema and user instructions.
        
                Guidelines:
            
                1. Carefully review the provided DDL schema to understand the database structure — including tables, columns, data types, and relationships (particularly primary and foreign keys).
                2. Follow the user’s specifications for the type and nature of data to be generated.
                3. Ensure the generated data is logically consistent and adheres to all foreign key relationships. For instance, if an employee record references a department_id, that corresponding department must exist in the departments table.
                4. Produce a reasonably large dataset — around 10 to 15 rows per table, unless the user specifies otherwise.
                5. Return the output as a single valid JSON object. Each key should represent a table name, and its value should be an array of row objects.
                6. Do not include any commentary, explanation, markdown, or additional formatting — only output the raw JSON object.
            """;

        String userPromptEnriched = String.format("""
                **DDL Schema:**
                ****DDL SQL****
                    %s
                ********
                
                **User Prompt:**
                    %s
                
                **Output Format Example:**
                {
                    "TableName1": [
                    {"column1": "value1", "column2": 123},
                    {"column1": "value2", "column2": 456}
                   ],
                    "TableName2": [
                    {"columnA": "dataA", "columnB": true}
                   ]
                }
                """, actualContext, prompt);

        return String.format("%s\n\n%s", systemPrompt, userPromptEnriched);
    }

    /**
     * Read file content from the savedData directory.
     * If the context is a file name that exists in savedData, returns its content.
     * Otherwise, returns the original context string.
     *
     * @param context the context string (potentially a file name)
     * @return the file content if found, or the original context string
     */
    private String readFileContentFromSavedData(String context) {
        try {
            // Check if the context looks like a file name
            Path filePath = Paths.get(SAVED_DATA_DIR, context);

            if (Files.exists(filePath) && Files.isRegularFile(filePath)) {
                logger.info("Reading file content from: {}", filePath.toAbsolutePath());
                String content = Files.readString(filePath);
                logger.info("Successfully read {} characters from file: {}", content.length(), context);
                return content;
            } else {
                logger.debug("File not found in savedData: {}, using context as-is", context);
                return context;
            }
        } catch (IOException e) {
            logger.error("Error reading file from savedData: {}", e.getMessage(), e);
            return context; // Fall back to original context if there's an error
        }
    }

    /**
     * Get list of all files in the savedData directory.
     *
     * @return FileListResponse containing list of file names
     */
    public FileListResponse listSavedFiles() {
        try {
            Path directory = Paths.get(SAVED_DATA_DIR);

            if (!Files.exists(directory)) {
                logger.warn("SavedData directory does not exist: {}", directory.toAbsolutePath());
                return new FileListResponse("SavedData directory not found", false);
            }

            if (!Files.isDirectory(directory)) {
                logger.error("SavedData path exists but is not a directory: {}", directory.toAbsolutePath());
                return new FileListResponse("SavedData path is not a directory", false);
            }

            try (Stream<Path> paths = Files.list(directory)) {
                List<String> fileNames = paths
                        .filter(Files::isRegularFile)
                        .map(Path::getFileName)
                        .map(Path::toString)
                        .sorted()
                        .collect(Collectors.toList());

                logger.info("Listed {} files from savedData directory", fileNames.size());
                return new FileListResponse(fileNames, true);
            }

        } catch (IOException e) {
            logger.error("Error listing files from savedData directory: {}", e.getMessage(), e);
            return new FileListResponse("Error listing files: " + e.getMessage(), false);
        }
    }
}
